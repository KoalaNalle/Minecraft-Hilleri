param([Parameter(ValueFromRemainingArguments = $true)][string[]]$GradleArgs = @('build'))
$ErrorActionPreference = 'Stop'
Push-Location -LiteralPath $PSScriptRoot
try {
    & (Join-Path $PSScriptRoot 'gradlew.bat') @GradleArgs
    $buildExit = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $buildExit
