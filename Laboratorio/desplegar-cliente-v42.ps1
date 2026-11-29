$ErrorActionPreference = "Stop"
$inst = "J:\MTG\Instalacion-XMage\xmage"
$src = "J:\MTG\Laboratorio\XMage-1.4.62V1-src\Mage.Client\target\mage-client-1.4.63.jar"
$dst = "$inst\mage-client\lib\mage-client-1.4.63.jar"

$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$bak = "$inst\backup-jars-1.4.63-$stamp`_v42\cliente"
New-Item -ItemType Directory -Force $bak | Out-Null
Copy-Item $dst "$bak\mage-client-1.4.63.jar"
Write-Host "backup del jar oficial: $bak"

# v42: solo el cliente oficial; nunca JVMs del laboratorio (prefs XMageLabUIv2)
$cli = Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match 'mage-client' -and $_.CommandLine -notmatch 'XMageLabUIv2' }
if ($cli) {
    Write-Host "cerrando cliente oficial PID $($cli.ProcessId)"
    Stop-Process -Id $cli.ProcessId -Force
    Start-Sleep -Seconds 2
} else {
    Write-Host "cliente oficial ya estaba cerrado"
}

Copy-Item $src $dst -Force
$sha = (Get-FileHash $dst -Algorithm SHA256).Hash
$shaLab = (Get-FileHash "J:\MTG\Laboratorio\LAB-UI-1.4.62-V2\cliente\lib\mage-client-1.4.63.jar" -Algorithm SHA256).Hash
Write-Host "SHA256 oficial: $sha"
Write-Host "SHA256 lab:     $shaLab"
if ($sha -ne $shaLab) { throw "El jar oficial no coincide con el verificado en laboratorio" }

$java = "J:\MTG\Instalacion-XMage\java\jre1.8.0_201\bin\java.exe"
$p = Start-Process -FilePath $java -ArgumentList @(
    "-Xms1g", "-Xmx3g",
    "-Dfile.encoding=UTF-8", "-Dsun.jnu.encoding=UTF-8",
    "-Djava.net.preferIPv4Stack=true", "-XX:+UseG1GC",
    "-jar", "`"$dst`""
) -WorkingDirectory "$inst\mage-client" `
  -RedirectStandardOutput "$inst\mage-client\client-console-v42.log" `
  -RedirectStandardError "$inst\mage-client\client-console-v42.err.log" -PassThru
Write-Host "cliente oficial arrancado PID $($p.Id)"
