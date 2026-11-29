Add-Type -AssemblyName System.Drawing
$src = (Get-ChildItem 'J:\MTG\Laboratorio\LAB-UI-1.4.62-V2\capturas\v41-lab-*.png' | Sort-Object LastWriteTime | Select-Object -Last 1).FullName
Write-Output ("src: " + $src)
$outDir = 'C:\Users\vros0\.qoder\tmp\J--MTG\crops'
$img = [System.Drawing.Image]::FromFile($src)
$regions = @(
    @{ Name = 'sonda-izq'; X = 1240; Y = 1130; W = 968; H = 70 },
    @{ Name = 'sonda-der'; X = 1890; Y = 700; W = 318; H = 380 },
    @{ Name = 'battlefield'; X = 280; Y = 140; W = 1500; H = 520 }
)
$stamp = Get-Date -Format 'HHmmss'
foreach ($r in $regions) {
    $bmp = New-Object System.Drawing.Bitmap($r.W, $r.H)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.DrawImage($img, (New-Object System.Drawing.Rectangle(0, 0, $r.W, $r.H)), (New-Object System.Drawing.Rectangle($r.X, $r.Y, $r.W, $r.H)), [System.Drawing.GraphicsUnit]::Pixel)
    $g.Dispose()
    $dest = Join-Path $outDir ($r.Name + '-' + $stamp + '.png')
    $bmp.Save($dest, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Output ("crop: " + $dest)
}
$img.Dispose()
