$ErrorActionPreference = "Stop"
Get-CimInstance Win32_Process -Filter "Name='java.exe'" | ForEach-Object {
    $cmd = $_.CommandLine
    if ($cmd.Length -gt 260) { $cmd = $cmd.Substring(0, 260) }
    Write-Host ("PID " + $_.ProcessId + " :: " + $cmd)
}
Write-Host "--- listener 17171 ---"
Get-NetTCPConnection -LocalPort 17171 -State Listen -ErrorAction SilentlyContinue | ForEach-Object { Write-Host ("17171 PID " + $_.OwningProcess) }
Write-Host "--- cliente oficial lib ---"
Get-ChildItem "J:\MTG\Instalacion-XMage\xmage" -Directory | ForEach-Object { Write-Host $_.Name }