function Copy-VerifiedAgentJar([string]$Target, [string]$Workspace, [string]$Expected) {
    if ($Expected -notmatch '^[0-9a-fA-F]{64}$') { throw 'Missing package SHA-256' }
    $files = @(Get-ChildItem -LiteralPath $Target -File -Filter '*.jar')
    if ($files.Count -ne 1) { throw 'Unexpected jar count' }
    $copy = Join-Path $Workspace 'agent-app.jar'
    [IO.File]::Copy($files[0].FullName, $copy, $false)
    if ((Get-FileHash -LiteralPath $copy -Algorithm SHA256).Hash -ne $Expected) {
        throw 'Agent JAR SHA-256 mismatch'
    }
    return $copy
}
