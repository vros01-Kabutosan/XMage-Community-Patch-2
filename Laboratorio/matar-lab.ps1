$procs = Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -match 'XMageLabUIv2' }
foreach ($p in $procs) {
    Write-Output ("matando PID " + $p.ProcessId + " " + $p.Name)
    Stop-Process -Id $p.ProcessId -Force -ErrorAction SilentlyContinue
}
Start-Sleep -Seconds 2
Write-Output "lab detenido"
