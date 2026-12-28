Add-Type -AssemblyName System.Drawing

function C($hex) { [System.Drawing.ColorTranslator]::FromHtml($hex) }

function Shade($color, $delta) {
    [System.Drawing.Color]::FromArgb(255,
        [Math]::Max(0, [Math]::Min(255, $color.R + $delta)),
        [Math]::Max(0, [Math]::Min(255, $color.G + $delta)),
        [Math]::Max(0, [Math]::Min(255, $color.B + $delta)))
}

function PaintGuard($path, $p) {
    $bmp = New-Object System.Drawing.Bitmap 128, 64
    $rnd = New-Object System.Random 18

    function Fill($x, $y, $w, $h, $color, $noise = 6) {
        for ($i = 0; $i -lt $w; $i++) {
            for ($j = 0; $j -lt $h; $j++) {
                $d = if ($noise -gt 0) { $rnd.Next(-$noise, $noise + 1) } else { 0 }
                $bmp.SetPixel($x + $i, $y + $j, (Shade $color $d))
            }
        }
    }
    function Cube($u, $v, $w, $h, $d, $color) {
        Fill ($u + $d) $v $w $d (Shade $color 12)
        Fill ($u + $d + $w) $v $w $d (Shade $color -20)
        Fill $u ($v + $d) (2 * ($w + $d)) $h $color
        Fill $u ($v + $d) $d $h (Shade $color -10)
        Fill ($u + $d + $w) ($v + $d) $d $h (Shade $color -10)
        Fill ($u + 2 * $d + $w) ($v + $d) $w $h (Shade $color -16)
    }
    function Px($x, $y, $color) { $bmp.SetPixel($x, $y, $color) }
    function Row($x, $y, $w, $color) { Fill $x $y $w 1 $color 0 }

    $skin = C $p.skin; $skinD = Shade $skin -28; $hair = C $p.hair
    $steel = C $p.steel; $steelD = Shade $steel -40; $steelL = Shade $steel 35
    $cloth = C $p.cloth; $clothD = Shade $cloth -25; $gold = C $p.trim
    $leather = C '#5b3a22'; $leatherD = C '#3b2414'

    # Cabeça
    Cube 0 0 8 8 8 $skin
    Fill 8 0 8 8 $hair
    Fill 0 8 32 2 $hair
    Fill 24 10 8 4 $hair
    Fill 0 10 3 3 $hair; Fill 21 10 3 3 $hair
    # Rosto
    Row 9 10 2 $hair; Row 13 10 2 $hair
    Px 9 11 (C '#f8f8f8'); Px 10 11 (C $p.eye)
    Px 13 11 (C $p.eye); Px 14 11 (C '#f8f8f8')
    Fill 11 12 2 1 $skinD 0
    Px 9 12 $skinD; Px 14 12 $skinD
    Row 10 13 4 $hair
    Row 11 14 2 (C '#7a3b32')
    Px 10 14 $hair; Px 13 14 $hair
    Row 9 15 6 $hair
    Row 11 15 2 (Shade $hair 15)

    # Elmo
    Cube 32 0 9 3 9 $steel
    Row 32 11 36 $steelD
    Fill 45 9 1 3 $gold 0
    Cube 68 0 1 5 9 $steel
    Row 68 13 20 $steelD
    Cube 88 0 8 5 1 $steelD
    Cube 106 0 1 2 7 $cloth

    # Corpo e tabardo
    Cube 16 16 8 12 4 $steelD
    Fill 16 29 24 1 $leather 0
    Cube 56 16 7 10 1 $cloth
    Row 57 26 7 $gold; Row 57 17 7 $gold
    Fill 60 19 1 5 $gold 0; Fill 59 20 3 1 $gold 0; Fill 59 22 3 1 $gold 0

    foreach ($a in @(@(40, 16), @(32, 48))) {
        Cube $a[0] $a[1] 4 12 4 $steelD
        Fill $a[0] ($a[1] + 4 + 7) 16 3 $leather
        Fill $a[0] ($a[1] + 4 + 10) 16 2 $skin
        Fill ($a[0] + 8) $a[1] 4 4 $skinD
    }
    Cube 72 16 5 4 5 $steel
    Row 72 24 20 $gold

    foreach ($l in @(@(0, 16), @(16, 48))) {
        Cube $l[0] $l[1] 4 12 4 (C '#3a4250')
        Fill $l[0] ($l[1] + 4 + 5) 16 2 $steel
        Fill $l[0] ($l[1] + 4 + 8) 16 4 $leatherD
    }

    Cube 0 32 9 14 1 $clothD
    Row 0 46 20 $gold

    Cube 92 16 1 1 9 $leather
    Cube 92 26 4 1 1 $gold
    Cube 88 32 1 2 11 $steelL
    Cube 112 32 1 8 7 $cloth
    Fill 115 41 1 4 $gold 0; Fill 114 42 3 1 $gold 0
    Fill 123 41 1 4 $gold 0; Fill 122 42 3 1 $gold 0

    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

$root = Join-Path $PSScriptRoot '..\src\main\resources\assets\the_summoner\textures\entity'
PaintGuard (Join-Path $root 'hominum_guard.png') @{ skin='#c89a78'; hair='#4a2f1c'; eye='#2f5f9e'; steel='#aeb6c0'; cloth='#2456a8'; trim='#e2b54a' }
PaintGuard (Join-Path $root 'ether_warden.png') @{ skin='#6d5a86'; hair='#1e1430'; eye='#7ef9ff'; steel='#3d3350'; cloth='#6b2fa3'; trim='#9ff3ff' }
