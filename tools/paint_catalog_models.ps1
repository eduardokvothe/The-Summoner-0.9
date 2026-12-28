$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$root = Split-Path $PSScriptRoot -Parent
$javaPath = Join-Path $root "src\client\java\com\thesummoner\client\model\CatalogDemonModel.java"
$outDir = Join-Path $root "src\main\resources\assets\the_summoner\textures\entity"
$java = Get-Content -Raw -Path $javaPath

$palettes = @{
    barkling   = @{ body = "#6B4F2A"; dark = "#3F2A14"; accent = "#C4B59A"; belly = "#8A6A3E"; eye = "#F8E7A0"; extra = "#E8DCC0" }
    arach      = @{ body = "#1F1630"; dark = "#120C1C"; accent = "#6D28D9"; belly = "#2A1D40"; eye = "#F43F5E"; extra = "#4C1D95" }
    kamaitachi = @{ body = "#A16207"; dark = "#6B3F08"; accent = "#FDE68A"; belly = "#D4A017"; eye = "#111827"; extra = "#F5E6C8" }
    raiju      = @{ body = "#1D4ED8"; dark = "#1E3A8A"; accent = "#67E8F9"; belly = "#3B82F6"; eye = "#F8FAFC"; extra = "#93C5FD" }
    felid      = @{ body = "#1C1917"; dark = "#0C0A09"; accent = "#A8A29E"; belly = "#292524"; eye = "#FACC15"; extra = "#44403C" }
    anubid     = @{ body = "#292524"; dark = "#1C1917"; accent = "#D6D3D1"; belly = "#44403C"; eye = "#F59E0B"; extra = "#C4A574" }
    lycan      = @{ body = "#57534E"; dark = "#292524"; accent = "#E7E5E4"; belly = "#78716C"; eye = "#F97316"; extra = "#A8A29E" }
    caladrius  = @{ body = "#F8FAFC"; dark = "#CBD5E1"; accent = "#E2E8F0"; belly = "#F1F5F9"; eye = "#38BDF8"; extra = "#FFFFFF" }
    gryphowl   = @{ body = "#7C5A3A"; dark = "#4A3422"; accent = "#F5E6C8"; belly = "#A67C52"; eye = "#FDE047"; extra = "#D6C4A8" }
    chamrosh   = @{ body = "#B45309"; dark = "#7C2D12"; accent = "#FDE68A"; belly = "#D97706"; eye = "#FEF3C7"; extra = "#FBBF24" }
    shrike     = @{ body = "#111827"; dark = "#030712"; accent = "#6B7280"; belly = "#1F2937"; eye = "#F87171"; extra = "#374151" }
    vesp       = @{ body = "#CA8A04"; dark = "#1C1917"; accent = "#1C1917"; belly = "#EAB308"; eye = "#FEF08A"; extra = "#FDE047" }
    strix      = @{ body = "#44403C"; dark = "#1C1917"; accent = "#DC2626"; belly = "#57534E"; eye = "#FDBA74"; extra = "#78716C" }
    hydra      = @{ body = "#14532D"; dark = "#052E16"; accent = "#86EFAC"; belly = "#166534"; eye = "#FACC15"; extra = "#111827" }
    sobek      = @{ body = "#3F6212"; dark = "#1A2E05"; accent = "#A3E635"; belly = "#4D7C0F"; eye = "#FEF08A"; extra = "#365314" }
    nanaue     = @{ body = "#1E3A5F"; dark = "#0F1C33"; accent = "#93C5FD"; belly = "#334155"; eye = "#F8FAFC"; extra = "#64748B" }
    oni        = @{ body = "#B91C1C"; dark = "#7F1D1D"; accent = "#FECACA"; belly = "#DC2626"; eye = "#FEF08A"; extra = "#FBBF24" }
    hippogriff = @{ body = "#92400E"; dark = "#78350F"; accent = "#FDE68A"; belly = "#B45309"; eye = "#FEF3C7"; extra = "#F5E6C8" }
    sleipnir   = @{ body = "#44403C"; dark = "#1C1917"; accent = "#D6D3D1"; belly = "#57534E"; eye = "#F8FAFC"; extra = "#A8A29E" }
    ahool      = @{ body = "#3F3F46"; dark = "#18181B"; accent = "#A1A1AA"; belly = "#52525B"; eye = "#F43F5E"; extra = "#27272A" }
    wraith     = @{ body = "#1E1B4B"; dark = "#0F0A1F"; accent = "#A78BFA"; belly = "#312E81"; eye = "#E0E7FF"; extra = "#C4B5FD" }
    gremlin    = @{ body = "#3F6212"; dark = "#1A2E05"; accent = "#A3E635"; belly = "#4D7C0F"; eye = "#FEF08A"; extra = "#365314" }
    manticore  = @{ body = "#9A3412"; dark = "#7C2D12"; accent = "#FDBA74"; belly = "#C2410C"; eye = "#FEF3C7"; extra = "#F97316" }
    barghest   = @{ body = "#171717"; dark = "#0A0A0A"; accent = "#DC2626"; belly = "#262626"; eye = "#F97316"; extra = "#44403C" }
}

