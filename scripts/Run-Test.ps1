param(
    [Parameter(Mandatory = $true)][string]$ClassName,
    [Parameter(Mandatory = $true)][string]$Evidence,
    [string]$TestArgument = ''
)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$arguments = "powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts\Capture-Test.ps1 -ClassName $ClassName -Evidence $Evidence"
if ($TestArgument) { $arguments += " -TestArgument $TestArgument" }
$process = Start-Process "$env:WINDIR\System32\conhost.exe" -ArgumentList $arguments -Wait -PassThru
if ($process.ExitCode -ne 0) { throw "Test ou capture en echec : $ClassName ($($process.ExitCode))" }
Get-Content "test-output\$Evidence.txt" -Encoding UTF8
