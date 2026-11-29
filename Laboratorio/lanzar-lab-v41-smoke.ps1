$ErrorActionPreference = "Stop"
$labDir = "J:\MTG\Laboratorio\LAB-UI-1.4.62-V2"
$java = "J:\MTG\Instalacion-XMage\java\jre1.8.0_201\bin\java.exe"

# v41: para solo JVMs del laboratorio (prefs XMageLabUIv2), nunca el oficial
Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match 'XMageLabUIv2' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2

$seedDir = "$labDir\tools"
if (Test-Path "$seedDir\classes\PrefsSeed.class") {
    & $java "-Dxmage.prefs.node=XMageLabUIv2/mage/client" -cp "$seedDir\classes" PrefsSeed localhost 17191 KabutosanLab
    Write-Host "Preferencias de laboratorio sembradas (localhost:17191, usuario KabutosanLab)"
}

$srvJar = (Get-ChildItem -Path "$labDir\servidor\lib" -Filter "mage-server-*.jar").FullName | Select-Object -First 1
$cliJar = (Get-ChildItem -Path "$labDir\cliente\lib" -Filter "mage-client-*.jar").FullName | Select-Object -First 1

$srvArgs = @(
    "-Xmx1024m",
    "-Djava.util.prefs.userRoot=/Software/XMageLabUIv2srv",
    "-Dfile.encoding=UTF-8",
    "-Dsun.jnu.encoding=UTF-8",
    "-jar", "`"$srvJar`""
)
$srv = Start-Process -FilePath $java -ArgumentList $srvArgs -WorkingDirectory "$labDir\servidor" `
    -RedirectStandardOutput "$labDir\servidor-lab.log" -RedirectStandardError "$labDir\servidor-lab.err.log" `
    -WindowStyle Hidden -PassThru
Write-Host "Servidor PID $($srv.Id). Esperando puerto 17191..."
for ($i = 0; $i -lt 60; $i++) {
    Start-Sleep -Seconds 1
    if (Get-NetTCPConnection -LocalPort 17191 -State Listen -ErrorAction SilentlyContinue) {
        Write-Host "Servidor escuchando en 17191 tras $($i+1)s"
        break
    }
}

$cliArgs = @(
    "-Xmx2000m",
    "-Dxmage.prefs.node=XMageLabUIv2/mage/client",
    "-Dfile.encoding=UTF-8",
    "-Dsun.jnu.encoding=UTF-8",
    "-javaagent:`"$labDir\tools\smoke-agent\smoke-agent.jar=create,hotkeys,play`"",
    "-jar", "`"$cliJar`""
)
$cli = Start-Process -FilePath $java -ArgumentList $cliArgs -WorkingDirectory "$labDir\cliente" `
    -RedirectStandardOutput "$labDir\cliente-lab.log" -RedirectStandardError "$labDir\cliente-lab.err.log" `
    -WindowStyle Hidden -PassThru
Write-Host "Cliente de laboratorio con smoke-agent PID $($cli.Id)."
