param(
  [int]$WaitSeconds = 100,
  [string]$OutBase = "J:\MTG\Laboratorio\LAB-UI-1.4.62-V2\capturas\v41-lab"
)
$labDir = "J:\MTG\Laboratorio\LAB-UI-1.4.62-V2"
Start-Sleep -Seconds $WaitSeconds

$cliProc = Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match 'XMageLabUIv2' -and $_.CommandLine -match 'mage-client' } | Select-Object -First 1
if (-not $cliProc) { Write-Error "No se encontro el cliente del laboratorio"; exit 1 }
$proc = Get-Process -Id $cliProc.ProcessId
for ($i = 0; $i -lt 30; $i++) {
    if ($proc.MainWindowHandle -ne 0) { break }
    Start-Sleep -Seconds 2
    $proc = Get-Process -Id $cliProc.ProcessId
}
if ($proc.MainWindowHandle -eq 0) { Write-Error "El cliente del laboratorio no tiene ventana"; exit 1 }
$env:XCP_HWND = "$($proc.MainWindowHandle)"
Write-Host "Capturando HWND $($env:XCP_HWND)"

$out1 = "$OutBase-$(Get-Date -Format 'HHmmss').png"
& "$labDir\tools\ui.ps1" -Action capture -Out $out1
Write-Host "captura 1: $out1"
Start-Sleep -Seconds 45
$out2 = "$OutBase-$(Get-Date -Format 'HHmmss').png"
& "$labDir\tools\ui.ps1" -Action capture -Out $out2
Write-Host "captura 2: $out2"
