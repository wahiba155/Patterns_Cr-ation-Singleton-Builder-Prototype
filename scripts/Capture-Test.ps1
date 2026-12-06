param(
    [Parameter(Mandatory = $true)][string]$ClassName,
    [Parameter(Mandatory = $true)][string]$Evidence,
    [string]$TestArgument = ''
)
$ErrorActionPreference = 'Stop'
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
    [DllImport("dwmapi.dll")] public static extern int DwmFlush();
    [StructLayout(LayoutKind.Sequential)] public struct Rect { public int L, T, R, B; }
}
'@
$window = [ConsoleCapture]::GetConsoleWindow()
[ConsoleCapture]::ShowWindow($window, 3) | Out-Null
[ConsoleCapture]::SetForegroundWindow($window) | Out-Null
Clear-Host
$command = "java -cp `"target/classes;target/dependency/*`" net.enset.test.$ClassName $TestArgument".TrimEnd()
$command | Set-Content -Path $log -Encoding UTF8
Write-Host $command
$javaArguments = @('-Dfile.encoding=UTF-8', '-cp', 'target/classes;target/dependency/*', "net.enset.test.$ClassName")
if ($TestArgument) { $javaArguments += $TestArgument }
& java @javaArguments 2>&1 | ForEach-Object {
    $_ | Out-File -FilePath $log -Encoding UTF8 -Append
    Write-Host $_
}
$result = $LASTEXITCODE
"Code de sortie : $result" | Out-File -FilePath $log -Encoding UTF8 -Append
Write-Host "Code de sortie : $result"
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms
[ConsoleCapture]::DwmFlush() | Out-Null
$rect = New-Object ConsoleCapture+Rect
[ConsoleCapture]::GetWindowRect($window, [ref]$rect) | Out-Null
$screen = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$left = [Math]::Max(0, $rect.L)
$top = [Math]::Max(0, $rect.T)
$width = [Math]::Min($screen.Right, $rect.R) - $left
$height = [Math]::Min($screen.Bottom, $rect.B) - $top
if ($width -le 0 -or $height -le 0) { throw 'Aucune console visible a capturer.' }
$bitmap = New-Object System.Drawing.Bitmap $width,$height
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
try {
    $graphics.CopyFromScreen($left, $top, 0, 0, $bitmap.Size)
    $bitmap.Save($image, [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $graphics.Dispose()
    $bitmap.Dispose()
}
exit $result
