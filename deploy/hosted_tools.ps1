$ErrorActionPreference = 'Stop'
if ($env:LS_RUNNER_KIND -ne 'github-hosted' -or $env:GITHUB_EVENT_NAME -ne 'pull_request') {
    throw 'Only hosted PR runs are supported'
}
if ($env:GROQ_API_KEY -or $env:LIFTSAFE_DEPLOY_CONFIG -or $env:LS_PR_TOKEN) {
    throw 'Unexpected privileged environment'
}
$listeners = @(Get-NetTCPConnection -State Listen | Where-Object LocalPort -in 8085,5175)
if ($listeners.Count) {
    $listeners | Select-Object LocalPort,OwningProcess
    throw 'LiftSafe port occupied'
}
$java = $env:JAVA_HOME_17_X64
if (!(Test-Path "$java\bin\java.exe")) { throw 'JDK 17 missing' }
"JAVA_HOME=$java" | Out-File $env:GITHUB_ENV -Encoding utf8 -Append
"$java\bin" | Out-File $env:GITHUB_PATH -Encoding utf8 -Append
$python = Get-ChildItem "$env:RUNNER_TOOL_CACHE\Python\3.12.*\x64\python.exe" -ErrorAction SilentlyContinue |
    Select-Object -First 1 -ExpandProperty FullName
if (!$python) { $python = (Get-Command python.exe -CommandType Application | Select-Object -First 1).Source }
& $python -I -B -c 'import sys,sqlite3,ssl,tomllib; print(sys.version); sys.exit(int(sys.version_info < (3,12)))'
if ($LASTEXITCODE) { throw 'Python 3.12+ required' }
$pg = @("$env:ProgramFiles\PostgreSQL\17\bin", $env:PGBIN) |
    Where-Object { $_ -and (Test-Path "$_\initdb.exe") } | Select-Object -First 1
if (!$pg) { throw 'PostgreSQL tools missing' }
@("LIFTSAFE_PYTHON=$python", "PG_BIN=$pg", "LIFTSAFE_AGENT_DB=$env:RUNNER_TEMP\pr-history.sqlite3") |
    Out-File $env:GITHUB_ENV -Encoding utf8 -Append
$driver = if ($env:CHROMEWEBDRIVER) { Join-Path $env:CHROMEWEBDRIVER 'chromedriver.exe' }
if (!$driver -or !(Test-Path $driver)) { $driver = (Get-Command chromedriver.exe).Source }
$version = & $driver --version
if ($LASTEXITCODE -or $version -notmatch '^ChromeDriver (\d+\.\d+\.\d+\.\d+) ') { throw 'Invalid ChromeDriver' }
$cache = Join-Path $env:USERPROFILE ".cache\selenium\chromedriver\win64\$($Matches[1])"
New-Item -ItemType Directory -Force -Path $cache | Out-Null
if ($driver -ne "$cache\chromedriver.exe") {
    Copy-Item -LiteralPath $driver -Destination "$cache\chromedriver.exe" -Force
}
. "$PSScriptRoot\..\backend\chrome-local.ps1"
