# Install the observer in the disposable test output only.
$ErrorActionPreference = 'Stop'
$repo = Join-Path $HOME '.m2\repository'
$libs = @(
    "$repo\org\junit\jupiter\junit-jupiter-api\5.12.2\junit-jupiter-api-5.12.2.jar"
    "$repo\org\junit\platform\junit-platform-commons\1.12.2\junit-platform-commons-1.12.2.jar"
    "$repo\org\apiguardian\apiguardian-api\1.1.2\apiguardian-api-1.1.2.jar"
    "$repo\org\seleniumhq\selenium\selenium-api\4.27.0\selenium-api-4.27.0.jar"
)
$out = Join-Path $PSScriptRoot '..\backend\target\test-classes'
$services = Join-Path $out 'META-INF\services'
New-Item -ItemType Directory -Path $services -Force | Out-Null
& javac.exe -proc:none --release 17 -cp ($libs -join ';') -d $out "$PSScriptRoot\FailureScreen.java"
if ($LASTEXITCODE) { throw 'Failure screen observer compilation failed' }
Set-Content -LiteralPath "$services\org.junit.jupiter.api.extension.Extension" -Value 'com.liftsafe.observation.FailureScreen' -Encoding ASCII
