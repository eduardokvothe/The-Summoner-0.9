$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
$root = "C:\Users\eduar\IdeaProjects\The-Summoner-0.9\src\main\resources\assets\the_summoner\textures\entity"
foreach ($name in @("orc_warrior", "orc_archer", "orc_shaman")) {
    $src = Join-Path $root ($name + ".png")
    $img = [System.Drawing.Bitmap]::FromFile($src)
    $bmp = New-Object System.Drawing.Bitmap $img.Width, $img.Height, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $rect = New-Object System.Drawing.Rectangle 0, 0, $img.Width, $img.Height
    $srcData = $img.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::ReadOnly, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $dstData = $bmp.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::WriteOnly, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $bytes = [Math]::Abs($srcData.Stride) * $img.Height
    $srcBuf = New-Object byte[] $bytes
    $dstBuf = New-Object byte[] $bytes
    [System.Runtime.InteropServices.Marshal]::Copy($srcData.Scan0, $srcBuf, 0, $bytes)
    for ($i = 0; $i -lt $bytes; $i += 4) {
        $b = $srcBuf[$i]; $g = $srcBuf[$i+1]; $r = $srcBuf[$i+2]; $a = $srcBuf[$i+3]
        if ($a -eq 0) {
            $dstBuf[$i] = $b; $dstBuf[$i+1] = $g; $dstBuf[$i+2] = $r; $dstBuf[$i+3] = $a
            continue
        }
        $max = [Math]::Max($r, [Math]::Max($g, $b))
        $min = [Math]::Min($r, [Math]::Min($g, $b))
        $avg = [int](($r + $g + $b) / 3)
        $isSkin = ($max - $min) -lt 28 -and $avg -ge 70 -and $avg -le 170
        $isEye = $r -gt 140 -and $g -lt 80 -and $b -lt 80
        if ($isSkin) {
            $v = [Math]::Min(245, $avg + 95)
            $dstBuf[$i] = [byte][Math]::Min(255, $v - 10)
            $dstBuf[$i+1] = [byte][Math]::Min(255, $v - 6)
            $dstBuf[$i+2] = [byte]$v
            $dstBuf[$i+3] = $a
        } elseif ($isEye) {
            $dstBuf[$i] = 62; $dstBuf[$i+1] = 48; $dstBuf[$i+2] = 210; $dstBuf[$i+3] = $a
        } else {
            $dstBuf[$i] = $b; $dstBuf[$i+1] = $g; $dstBuf[$i+2] = $r; $dstBuf[$i+3] = $a
        }
    }
    [System.Runtime.InteropServices.Marshal]::Copy($dstBuf, 0, $dstData.Scan0, $bytes)
    $img.UnlockBits($srcData)
    $bmp.UnlockBits($dstData)
    $img.Dispose()
    $out = Join-Path $root ($name + "_albino.png")
    $bmp.Save($out, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}
Write-Output "albino orc skins painted"