function ColorOf([string]$hex) {
    return [System.Drawing.ColorTranslator]::FromHtml($hex)
}

function Shade([System.Drawing.Color]$c, [int]$delta) {
    $r = [Math]::Max(0, [Math]::Min(255, $c.R + $delta))
    $g = [Math]::Max(0, [Math]::Min(255, $c.G + $delta))
    $b = [Math]::Max(0, [Math]::Min(255, $c.B + $delta))
    return [System.Drawing.Color]::FromArgb(255, $r, $g, $b)
}

function FillRect($bmp, [int]$x, [int]$y, [int]$w, [int]$h, $color) {
    if ($w -le 0 -or $h -le 0) { return }
    for ($yy = $y; $yy -lt ($y + $h); $yy++) {
        for ($xx = $x; $xx -lt ($x + $w); $xx++) {
            if ($xx -ge 0 -and $yy -ge 0 -and $xx -lt $bmp.Width -and $yy -lt $bmp.Height) {
                $bmp.SetPixel($xx, $yy, $color)
            }
        }
    }
}

function MarkOccupied($grid, [int]$x, [int]$y, [int]$w, [int]$h, [string]$tag, $errors) {
    if ($w -le 0 -or $h -le 0) { return }
    for ($yy = $y; $yy -lt ($y + $h); $yy++) {
        for ($xx = $x; $xx -lt ($x + $w); $xx++) {
            if ($xx -lt 0 -or $yy -lt 0 -or $xx -ge $grid.GetLength(0) -or $yy -ge $grid.GetLength(1)) {
                $errors.Add("OUT $tag at $xx,$yy")
                continue
            }
            if ($grid[$xx, $yy]) {
                $errors.Add("OVERLAP $tag at $xx,$yy")
            } else {
                $grid[$xx, $yy] = $true
            }
        }
    }
}

function CubeFaces([int]$u, [int]$v, [int]$w, [int]$h, [int]$d) {
    return @(
        @{ name = "top";    x = $u + $d;             y = $v;         w = $w; h = $d },
        @{ name = "bottom"; x = $u + $d + $w;        y = $v;         w = $w; h = $d },
        @{ name = "right";  x = $u;                  y = $v + $d;    w = $d; h = $h },
        @{ name = "front";  x = $u + $d;             y = $v + $d;    w = $w; h = $h },
        @{ name = "left";   x = $u + $d + $w;        y = $v + $d;    w = $d; h = $h },
        @{ name = "back";   x = $u + $d + $w + $d;   y = $v + $d;    w = $w; h = $h }
    )
}

$methodMatches = [regex]::Matches($java, 'private static LayerDefinition (\w+)\(MeshDefinition mesh, PartDefinition root\) \{(?<body>[\s\S]*?)\n    \}')
$allErrors = New-Object System.Collections.Generic.List[string]
$painted = 0

