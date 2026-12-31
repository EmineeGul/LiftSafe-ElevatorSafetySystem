# Use only the current account's local cache. Never search PATH or download.
$chrome = Get-Item -LiteralPath "$env:ProgramW6432\Google\Chrome\Application\chrome.exe" -ErrorAction Stop
$version = [version]$chrome.VersionInfo.ProductVersion
$build = $version.ToString(3)
$profileRoot = if ([Security.Principal.WindowsIdentity]::GetCurrent().IsSystem) {
    "$env:SystemRoot\SysWOW64\config\systemprofile"
} else { $env:USERPROFILE }
$driver = Get-ChildItem -LiteralPath "$profileRoot\.cache\selenium\chromedriver\win64" -Directory -ErrorAction Stop |
    Where-Object { $_.Name -match ('^' + [regex]::Escape($build) + '\.\d+$') } |
    Sort-Object { [version]$_.Name } -Descending |
    ForEach-Object { Join-Path $_.FullName 'chromedriver.exe' } |
    Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
if (!$driver) { throw "Missing local ChromeDriver $build.x" }
$description = & $driver --version
if ($LASTEXITCODE -ne 0 -or $description -notmatch '^ChromeDriver (\d+\.\d+\.\d+\.\d+) ' -or
    ([version]$Matches[1]).ToString(3) -ne $build) { throw 'Incompatible local ChromeDriver' }
Write-Host "Chrome $version ChromeDriver $($Matches[1])"
$env:LIFTSAFE_CHROME = $chrome.FullName
$env:LIFTSAFE_CHROMEDRIVER = $driver
$env:SE_OFFLINE = 'true'
