param([Parameter(ValueFromRemainingArguments = $true)][string[]]$GradleArgs = @('build'))

$ErrorActionPreference = 'Stop'
$previousJavaHome = $env:JAVA_HOME
$candidateHomes = [System.Collections.Generic.List[string]]::new()
if ($env:JAVA_HOME) { $candidateHomes.Add($env:JAVA_HOME) }
foreach ($jdkRoot in @("$env:USERPROFILE\.gradle\jdks", "$env:USERPROFILE\.jdks",
        "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Java", "$env:ProgramFiles\Microsoft")) {
    if (Test-Path -LiteralPath $jdkRoot) {
        foreach ($jdkDirectory in Get-ChildItem -LiteralPath $jdkRoot -Directory) {
            $candidateHomes.Add($jdkDirectory.FullName)
            foreach ($nestedJdk in Get-ChildItem -LiteralPath $jdkDirectory.FullName -Directory) {
                if (Test-Path -LiteralPath (Join-Path $nestedJdk.FullName 'release')) { $candidateHomes.Add($nestedJdk.FullName) }
            }
        }
    }
}
$candidateHomes.Add("$env:APPDATA\PrismLauncher\java\java-runtime-epsilon")
$selectedJdk = $null
$selectedVersion = 0
foreach ($candidate in $candidateHomes) {
    $releaseFile = Join-Path $candidate 'release'
    if ((Test-Path -LiteralPath $releaseFile) -and (Test-Path -LiteralPath (Join-Path $candidate 'bin/javac.exe'))) {
        $versionLine = Get-Content -LiteralPath $releaseFile | Where-Object { $_ -match '^JAVA_VERSION="(\d+)' } | Select-Object -First 1
        if ($versionLine -match '^JAVA_VERSION="(\d+)') {
            $majorVersion = [int]$Matches[1]
            if ($majorVersion -ge 17 -and $majorVersion -le 25 -and $majorVersion -gt $selectedVersion) {
                $selectedJdk = $candidate
                $selectedVersion = $majorVersion
            }
        }
    }
}
if (-not $selectedJdk) {
    throw 'Install JDK 25 and set JAVA_HOME to its folder. Gradle needs JDK 17 or newer to start and provisions JDK 25 for Minecraft.'
}
try {
    $env:JAVA_HOME = $selectedJdk
    Push-Location -LiteralPath $PSScriptRoot
    Write-Host "Using Java $selectedVersion from $selectedJdk"
    & (Join-Path $PSScriptRoot 'gradlew.bat') @GradleArgs
    $buildExit = $LASTEXITCODE
} finally {
    Pop-Location
    $env:JAVA_HOME = $previousJavaHome
}
exit $buildExit
