param(
    [Parameter(Mandatory = $true)][string]$ClassName,
    [Parameter(Mandatory = $true)][string]$Evidence,
    [string]$TestArgument = '',
    [ValidateRange(1, 100)][int]$Repeat = 1
)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$started = Get-Date
$arguments = "powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts\Capture-Test.ps1 -ClassName $ClassName -Evidence $Evidence -Repeat $Repeat"
if ($TestArgument) { $arguments += " -TestArgument $TestArgument" }
$process = Start-Process "$env:WINDIR\System32\conhost.exe" -ArgumentList $arguments -Wait -PassThru
if ($process.ExitCode -ne 0) { throw "Test ou capture en echec : $ClassName ($($process.ExitCode))" }
$image = Get-Item "screenshots\$Evidence.png" -ErrorAction SilentlyContinue
if (-not $image -or $image.LastWriteTime -lt $started) {
    throw "Capture absente ou non actualisee : $Evidence. Voir target/capture-error.txt."
}
$output = Get-Content "test-output\$Evidence.txt" -Encoding UTF8
if ($output[-1] -ne 'Code de sortie : 0') { throw "Test Java en echec : $ClassName" }
$output
