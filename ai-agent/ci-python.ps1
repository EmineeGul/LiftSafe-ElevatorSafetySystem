param([Parameter(Mandatory)][ValidateSet('check','scope','collect','fast','coverage','analysis','tests','generate','verify','diagnose','advise','repair','deploy','deployFallback','runner','dashboard','gate','publishPR')][string]$Task)
$ErrorActionPreference = 'Stop'

# Embedded Python has no venv and does not add the script directory to sys.path.
$python = $env:LIFTSAFE_PYTHON
if (!$python) {
    $python = (Get-Command python.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1).Source
    if (!$python) {
        $python = Join-Path $env:ProgramFiles 'PostgreSQL\17\pgAdmin 4\python\python.exe'
    }
}
if (![IO.Path]::IsPathRooted($python) -or !(Test-Path -LiteralPath $python -PathType Leaf)) {
    throw 'Set LIFTSAFE_PYTHON to a trusted absolute Python 3.12+ executable on the Jenkins node.'
}
if ($Task -eq 'check') {
    & $python -I -B -X utf8 -c 'import sys,sqlite3,ssl,tomllib,unittest; print(sys.version); sys.exit(int(sys.version_info < (3,12)))'
} else {
    $scriptFile = switch ($Task) {
        'publishPR' { "$PSScriptRoot\pull_requests.py" }
        'scope'     { "$PSScriptRoot\ci_scope.py" }
        'dashboard' { "$PSScriptRoot\..\backend\quality.py" }
        'analysis'  { "$PSScriptRoot\analysis.py" }
        'runner'    { "$PSScriptRoot\runner.py" }
        default     { "$PSScriptRoot\ci.py" }
    }
    $arguments = @($scriptFile)
    if ($scriptFile -eq "$PSScriptRoot\ci.py") { $arguments += $Task }
    if ($Task -eq 'analysis' -and $env:JENKINS_URL -and (Test-Path "$PSScriptRoot\reports\changes.txt")) {
        $arguments += @('--changes', "$PSScriptRoot\reports\changes.txt")
    }
    & $python -I -B -X utf8 -c 'import os,runpy,sys; sys.argv.pop(0); sys.path.insert(0,os.path.dirname(sys.argv[0])); runpy.run_path(sys.argv[0],run_name=__name__)' @arguments
}
exit $LASTEXITCODE
