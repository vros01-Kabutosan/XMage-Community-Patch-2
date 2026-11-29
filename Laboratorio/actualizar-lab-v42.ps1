$ErrorActionPreference = "Stop"
$labDir = "J:\MTG\Laboratorio\LAB-UI-1.4.62-V2"
$newJar = "J:\MTG\Laboratorio\XMage-1.4.62V1-src\Mage.Client\target\mage-client-1.4.63.jar"

# v42: solo JVMs del laboratorio (prefs XMageLabUIv2), nunca el oficial
Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match 'XMageLabUIv2' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2

$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$backupDir = "$labDir\cliente\backup-jars-1.4.63-${stamp}_v42"
New-Item -ItemType Directory -Path $backupDir -Force | Out-Null

$cliJar = (Get-ChildItem -Path "$labDir\cliente\lib" -Filter "mage-client-*.jar").FullName | Select-Object -First 1
Copy-Item $cliJar "$backupDir\" -Force
Write-Host "Backup del jar anterior: $backupDir"

Copy-Item $newJar $cliJar -Force
$shaNew = (Get-FileHash $newJar -Algorithm SHA256).Hash
$shaLab = (Get-FileHash $cliJar -Algorithm SHA256).Hash
if ($shaNew -ne $shaLab) { throw "SHA distinto tras copiar el jar al laboratorio" }
Write-Host "Jar v42 copiado al laboratorio. SHA256: $shaLab"
