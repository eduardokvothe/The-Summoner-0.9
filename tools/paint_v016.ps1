$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
$root = "C:\Users\eduar\IdeaProjects\The-Summoner-0.9\src\main\resources\assets\the_summoner"
function C([string]$hex) { [System.Drawing.ColorTranslator]::FromHtml($hex) }
function SetP($bmp, [int]$x, [int]$y, $color) {
    if ($x -ge 0 -and $y -ge 0 -and $x -lt $bmp.Width -and $y -lt $bmp.Height) { $bmp.SetPixel($x, $y, $color) }
}
function Fill($bmp, [int]$x, [int]$y, [int]$w, [int]$h, $color) {
    for ($yy = $y; $yy -lt $y + $h; $yy++) { for ($xx = $x; $xx -lt $x + $w; $xx++) { SetP $bmp $xx $yy $color } }
}
function Save($bmp, $path) {
    $dir = Split-Path $path
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}
function Icon([string]$name, $base, $accent) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    Fill $bmp 0 0 16 16 ([System.Drawing.Color]::FromArgb(0,0,0,0))
    Fill $bmp 3 3 10 10 $base
    Fill $bmp 5 5 6 6 $accent
    Save $bmp (Join-Path $root "textures\item\$name.png")
}
Icon "mana_crystal" (C "#38BDF8") (C "#E0F2FE")
Icon "ether_shard" (C "#7C3AED") (C "#DDD6FE")
Icon "orc_token" (C "#854D0E") (C "#FDE68A")
Icon "summoner_chalk" (C "#E7E5E4") (C "#A8A29E")
Icon "healing_salve" (C "#16A34A") (C "#BBF7D0")
Icon "battlemage_staff" (C "#1E3A5F") (C "#D4A017")
Icon "hominum_blade" (C "#9CA3AF") (C "#1E3A5F")
Icon "ether_glaive" (C "#0F766E") (C "#67E8F9")
Icon "mana_lantern" (C "#0EA5E9") (C "#FDE68A")
Icon "ether_crystal" (C "#6D28D9") (C "#C4B5FD")
Icon "pentacle_stone" (C "#1C1917") (C "#D4A017")

foreach ($b in @("mana_lantern","ether_crystal","pentacle_stone")) {
    $src = Join-Path $root "textures\item\$b.png"
    Copy-Item $src (Join-Path $root "textures\block\$b.png") -Force
}

# drake entity texture from wyvern
$wyvern = Join-Path $root "textures\entity\wyvern.png"
$drake = Join-Path $root "textures\entity\drake.png"
if (Test-Path $wyvern) {
    $img = [System.Drawing.Bitmap]::FromFile($wyvern)
    $bmp = New-Object System.Drawing.Bitmap $img.Width, $img.Height
    for ($y = 0; $y -lt $img.Height; $y++) {
        for ($x = 0; $x -lt $img.Width; $x++) {
            $p = $img.GetPixel($x, $y)
            if ($p.A -eq 0) { $bmp.SetPixel($x, $y, $p); continue }
            $bmp.SetPixel($x, $y, [System.Drawing.Color]::FromArgb($p.A, [Math]::Min(255, $p.R + 40), [Math]::Max(0, $p.G - 10), [Math]::Max(0, $p.B - 20)))
        }
    }
    $img.Dispose()
    Save $bmp $drake
}

# scroll drake
$scroll = New-Object System.Drawing.Bitmap 16, 16
Fill $scroll 0 0 16 16 ([System.Drawing.Color]::FromArgb(0,0,0,0))
Fill $scroll 2 1 12 14 (C "#E8D7A8")
Fill $scroll 1 2 1 12 (C "#8B6914")
Fill $scroll 14 2 1 12 (C "#8B6914")
Fill $scroll 4 5 8 5 (C "#B45309")
Fill $scroll 3 6 2 2 (C "#F97316")
Fill $scroll 11 6 2 2 (C "#F97316")
SetP $scroll 6 6 (C "#FEF08A")
SetP $scroll 9 6 (C "#FEF08A")
Save $scroll (Join-Path $root "textures\item\scroll_drake.png")
Write-Output "v0.16 textures painted"
