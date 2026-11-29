param(
  [int]$WaitSeconds = 20,
  [string]$OutBase = "J:\MTG\Laboratorio\capturas-v41-oficial"
)
Start-Sleep -Seconds $WaitSeconds
$cliProc = Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match 'mage-client' -and $_.CommandLine -notmatch 'XMageLabUIv2' } | Select-Object -First 1
if (-not $cliProc) { Write-Error "No se encontro el cliente oficial"; exit 1 }
$proc = Get-Process -Id $cliProc.ProcessId
for ($i = 0; $i -lt 30; $i++) {
    if ($proc.MainWindowHandle -ne 0) { break }
    Start-Sleep -Seconds 2
    $proc = Get-Process -Id $cliProc.ProcessId
}
if ($proc.MainWindowHandle -eq 0) { Write-Error "El cliente oficial no tiene ventana"; exit 1 }
$env:XCP_HWND = "$($proc.MainWindowHandle)"
Write-Host "Capturando HWND $($env:XCP_HWND)"
$out1 = "$OutBase-$(Get-Date -Format 'HHmmss').png"
& "J:\MTG\Laboratorio\LAB-UI-1.4.62-V2\tools\ui.ps1" -Action capture -Out $out1
Write-Host "captura oficial: $out1"