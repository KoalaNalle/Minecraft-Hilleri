# Print only the selected JDK path: gradlew.bat reads stdout into its local JAVA_HOME.
$ErrorActionPreference = 'Stop'
$candidateHomes = [System.Collections.Generic.List[string]]::new()
if ($env:JAVA_HOME) { $candidateHomes.Add($env:JAVA_HOME.Trim('"')) }
$pathJava = Get-Command java.exe -ErrorAction SilentlyContinue
if ($pathJava) { $candidateHomes.Add((Split-Path (Split-Path $pathJava.Source -Parent) -Parent)) }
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
if ($selectedJdk) { Write-Output $selectedJdk }
