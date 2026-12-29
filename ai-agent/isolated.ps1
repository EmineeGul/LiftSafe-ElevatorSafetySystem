param([string]$Workspace, [string]$PgBin)
$ErrorActionPreference = 'Stop'
$backend = Resolve-Path "$PSScriptRoot\..\backend"
$python = "$PSScriptRoot\.venv\Scripts\python.exe"
$watch = [Diagnostics.Stopwatch]::StartNew()
function Get-AgentListeners {
    Get-NetTCPConnection -State Listen | Where-Object LocalPort -in 8085,5175 |
        Select-Object LocalPort,OwningProcess
}
function Get-AgentIdentity([int]$Number) {
    Get-CimInstance Win32_Process -Filter "ProcessId=$Number" |
        Select-Object ProcessId,ParentProcessId,CreationDate,CommandLine
}
function Get-AgentChildren([int]$Number) {
    Get-CimInstance Win32_Process -Filter "ParentProcessId=$Number" |
        Select-Object ProcessId,ParentProcessId,CreationDate,CommandLine
}
if (!(Test-Path "$Workspace\pg\postmaster.pid") -or
    (Get-Content "$Workspace\pg\postmaster.pid")[3] -ne $env:PDD_IZOLE_PORT) { throw 'Postgres identity' }
$before = @(Get-AgentListeners)
Write-Output "Before: $($before | ConvertTo-Json -Compress) PG=$env:PDD_IZOLE_PORT"
if ($before.LocalPort -contains 8085) { throw '8085 occupied' }
Copy-Item "$backend\pom.xml" $Workspace
New-Item -ItemType Directory "$Workspace\src" | Out-Null
Copy-Item "$backend\src\main" "$Workspace\src" -Recurse
Copy-Item "$PSScriptRoot\AgentHost.java" $Workspace
Push-Location $Workspace
$proc = $null
$identity = $null
try {
    & mvn.cmd -o -q -B '-Dmaven.test.skip=true' package
    if ($LASTEXITCODE) { throw 'Isolated build failed' }
    $jar = @(Get-ChildItem target -Filter '*.jar')
    if ($jar.Count -ne 1) { throw 'Unexpected jar count' }
    $info = [Diagnostics.ProcessStartInfo]::new((Get-Command java.exe).Source)
    $info.WorkingDirectory = $Workspace
    $info.Arguments = '-cp "' + $jar[0].FullName + '" AgentHost.java --server.address=127.0.0.1 --server.port=8085 --liftsafe.jwt.sure=6s --liftsafe.test-admin.etkin=false'
    $info.UseShellExecute = $false
    $info.CreateNoWindow = $true
    $info.RedirectStandardInput = $true
    $info.EnvironmentVariables.Clear()
    foreach ($key in 'SystemRoot','TEMP','TMP','PATH','USERPROFILE') {
        $info.EnvironmentVariables[$key] = [Environment]::GetEnvironmentVariable($key)
    }
    $info.EnvironmentVariables['SPRING_DATASOURCE_URL'] = "jdbc:postgresql://127.0.0.1:$env:PDD_IZOLE_PORT/pdd044_test"
    $info.EnvironmentVariables['SPRING_DATASOURCE_USERNAME'] = 'pdd044'
    $info.EnvironmentVariables['SPRING_DATASOURCE_PASSWORD'] = $env:PGPASSWORD
    $bytes = New-Object byte[] 48
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $info.EnvironmentVariables['LIFTSAFE_JWT_SECRET'] = [Convert]::ToBase64String($bytes)
    if (@(Get-AgentListeners).LocalPort -contains 8085) { throw '8085 occupied' }
    $proc = [Diagnostics.Process]::Start($info)
    $identity = Get-AgentIdentity $proc.Id
    $identity | ConvertTo-Json -Compress
    if ($identity.ParentProcessId -ne $PID -or !$identity.CommandLine.Contains($Workspace)) { throw 'Java identity' }
    $deadline = (Get-Date).AddSeconds(95)
    do {
        if ($proc.HasExited) {
            if (Test-Path spring.log) {
                Select-String -Path spring.log -Pattern 'Caused by: [a-zA-Z0-9.]+Exception' |
                    ForEach-Object { $_.Matches[0].Value } | Select-Object -Last 4
            }
            throw 'Spring exited'
        }
        if ((Get-Date) -gt $deadline) { throw 'Spring startup timeout' }
        Start-Sleep -Milliseconds 500
    } until ((Get-AgentListeners | Where-Object LocalPort -eq 8085).OwningProcess -eq $proc.Id)
    $children = @(Get-AgentChildren $proc.Id)
    Write-Output "Java children: $($children.Count)"
    $env:AGENT_PG = "$PgBin\psql.exe"
    $env:AGENT_CLUSTER = "$Workspace\pg"
    if ($env:JENKINS_URL -or $env:JENKINS_HOME) {
        & "$PSScriptRoot\ci-python.ps1" runner
    } else {
        & $python "$PSScriptRoot\runner.py"
    }
    if ($LASTEXITCODE) { throw 'See execution-results.json' }
} finally {
    Pop-Location
    if ($proc) {
        if (!$proc.HasExited) {
            $current = Get-AgentIdentity $proc.Id
            if (!$identity -or $current.CreationDate -ne $identity.CreationDate -or
                $current.CommandLine -ne $identity.CommandLine -or $current.ParentProcessId -ne $PID) {
                throw 'Cannot verify Java identity'
            }
            $proc.StandardInput.Close()
            if (!$proc.WaitForExit(20000)) {
                $current = Get-AgentIdentity $proc.Id
                if ($current.CreationDate -eq $identity.CreationDate -and
                    $current.CommandLine -eq $identity.CommandLine -and $current.ParentProcessId -eq $PID) {
                    $proc.Kill()
                    $proc.WaitForExit(5000) | Out-Null
                }
            }
        }
        $remaining = @(Get-AgentChildren $proc.Id)
        Write-Output "Java PID=$($proc.Id) exited=$($proc.HasExited) children=$($remaining.Count) seconds=$($watch.Elapsed.TotalSeconds)"
        if ($remaining.Count -or !$proc.HasExited) { throw 'Check remaining processes' }
    }
    $after = @(Get-AgentListeners)
    Write-Output "After: $($after | ConvertTo-Json -Compress)"
}
