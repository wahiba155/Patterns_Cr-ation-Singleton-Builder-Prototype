# Charge les outils pour cette session PowerShell uniquement.
$ErrorActionPreference = 'Stop'
if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    if (-not $env:JAVA_HOME) {
        $env:JAVA_HOME = Join-Path $env:USERPROFILE '.jdks\openjdk-17.0.2'
    }
    if (-not (Test-Path "$env:JAVA_HOME\bin\javac.exe")) {
        throw 'JDK introuvable : definir JAVA_HOME vers un JDK 17 ou plus recent.'
    }
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
$mavenCommand = Get-Command mvn -ErrorAction SilentlyContinue
if ($mavenCommand) {
    $Maven = $mavenCommand.Source
} else {
    $cachedMaven = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.9" -Filter mvn.cmd -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $cachedMaven) {
        throw 'Maven introuvable : ajouter son dossier bin au PATH.'
    }
    $Maven = $cachedMaven.FullName
}
