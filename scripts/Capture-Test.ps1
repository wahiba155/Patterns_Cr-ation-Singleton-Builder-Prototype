param(
    [Parameter(Mandatory = $true)][string]$ClassName,
    [Parameter(Mandatory = $true)][string]$Evidence,
    [string]$TestArgument = '',
    [ValidateRange(1, 100)][int]$Repeat = 1
)
$ErrorActionPreference = 'Stop'
trap {
    ($_ | Out-String) | Set-Content -Path "$PSScriptRoot\..\target\capture-error.txt" -Encoding UTF8
    exit 1
}
Set-Location (Split-Path $PSScriptRoot -Parent)
. "$PSScriptRoot\env.ps1"
[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding
$Host.UI.RawUI.WindowTitle = "TP Design Patterns - $ClassName"
$log = Join-Path (Get-Location) "test-output\$Evidence.txt"
$image = Join-Path (Get-Location) "screenshots\$Evidence.png"
New-Item (Split-Path $log -Parent) -ItemType Directory -Force | Out-Null
New-Item (Split-Path $image -Parent) -ItemType Directory -Force | Out-Null
Add-Type @'
using System;
using System.Runtime.InteropServices;
public class ConsoleCapture {
    [DllImport("kernel32.dll")] public static extern IntPtr GetConsoleWindow();
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out Rect r);
    [DllImport("user32.dll")] public static extern bool MoveWindow(IntPtr h, int x, int y, int w, int height, bool repaint);
    [DllImport("user32.dll")] public static extern bool RedrawWindow(IntPtr h, IntPtr r, IntPtr region, uint flags);
    [DllImport("dwmapi.dll")] public static extern int DwmFlush();
    [StructLayout(LayoutKind.Sequential)] public struct Rect { public int L, T, R, B; }
}
'@
$window = [ConsoleCapture]::GetConsoleWindow()
[ConsoleCapture]::ShowWindow($window, 9) | Out-Null
[ConsoleCapture]::MoveWindow($window, 0, 0, 1280, 680, $true) | Out-Null
[ConsoleCapture]::SetForegroundWindow($window) | Out-Null
Clear-Host
$command = "java -cp `"target/classes;target/dependency/*`" net.enset.test.$ClassName $TestArgument".TrimEnd()
$command | Set-Content -Path $log -Encoding UTF8
Write-Host $command
$javaArguments = @('-Dfile.encoding=UTF-8', '-cp', 'target/classes;target/dependency/*', "net.enset.test.$ClassName")
if ($TestArgument) { $javaArguments += $TestArgument }
$anomalies = 0
$result = 0
for ($run = 1; $run -le $Repeat; $run++) {
    if ($Repeat -gt 1) {
        Clear-Host
        Write-Host $command
        "=== Execution $run / $Repeat (nouvelle JVM) ===" | Out-File -FilePath $log -Encoding UTF8 -Append
        Write-Host "=== Execution $run / $Repeat (nouvelle JVM) ==="
    }
    & java @javaArguments 2>&1 | ForEach-Object {
        if ("$_".StartsWith('ANOMALIE')) { $anomalies++ }
        $_ | Out-File -FilePath $log -Encoding UTF8 -Append
        Write-Host $_
    }
    if ($LASTEXITCODE -ne 0) { $result = $LASTEXITCODE; break }
}
if ($Repeat -gt 1) {
    $summary = "Repetitions : $Repeat ; executions avec anomalie : $anomalies"
    $summary | Out-File -FilePath $log -Encoding UTF8 -Append
    Write-Host $summary
}
"Code de sortie : $result" | Out-File -FilePath $log -Encoding UTF8 -Append
Write-Host "Code de sortie : $result"
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms
[ConsoleCapture]::ShowWindow($window, 9) | Out-Null
[ConsoleCapture]::MoveWindow($window, 0, 0, 1280, 680, $true) | Out-Null
[ConsoleCapture]::SetForegroundWindow($window) | Out-Null
$position = $Host.UI.RawUI.WindowPosition
$position.Y = [Math]::Max(0, $Host.UI.RawUI.CursorPosition.Y - $Host.UI.RawUI.WindowSize.Height + 1)
$Host.UI.RawUI.WindowPosition = $position
[ConsoleCapture]::RedrawWindow($window, [IntPtr]::Zero, [IntPtr]::Zero, 0x185) | Out-Null
# Laisse le temps au terminal de terminer son rendu, sans modifier sa sortie.
Start-Sleep -Milliseconds 500
[ConsoleCapture]::DwmFlush() | Out-Null
$rect = New-Object ConsoleCapture+Rect
[ConsoleCapture]::GetWindowRect($window, [ref]$rect) | Out-Null
$width = $rect.R - $rect.L
$height = $rect.B - $rect.T
if ($width -le 0 -or $height -le 0) { throw 'Aucune console visible a capturer.' }
$bitmap = New-Object System.Drawing.Bitmap $width,$height
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
try {
    $graphics.CopyFromScreen($rect.L, $rect.T, 0, 0, $bitmap.Size)
    $bitmap.Save($image, [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $graphics.Dispose()
    $bitmap.Dispose()
}
exit $result
