param([switch]$E2E,[switch]$C2,[switch]$C3,[switch]$C4,[switch]$Coverage,[switch]$AiAgent,[switch]$DeferReport,[switch]$Regression67,[ValidateSet('A','B')][string]$Group)
$ErrorActionPreference = 'Stop'
if ($Group -and (!$Coverage -or !$E2E -or $AiAgent)) { throw 'Invalid shard' }
if ($Regression67 -or $E2E -or $C2 -or $C3 -or $C4) {
    if ($Regression67 -and ($Coverage -or $E2E -or $C2 -or $C3 -or $C4 -or $AiAgent)) { throw 'Standalone regression only' }
    if ([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners() |
        Where-Object { $_.Port -in 8085,5175 -and (!$Group -or $_.Address.ToString() -ne $(if ($Group -eq 'B') {'127.0.0.1'} else {'127.0.0.2'})) }) { throw 'LiftSafe port occupied' }
    . "$PSScriptRoot\chrome-local.ps1"
}
$bin = if ($env:PG_BIN) { $env:PG_BIN } else { 'C:\Program Files\PostgreSQL\17\bin' }
$root = Join-Path $env:TEMP ("liftsafe-" + [guid]::NewGuid())
$data = Join-Path $root 'pg'
function Invoke-Checked {
    $exe = $args[0]
    $args = $args[1..($args.Length-1)]
    & $exe @args
    if ($LASTEXITCODE -ne 0) { throw "$exe failed ($LASTEXITCODE)" }
}
$work = $PSScriptRoot
$session = 'selenium'
if ($Group) {
    $env:PDD_E2E_GROUP = $Group
    $env:PDD_FRONTEND = (Resolve-Path "$PSScriptRoot\..\frontend").Path
    $work = Join-Path $PSScriptRoot "target\worker-$Group"
    New-Item -ItemType Directory -Path $work | Out-Null
    New-Item -ItemType Directory -Path "$work\target","$work\src" | Out-Null
    Copy-Item "$PSScriptRoot\pom.xml" $work
    Copy-Item "$PSScriptRoot\src\e2e" "$work\src" -Recurse
    Copy-Item "$PSScriptRoot\target\classes" "$work\target" -Recurse
    if ($Group -eq 'B') { $session = 'selenium-b' }
}
Push-Location $work
try {
    New-Item -ItemType Directory -Path $root | Out-Null
    $env:PDD_IZOLE_PAROLA = [guid]::NewGuid().ToString('N')
    $env:PGPASSWORD = $env:PDD_IZOLE_PAROLA
    $pw = Join-Path $root 'pw'
    Set-Content $pw $env:PGPASSWORD -Encoding ASCII
    Invoke-Checked "$bin\initdb.exe" -D $data -U pdd044 -A scram-sha-256 "--pwfile=$pw" -E UTF8 --locale=C
    Remove-Item -LiteralPath $pw
    $socket = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,0)
    try {
        $socket.Start()
        $env:PDD_IZOLE_PORT = $socket.LocalEndpoint.Port
    } finally { $socket.Stop() }
    Invoke-Checked "$bin\pg_ctl.exe" -D $data -l "$root\pg.log" -o "-h 127.0.0.1 -p $env:PDD_IZOLE_PORT" -w start
    Invoke-Checked "$bin\createdb.exe" -h 127.0.0.1 -p $env:PDD_IZOLE_PORT -U pdd044 pdd044_test
    if ($AiAgent) {
        & "$PSScriptRoot\..\ai-agent\isolated.ps1" -Workspace $root -PgBin $bin
        return
    }
    if ($Group -and (!$Coverage -or !$E2E -or $AiAgent)) { throw 'Invalid shard' }
if ($Regression67 -or $E2E -or $C2 -or $C3 -or $C4) {
        $suite = if ($Regression67) { "BakimArizaE2E#personelCakismasi+kritikAriza+planGecmisi" }
                 elseif ($C4) { "PlatformE2E" }
                 elseif ($C3) { "DenetimKullaniciE2E" }
                 elseif ($C2) { "BakimArizaE2E" }
                 else { "GirisE2E,BakimArizaE2E,DenetimKullaniciE2E,PlatformE2E" }
        $env:PDD_IZOLE_TEMP = $root
        if ($Group) {
            $plan = Get-Content "$PSScriptRoot\..\ai-agent\selenium.json" -Raw -Encoding UTF8 | ConvertFrom-Json
            $suite = ($plan.$Group.psobject.Properties | ForEach-Object {
                if ($env:LS_CI_MODE -eq 'FAST') { $_.Name + '#' + ($_.Value -join '+') }
                else { $_.Name }
            }) -join ','
            if (!$suite) { throw 'Empty Selenium selection' }
        }
        if ($Coverage) {
            # SpringBootTest runs inside the Surefire fork.
            $observe = @()
            if ($env:LIFTSAFE_OBSERVE -eq 'true') {
                & "$PSScriptRoot\..\ai-agent\observe.ps1"
                $observe = @('-Djunit.jupiter.extensions.autodetection.enabled=true')
            }
            Invoke-Checked mvn.cmd -B -Pe2e @observe compiler:testCompile jacoco:prepare-agent surefire:test "-Dtest=$suite" "-Djacoco.sessionId=$session" "-Djacoco.destFile=target/jacoco-$session.exec" '-Djacoco.append=false'
        } else {
            Invoke-Checked mvn.cmd test -B -Pe2e "-Dtest=$suite"
        }
        if ($E2E -and !$Regression67 -and !$C2 -and !$C3 -and !$C4) {
            $minimum = 50
            if ($Group) {
                $minimum = if ($Group -eq 'A') { 29 } else { 21 }
                if ($env:LS_CI_MODE -eq 'FAST') {
                    $minimum = if ($Group -eq 'A') { 10 } else { 9 }
                }
            }
            $count = 0
            foreach ($selection in $suite.Split(',')) {
                $name = $selection.Split('#')[0]
                $xml = [xml](Get-Content "target/surefire-reports/TEST-com.liftsafe.e2e.$name.xml" -Raw -Encoding UTF8)
                $result = $xml.testsuite
                if (!$result -or [int]$result.skipped + [int]$result.errors + [int]$result.failures -ne 0) {
                    throw "Incomplete Selenium suite: $name"
                }
                $count += [int]$result.tests
            }
            if ($count -lt $minimum) { throw "Only $count of $minimum Selenium tests ran" }
        }
        return
    }
    if ($Coverage) {
        $goals = @('-B','jacoco:prepare-agent','surefire:test','-Dtest=*IT','-Djacoco.sessionId=integration','-Djacoco.destFile=target/jacoco-integration.exec','-Djacoco.append=false')
        if (!$DeferReport) { $goals = @('test-compile') + $goals + @('jacoco:report','-Djacoco.dataFile=target/jacoco-integration.exec') }
        Invoke-Checked mvn.cmd @goals
    } else {
        Invoke-Checked mvn.cmd test -B '-Dtest=*IT'
    }
    $count = 0
    foreach ($suite in 'LiftSafeIT','Pdd044MigrationIT','FinansIT') {
        $report = [xml](Get-Content "target/surefire-reports/TEST-com.liftsafe.integration.$suite.xml" -Raw -Encoding UTF8)
        $result = $report.testsuite
        if ([int]$result.skipped + [int]$result.errors + [int]$result.failures -ne 0) {
            throw "Incomplete integration suite: $suite"
        }
        $count += [int]$result.tests
    }
    if ($count -lt 103) { throw "Only $count integration tests ran" }
} finally {
    Pop-Location
    if (Test-Path "$data\postmaster.pid") {
        Invoke-Checked "$bin\pg_ctl.exe" -D $data -m fast -w stop
    }
    if ((Resolve-Path $root).Path -eq $root -and (Split-Path $root -Leaf) -match '^liftsafe-[a-f0-9-]{36}$') {
        Remove-Item -LiteralPath $root -Recurse -Force
    }
}