foreach ($m in $methodMatches) {
    $name = $m.Groups[1].Value
    if (-not $palettes.ContainsKey($name)) { continue }
    $body = $m.Groups["body"].Value
    $sizeMatch = [regex]::Match($body, 'LayerDefinition\.create\(mesh,\s*(\d+),\s*(\d+)\)')
    if (-not $sizeMatch.Success) {
        $allErrors.Add("$name missing texture size")
        continue
    }
    $tw = [int]$sizeMatch.Groups[1].Value
    $th = [int]$sizeMatch.Groups[2].Value
    $grid = New-Object 'bool[,]' $tw, $th

    $part = "body"
    $cubes = New-Object System.Collections.Generic.List[object]
    foreach ($line in $body.Split("`n")) {
        if ($line -match 'addOrReplaceChild\("([^"]+)"') {
            $part = $Matches[1]
        }
        $cubeMatches = [regex]::Matches($line, 'texOffs\(([-\d.]+)F?,\s*([-\d.]+)F?\)\.addBox\(([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?\)')
        foreach ($c in $cubeMatches) {
            $w = [int][math]::Round([double]$c.Groups[6].Value)
            $h = [int][math]::Round([double]$c.Groups[7].Value)
            $d = [int][math]::Round([double]$c.Groups[8].Value)
            if ($w -eq 0 -and $h -eq 0 -and $d -eq 0) { continue }
            $cubes.Add(@{
                part = $part
                u = [int][math]::Round([double]$c.Groups[1].Value)
                v = [int][math]::Round([double]$c.Groups[2].Value)
                w = $w; h = $h; d = $d
            })
        }
    }

    foreach ($cube in $cubes) {
        foreach ($face in (CubeFaces $cube.u $cube.v $cube.w $cube.h $cube.d)) {
            MarkOccupied $grid $face.x $face.y $face.w $face.h ("$name/$($cube.part)/$($face.name)") $allErrors
        }
    }

    $pal = $palettes[$name]
    $bodyC = ColorOf $pal.body
    $darkC = ColorOf $pal.dark
    $accentC = ColorOf $pal.accent
    $bellyC = ColorOf $pal.belly
    $eyeC = ColorOf $pal.eye
    $extraC = ColorOf $pal.extra
    $pupilC = [System.Drawing.Color]::FromArgb(255, 20, 16, 12)

    $bmp = New-Object System.Drawing.Bitmap $tw, $th
    for ($yy = 0; $yy -lt $th; $yy++) {
        for ($xx = 0; $xx -lt $tw; $xx++) {
            $bmp.SetPixel($xx, $yy, [System.Drawing.Color]::FromArgb(0, 0, 0, 0))
        }
    }

    $rng = New-Object System.Random ($name.GetHashCode())

    foreach ($cube in $cubes) {
        $base = $bodyC
        if ($cube.part -in @("extra_l", "extra_r", "tail")) { $base = $accentC }
        if ($cube.part -eq "head") { $base = Shade $bodyC 12 }
        if ($cube.part -like "limb*") { $base = Shade $bodyC -10 }
        if ($cube.part -in @("extra_a", "extra_b", "extra_c")) { $base = $extraC }
        if ($name -eq "vesp" -and $cube.part -eq "body") { $base = $bodyC }
        if ($name -eq "barkling" -and $cube.h -le 4 -and $cube.w -eq 1) { $base = $extraC }
        if ($name -eq "kamaitachi" -and $cube.d -eq 4 -and $cube.w -eq 1) { $base = $extraC }
        if ($name -eq "oni" -and $cube.part -eq "head" -and $cube.h -eq 5) { $base = $extraC }
        if ($name -eq "hydra" -and $cube.part -eq "head") { $base = $bodyC }
        if ($name -eq "caladrius") { $base = if ($cube.part -in @("extra_l","extra_r","tail")) { $accentC } else { $bodyC } }
        if ($name -eq "hippogriff" -and $cube.part -eq "head") { $base = $accentC }
        if ($name -eq "chamrosh" -and $cube.part -eq "head") { $base = $accentC }
        if ($name -eq "strix" -and $cube.part -eq "body" -and $cube.h -eq 1) { $base = $accentC }

        foreach ($face in (CubeFaces $cube.u $cube.v $cube.w $cube.h $cube.d)) {
            $color = switch ($face.name) {
                "top" { Shade $base 18 }
                "bottom" { Shade $darkC 8 }
                "front" { $base }
                "back" { Shade $base -16 }
                "left" { Shade $base -8 }
                "right" { Shade $base -6 }
                default { $base }
            }
            if ($cube.part -eq "body" -and $face.name -eq "bottom") { $color = $bellyC }
            FillRect $bmp $face.x $face.y $face.w $face.h $color

            if ($face.w -gt 0 -and $face.h -gt 0) {
                for ($i = 0; $i -lt ([Math]::Max(1, [int]($face.w * $face.h / 8))); $i++) {
                    $px = $face.x + $rng.Next($face.w)
                    $py = $face.y + $rng.Next($face.h)
                    if ($px -lt $tw -and $py -lt $th) {
                        $bmp.SetPixel($px, $py, (Shade $color ($(if ($rng.Next(2) -eq 0) { 14 } else { -14 }))))
                    }
                }
            }

            if ($cube.part -eq "head" -and $face.name -eq "front" -and $face.w -ge 4 -and $face.h -ge 3) {
                $ey = $face.y + [Math]::Max(1, [int]($face.h / 3))
                $ex1 = $face.x + [Math]::Max(1, [int]($face.w / 4) - 1)
                $ex2 = $face.x + $face.w - [Math]::Max(2, [int]($face.w / 4))
                $bmp.SetPixel($ex1, $ey, $eyeC)
                if ($ex1 + 1 -lt $face.x + $face.w) { $bmp.SetPixel($ex1 + 1, $ey, $eyeC) }
                $bmp.SetPixel($ex2, $ey, $eyeC)
                if ($ex2 - 1 -ge $face.x) { $bmp.SetPixel($ex2 - 1, $ey, $eyeC) }
                $bmp.SetPixel($ex1, $ey, $pupilC)
                $bmp.SetPixel($ex2, $ey, $pupilC)
            }

            if ($name -eq "vesp" -and $cube.part -eq "body") {
                for ($yy = $face.y; $yy -lt ($face.y + $face.h); $yy++) {
                    for ($xx = $face.x; $xx -lt ($face.x + $face.w); $xx++) {
                        if ((($xx + $yy) % 3) -eq 0 -and $xx -lt $tw -and $yy -lt $th) {
                            $bmp.SetPixel($xx, $yy, $darkC)
                        }
                    }
                }
            }

            if ($name -eq "raiju" -and $face.name -in @("front", "top", "left", "right") -and $face.w -ge 3) {
                $lx = $face.x + [int]($face.w / 2)
                for ($yy = $face.y; $yy -lt ($face.y + $face.h); $yy++) {
                    if ($lx -lt $tw -and $yy -lt $th) { $bmp.SetPixel($lx, $yy, $accentC) }
                }
            }

            if ($name -eq "strix" -and $cube.part -in @("extra_l", "extra_r", "tail") -and $face.name -eq "top") {
                $tipX = if ($cube.part -eq "extra_r") { $face.x } else { $face.x + $face.w - 2 }
                FillRect $bmp $tipX $face.y 2 $face.h $accentC
            }
        }
    }

    $tmp = Join-Path $env:TEMP ("the_summoner_" + $name + ".png")
    $bmp.Save($tmp, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Copy-Item -Force $tmp (Join-Path $outDir "$name.png")
    Remove-Item -Force $tmp
    $painted++
    Write-Host ("Painted {0} ({1}x{2}, {3} cubes)" -f $name, $tw, $th, $cubes.Count)
}

if ($allErrors.Count -gt 0) {
    Write-Host "UV problems:"
    $allErrors | Select-Object -Unique | ForEach-Object { Write-Host $_ }
    throw "UV validation failed with $($allErrors.Count) issues"
}

Write-Host "OK painted $painted textures"
