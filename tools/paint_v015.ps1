$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$root = "C:\Users\eduar\IdeaProjects\The-Summoner-0.9\src\main\resources\assets\the_summoner"
$itemDir = Join-Path $root "textures\item"
$entityDir = Join-Path $root "textures\entity"
$equipDir = Join-Path $root "textures\entity\equipment"
$guiDir = Join-Path $root "textures\gui"
New-Item -ItemType Directory -Force -Path $itemDir, $entityDir, (Join-Path $equipDir "humanoid"), (Join-Path $equipDir "humanoid_leggings"), $guiDir | Out-Null

function C([string]$hex) { [System.Drawing.ColorTranslator]::FromHtml($hex) }
function A([int]$a, [int]$r, [int]$g, [int]$b) { [System.Drawing.Color]::FromArgb($a, $r, $g, $b) }

function SetP($bmp, [int]$x, [int]$y, $color) {
    if ($x -ge 0 -and $y -ge 0 -and $x -lt $bmp.Width -and $y -lt $bmp.Height) { $bmp.SetPixel($x, $y, $color) }
}

function Fill($bmp, [int]$x, [int]$y, [int]$w, [int]$h, $color) {
    for ($yy = $y; $yy -lt $y + $h; $yy++) {
        for ($xx = $x; $xx -lt $x + $w; $xx++) { SetP $bmp $xx $yy $color }
    }
}

function SavePng($bmp, [string]$path) {
    $dir = Split-Path $path
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

function DrawSprite($bmp, [string[]]$rows, $palette, [int]$ox, [int]$oy) {
    for ($y = 0; $y -lt $rows.Length; $y++) {
        $row = $rows[$y]
        for ($x = 0; $x -lt $row.Length; $x++) {
            $ch = [string]$row[$x]
            if ($ch -eq "." -or $ch -eq " ") { continue }
            if ($palette.ContainsKey($ch)) { SetP $bmp ($ox + $x) ($oy + $y) $palette[$ch] }
        }
    }
}

function ScrollBase {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    $paper = C "#E8D7A8"
    $edge = C "#C4A46A"
    $roll = C "#8B6914"
    $ink = C "#5C4030"
    Fill $bmp 0 0 16 16 (A 0 0 0 0)
    Fill $bmp 2 1 12 14 $paper
    Fill $bmp 2 1 12 1 $edge
    Fill $bmp 2 14 12 1 $edge
    Fill $bmp 1 2 1 12 $roll
    Fill $bmp 14 2 1 12 $roll
    SetP $bmp 1 1 $roll; SetP $bmp 14 1 $roll; SetP $bmp 1 14 $roll; SetP $bmp 14 14 $roll
    SetP $bmp 3 3 $ink; SetP $bmp 12 3 $ink
    return $bmp
}

$sprites = @{
    lesser_mite = @{
        pal = @{ B = (C "#7DD3FC"); D = (C "#0369A1"); E = (C "#F8FAFC"); A = (C "#BAE6FD") }
        rows = @(
            "................","................","......BBBB......",".....BABBAB.....",
            "....BBBEBEBB....","....BBBBBBBB....",".....B.BB.B.....","......B..B......",
            ".....A....A.....","................","................","................",
            "................","................","................","................"
        )
    }
    scarab_mite = @{
        pal = @{ B = (C "#166534"); D = (C "#052E16"); E = (C "#FACC15"); A = (C "#4ADE80") }
        rows = @(
            "................","................",".......AA.......","......BBBB......",
            ".....BDBBDB.....","....BBBEBEBB....","....BBBBBBBB....",".....BBBBBB.....",
            "....B.B..B.B....","...B..B..B..B...","................","................",
            "................","................","................","................"
        )
    }
    damsel = @{
        pal = @{ B = (C "#0F766E"); W = (C "#99F6E4"); E = (C "#FDE047"); A = (C "#134E4A") }
        rows = @(
            "................","..W..........W..",".WW..........WW.","..W...BBBB...W..",
            "...W.BEBBEB.W...","....WBBBBBBW....",".....B.BB.B.....","......B..B......",
            ".....A....A.....","................","................","................",
            "................","................","................","................"
        )
    }
    pyrausta = @{
        pal = @{ B = (C "#B45309"); W = (C "#F97316"); E = (C "#FEF08A"); A = (C "#7C2D12") }
        rows = @(
            "................","..W..........W..",".WWW...BB...WWW.","..WW.BBBBBB.WW..",
            "...W.BEBBEB.W...",".....BBBBBB.....","......BAAAB.....",".......B..B.....",
            "......A....A....","................","................","................",
            "................","................","................","................"
        )
    }
    will_o_the_wisp = @{
        pal = @{ B = (C "#38BDF8"); G = (C "#E0F2FE"); E = (C "#F8FAFC"); A = (C "#0369A1") }
        rows = @(
            "................",".......GG.......","......GBBG......",".....GBBBBG.....",
            ".....BBEEBB.....",".....GBBBBG.....","......GBBG......",".......GG.......",
            "......A..A......","................","................","................",
            "................","................","................","................"
        )
    }
    lavellan = @{
        pal = @{ B = (C "#78716C"); D = (C "#44403C"); E = (C "#F43F5E"); A = (C "#A8A29E") }
        rows = @(
            "................","................",".....DD..DD.....","....DBBBBBBD....",
            "....BBEBBEBB....","....BBBBBBBB....",".....BBBBBB.....","......B..B......",
            ".....A....A.....","................","................","................",
            "................","................","................","................"
        )
    }
    jackalope = @{
        pal = @{ B = (C "#D6D3D1"); H = (C "#A8A29E"); E = (C "#1C1917"); A = (C "#78716C") }
        rows = @(
            "................","....H......H....","....HH....HH....",".....HBBBBH.....",
            ".....BEBBEB.....",".....BBBBBB.....","......BBBB......",".....B....B.....",
            "....A......A....","................","................","................",
            "................","................","................","................"
        )
    }
    kappa = @{
        pal = @{ B = (C "#3F6212"); S = (C "#A3E635"); E = (C "#FEF08A"); A = (C "#1A2E05") }
        rows = @(
            "................","......SSSS......",".....SBBBBS.....",".....BEBBEB.....",
            ".....BBBBBB.....","......BBBB......",".....BBBBBB.....","....BB.BB.BB....",
            "....B..BB..B....",".......B..B.....","......A....A....","................",
            "................","................","................","................"
        )
    }
    baku = @{
        pal = @{ B = (C "#57534E"); T = (C "#A8A29E"); E = (C "#FDE68A"); A = (C "#292524") }
        rows = @(
            "................","................",".....BBBBBB.....","....BBEBBEBB....",
            "....BBBBBBBB....","...TTBBBBBB.....","..T..BBBBBB.....",".....BB..BB.....",
            "....A......A....","................","................","................",
            "................","................","................","................"
        )
    }
    coatl = @{
        pal = @{ B = (C "#15803D"); F = (C "#FACC15"); E = (C "#FEF08A"); A = (C "#14532D") }
        rows = @(
            "................","......FFFF......",".....FBBBBF.....",".....BEBBEB.....",
            "......BBBB......",".....BBBBBB.....","....BB....BB....","...BB......BB...",
            "..BB........B...","................","................","................",
            "................","................","................","................"
        )
    }
    enfield = @{
        pal = @{ B = (C "#B45309"); W = (C "#FDE68A"); E = (C "#1C1917"); A = (C "#7C2D12") }
        rows = @(
            "................","..W..........W..",".WW...BBBB...W..","..W..BEBBEB..W..",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    canid = @{
        pal = @{ B = (C "#57534E"); D = (C "#292524"); E = (C "#F97316"); A = (C "#A8A29E") }
        rows = @(
            "................",".....D....D.....","....DBBBBBBD....","....BBEBBEBB....",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    vulpid = @{
        pal = @{ B = (C "#C2410C"); T = (C "#FDBA74"); E = (C "#1C1917"); A = (C "#7C2D12") }
        rows = @(
            "................",".....B....B.....","....BBBBBBBB....","....BBEBBEBB....",
            ".....BBTTBB.....","....BBBBBBBBT...",".....B.BB.BT....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    salamander = @{
        pal = @{ B = (C "#DC2626"); F = (C "#F97316"); E = (C "#FEF08A"); A = (C "#7F1D1D") }
        rows = @(
            "................","......FFFF......",".....FBBBBF.....",".....BEBBEB.....",
            "....BBBBBBBB....",".....BBBBBB.....","....BB.BB.BB....","...A........A...",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    golem = @{
        pal = @{ B = (C "#78716C"); D = (C "#44403C"); E = (C "#FDE68A"); A = (C "#292524") }
        rows = @(
            "................",".....BBBBBB.....","....BBEBBEBB....","....BBBBBBBB....",
            "...BBBBBBBBBB...","...BB.BBBB.BB...","...BB.BBBB.BB...","......B..B......",
            ".....D....D.....","................","................","................",
            "................","................","................","................"
        )
    }
    gorgon = @{
        pal = @{ B = (C "#365314"); S = (C "#A3E635"); E = (C "#F43F5E"); A = (C "#1A2E05") }
        rows = @(
            "................","....S.SSSS.S....","...SSBBBBBSS....","....BBEBBEBB....",
            ".....BBBBBB.....","......BBBB......",".....BBBBBB.....","....BB.BB.BB....",
            ".......B..B.....","................","................","................",
            "................","................","................","................"
        )
    }
    gryphon = @{
        pal = @{ B = (C "#B45309"); W = (C "#FDE68A"); E = (C "#1C1917"); A = (C "#78350F") }
        rows = @(
            "................","..WW........WW..",".WWW..BBBB..WWW.","..W..BEBBEB..W..",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    wyvern = @{
        pal = @{ B = (C "#3F6212"); W = (C "#A3E635"); E = (C "#FACC15"); A = (C "#1A2E05") }
        rows = @(
            "................","..W..........W..",".WWW...BB...WWW.","..WW.BBBBBB.WW..",
            "...W.BEBBEB.W...",".....BBBBBB.....","......BB.BB.....",".......B..B.....",
            "......A....A....","................","................","................",
            "................","................","................","................"
        )
    }
    phoenix = @{
        pal = @{ B = (C "#EA580C"); F = (C "#FDE047"); E = (C "#FEF3C7"); A = (C "#9A3412") }
        rows = @(
            "................","......FFFF......","..F..FBBBBF..F..",".FF.FBEBBEBF.FF.",
            "..F..BBBBBB..F..",".....BBBBBB.....","......B..B......",".....F....F.....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    barkling = @{
        pal = @{ B = (C "#6B4F2A"); L = (C "#C4B59A"); E = (C "#F8E7A0"); A = (C "#3F2A14") }
        rows = @(
            "................","......LLLL......",".....LBBBBBL....",".....BEBBEBB....",
            "....LBBBBBBBL...",".....BBBBBB.....","....BB.BB.BB....","...L........L...",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    arach = @{
        pal = @{ B = (C "#1F1630"); P = (C "#6D28D9"); E = (C "#F43F5E"); A = (C "#0F0A18") }
        rows = @(
            "................","..P..........P..",".P.P..BBBB..P.P.","P...PBEBBEBP...P",
            ".....BBBBBB.....","....BBBBBBBB....","...P..B..B..P...","..P..........P..",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    kamaitachi = @{
        pal = @{ B = (C "#A16207"); S = (C "#FDE68A"); E = (C "#111827"); A = (C "#713F12") }
        rows = @(
            "................",".....B....B.....","....BBBBBBBB....","....BBEBBEBB....",
            ".....BBBBBB.....","..S.BBBBBBBB.S..",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    raiju = @{
        pal = @{ B = (C "#1D4ED8"); L = (C "#67E8F9"); E = (C "#F8FAFC"); A = (C "#1E3A8A") }
        rows = @(
            "................",".....L....L.....","....LBBBBBBL....","....BBEBBEBB....",
            ".....BBBBBB.....","....BBBBBBBB....","...L.B.BB.B.L...","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    felid = @{
        pal = @{ B = (C "#1C1917"); S = (C "#A8A29E"); E = (C "#FACC15"); A = (C "#0C0A09") }
        rows = @(
            "................",".....B....B.....","....BBBBBBBB....","....BBEBBEBB....",
            ".....BBSSBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    anubid = @{
        pal = @{ B = (C "#292524"); G = (C "#D6D3D1"); E = (C "#F59E0B"); A = (C "#1C1917") }
        rows = @(
            "................",".....G....G.....","....GBBBBBBG....","....BBEBBEBB....",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    lycan = @{
        pal = @{ B = (C "#57534E"); S = (C "#E7E5E4"); E = (C "#F97316"); A = (C "#292524") }
        rows = @(
            "................",".....B....B.....","....BBBBBBBB....","....BBEBBEBB....",
            ".....BBSSBB.....","....BBBBBBBB....","....BB.BB.BB....","...A........A...",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    caladrius = @{
        pal = @{ B = (C "#F8FAFC"); W = (C "#E2E8F0"); E = (C "#38BDF8"); A = (C "#94A3B8") }
        rows = @(
            "................","..W..........W..",".WWW..BBBB..WWW.","..W..BEBBEB..W..",
            ".....BBBBBB.....","......BBBB......",".......BB.......","......A..A......",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    gryphowl = @{
        pal = @{ B = (C "#7C5A3A"); F = (C "#F5E6C8"); E = (C "#FDE047"); A = (C "#3F2A14") }
        rows = @(
            "................",".....F....F.....","....FBBBBBBF....","....BBEBBEBB....",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    chamrosh = @{
        pal = @{ B = (C "#B45309"); F = (C "#FDE68A"); E = (C "#FEF3C7"); A = (C "#78350F") }
        rows = @(
            "................","..F..........F..",".FF...BBBB...FF.","..F..BEBBEB..F..",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    shrike = @{
        pal = @{ B = (C "#111827"); S = (C "#6B7280"); E = (C "#F87171"); A = (C "#030712") }
        rows = @(
            "................","..S..........S..",".SS...BBBB...SS.","..S..BEBBEB..S..",
            ".....BBBBBB.....","......BBBB......",".......BB.......","......A..A......",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    vesp = @{
        pal = @{ B = (C "#CA8A04"); S = (C "#1C1917"); E = (C "#FEF08A"); W = (C "#FDE68A") }
        rows = @(
            "................","..W..........W..",".WW...BSSB...WW.","..W..BEBBEB..W..",
            ".....BSSSSB.....","......BSSB......",".......BB.......","......A..A......",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    strix = @{
        pal = @{ B = (C "#44403C"); R = (C "#DC2626"); E = (C "#FDBA74"); A = (C "#1C1917") }
        rows = @(
            "................","..R..........R..",".RR...BBBB...RR.","..R..BEBBEB..R..",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    hydra = @{
        pal = @{ B = (C "#14532D"); H = (C "#86EFAC"); E = (C "#FACC15"); A = (C "#052E16") }
        rows = @(
            "................","...H...HH...H...","..HBH.HBBH.HBH..","..BEB.BEEB.BEB..",
            "...B...BB...B...","....BBBBBBBB....",".....BBBBBB.....","......B..B......",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    sobek = @{
        pal = @{ B = (C "#3F6212"); S = (C "#A3E635"); E = (C "#FEF08A"); A = (C "#1A2E05") }
        rows = @(
            "................","......SSSS......",".....SBBBBS.....",".....BEBBEB.....",
            "....BBBBBBBB....",".....BBBBBB.....","....BB.BB.BB....","...A........A...",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    nanaue = @{
        pal = @{ B = (C "#1E3A5F"); S = (C "#93C5FD"); E = (C "#F8FAFC"); A = (C "#0F172A") }
        rows = @(
            "................","......SSSS......",".....SBBBBS.....",".....BEBBEB.....",
            "....BBBBBBBB....","...S.BBBBBB.S...",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    oni = @{
        pal = @{ B = (C "#B91C1C"); H = (C "#FECACA"); E = (C "#FEF08A"); A = (C "#7F1D1D") }
        rows = @(
            "................","....H......H....",".....BBBBBB.....","....BBEBBEBB....",
            ".....BBBBBB.....","....BBBBBBBB....","....BB.BB.BB....","...A........A...",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    hippogriff = @{
        pal = @{ B = (C "#92400E"); W = (C "#FDE68A"); E = (C "#FEF3C7"); A = (C "#451A03") }
        rows = @(
            "................","..W..........W..",".WWW..BBBB..WWW.","..W..BEBBEB..W..",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    sleipnir = @{
        pal = @{ B = (C "#44403C"); S = (C "#D6D3D1"); E = (C "#F8FAFC"); A = (C "#1C1917") }
        rows = @(
            "................",".....S....S.....","....SBBBBBBS....","....BBEBBEBB....",
            ".....BBBBBB.....","...BBBBBBBBBB...","...B.B.BB.B.B...","..A..........A..",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    ahool = @{
        pal = @{ B = (C "#3F3F46"); W = (C "#A1A1AA"); E = (C "#F43F5E"); A = (C "#18181B") }
        rows = @(
            "................","..W..........W..",".WWW..BBBB..WWW.","WWWW.BEBBEB.WWWW",
            ".WW..BBBBBB..WW.",".....BBBBBB.....","......B..B......",".....A....A.....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    wraith = @{
        pal = @{ B = (C "#4C1D95"); S = (C "#C4B5FD"); E = (C "#E0E7FF"); A = (C "#2E1065") }
        rows = @(
            "................","......SSSS......",".....SBBBBS.....",".....BEBBEB.....",
            "....BBBBBBBB....","...BB.BBBB.BB...","...B..BBBB..B...","......B..B......",
            ".....S....S.....","................","................","................",
            "................","................","................","................"
        )
    }
    gremlin = @{
        pal = @{ B = (C "#3F6212"); E = (C "#FACC15"); A = (C "#1A2E05"); S = (C "#A3E635") }
        rows = @(
            "................",".....B....B.....","....BBBBBBBB....","....BBEBBEBB....",
            ".....BBSSBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    manticore = @{
        pal = @{ B = (C "#B45309"); W = (C "#FDE68A"); E = (C "#FEF08A"); T = (C "#7F1D1D") }
        rows = @(
            "................","..W..........W..",".WW...BBBB...WW.","..W..BEBBEB..W..",
            ".....BBBBBB.....","....BBBBBBBBT...",".....B.BB.BT....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
    barghest = @{
        pal = @{ B = (C "#1C1917"); H = (C "#44403C"); E = (C "#F97316"); A = (C "#0C0A09") }
        rows = @(
            "................","....H......H....","...HBBBBBBBBH...","....BBEBBEBB....",
            ".....BBBBBB.....","....BBBBBBBB....",".....B.BB.B.....","....A......A....",
            "................","................","................","................",
            "................","................","................","................"
        )
    }
}

foreach ($name in $sprites.Keys) {
    $bmp = ScrollBase
    $spec = $sprites[$name]
    DrawSprite $bmp $spec.rows $spec.pal 0 1
    SavePng $bmp (Join-Path $itemDir ("scroll_" + $name + ".png"))
}

# --- Hominum guard 64x64 soldier ---
$guard = New-Object System.Drawing.Bitmap 64, 64
Fill $guard 0 0 64 64 (A 0 0 0 0)
$skin = C "#C4A484"; $skinD = C "#8D6B4F"; $hair = C "#3F2A1D"
$steel = C "#9CA3AF"; $steelD = C "#4B5563"; $steelL = C "#E5E7EB"
$navy = C "#1E3A5F"; $navyD = C "#0F2744"; $gold = C "#D4A017"
$mail = C "#6B7280"; $boot = C "#3F2A1D"; $bootL = C "#6B4F2A"
$eye = C "#1F2937"; $white = C "#F8FAFC"

# head
Fill $guard 8 0 8 8 $hair
Fill $guard 16 0 8 8 $skinD
Fill $guard 0 8 8 8 $skin
Fill $guard 8 8 8 8 $skin
Fill $guard 16 8 8 8 $skin
Fill $guard 24 8 8 8 $hair
Fill $guard 8 8 8 3 $hair
SetP $guard 10 11 $white; SetP $guard 11 11 $eye
SetP $guard 13 11 $white; SetP $guard 14 11 $eye
SetP $guard 12 13 $skinD
# helmet overlay
Fill $guard 40 0 8 8 $steelD
Fill $guard 32 8 8 8 $steel
Fill $guard 40 8 8 8 $steel
Fill $guard 48 8 8 8 $steel
Fill $guard 56 8 8 8 $steelD
Fill $guard 40 8 8 2 $steelL
Fill $guard 40 12 8 1 $gold
SetP $guard 42 10 $steelD; SetP $guard 45 10 $steelD

# body tabard
Fill $guard 20 16 8 4 $navy
Fill $guard 28 16 8 4 $navyD
Fill $guard 16 20 4 12 $mail
Fill $guard 20 20 8 12 $navy
Fill $guard 28 20 4 12 $mail
Fill $guard 32 20 8 12 $navyD
Fill $guard 20 20 8 2 $gold
Fill $guard 23 23 2 6 $gold
Fill $guard 22 24 4 1 $gold

# arms
Fill $guard 44 16 4 4 $mail
Fill $guard 40 20 4 12 $mail
Fill $guard 44 20 4 12 $mail
Fill $guard 48 20 4 12 $steelD
Fill $guard 40 28 4 4 $skin
Fill $guard 36 48 4 4 $mail
Fill $guard 32 52 4 12 $mail
Fill $guard 36 52 4 12 $mail
Fill $guard 40 52 4 12 $steelD
Fill $guard 32 60 4 4 $skin

# legs
Fill $guard 4 16 4 4 $navyD
Fill $guard 8 16 4 4 $navy
Fill $guard 0 20 4 12 $navyD
Fill $guard 4 20 4 12 $navy
Fill $guard 8 20 4 12 $navy
Fill $guard 12 20 4 12 $navyD
Fill $guard 4 28 4 4 $boot
Fill $guard 20 48 4 4 $navy
Fill $guard 24 48 4 4 $navyD
Fill $guard 16 52 4 12 $navy
Fill $guard 20 52 4 12 $navy
Fill $guard 24 52 4 12 $navyD
Fill $guard 28 52 4 12 $navyD
Fill $guard 20 60 4 4 $boot
Fill $guard 4 30 4 2 $bootL
Fill $guard 20 62 4 2 $bootL

# pauldrons / cape extras
Fill $guard 40 32 8 8 $steel
Fill $guard 48 32 8 8 $steelD
Fill $guard 40 33 8 1 $steelL
Fill $guard 0 32 8 16 $navy
Fill $guard 8 32 8 16 $navyD
Fill $guard 0 32 8 1 $gold
SavePng $guard (Join-Path $entityDir "hominum_guard.png")

function PaintArmorLayer([string]$path, $base, $dark, $light, $trim, $accent, [bool]$leggings) {
    $bmp = New-Object System.Drawing.Bitmap 64, 32
    Fill $bmp 0 0 64 32 (A 0 0 0 0)
    if (-not $leggings) {
        # helmet
        Fill $bmp 8 0 8 8 $dark
        Fill $bmp 16 0 8 8 $base
        Fill $bmp 0 8 8 8 $base
        Fill $bmp 8 8 8 8 $base
        Fill $bmp 16 8 8 8 $base
        Fill $bmp 24 8 8 8 $dark
        Fill $bmp 8 8 8 2 $light
        Fill $bmp 8 13 8 1 $trim
        Fill $bmp 10 10 4 2 $accent
        # body
        Fill $bmp 20 16 8 4 $base
        Fill $bmp 28 16 8 4 $dark
        Fill $bmp 16 20 4 12 $dark
        Fill $bmp 20 20 8 12 $base
        Fill $bmp 28 20 4 12 $dark
        Fill $bmp 32 20 8 12 $dark
        Fill $bmp 20 20 8 1 $trim
        Fill $bmp 20 26 8 1 $trim
        Fill $bmp 23 22 2 4 $accent
        # right arm
        Fill $bmp 44 16 4 4 $base
        Fill $bmp 40 20 4 12 $dark
        Fill $bmp 44 20 4 12 $base
        Fill $bmp 48 20 4 12 $dark
        Fill $bmp 52 20 4 12 $base
        Fill $bmp 44 20 4 1 $trim
        # boots sit on humanoid layer too
        Fill $bmp 4 16 4 4 $dark
        Fill $bmp 0 20 4 12 $dark
        Fill $bmp 4 20 4 12 $base
        Fill $bmp 8 20 4 12 $dark
        Fill $bmp 12 20 4 12 $base
        Fill $bmp 4 28 4 4 $trim
    } else {
        Fill $bmp 20 16 8 4 $base
        Fill $bmp 16 20 4 12 $dark
        Fill $bmp 20 20 8 12 $base
        Fill $bmp 28 20 4 12 $dark
        Fill $bmp 32 20 8 12 $dark
        Fill $bmp 20 20 8 1 $trim
        Fill $bmp 4 16 4 4 $base
        Fill $bmp 0 20 4 12 $dark
        Fill $bmp 4 20 4 12 $base
        Fill $bmp 8 20 4 12 $dark
        Fill $bmp 12 20 4 12 $base
        Fill $bmp 4 22 4 1 $trim
    }
    SavePng $bmp $path
}

PaintArmorLayer (Join-Path $equipDir "humanoid\battlemage.png") (C "#1E3A5F") (C "#0F2744") (C "#93C5FD") (C "#D4A017") (C "#7C3AED") $false
PaintArmorLayer (Join-Path $equipDir "humanoid_leggings\battlemage.png") (C "#1E3A5F") (C "#0F2744") (C "#93C5FD") (C "#D4A017") (C "#7C3AED") $true
PaintArmorLayer (Join-Path $equipDir "humanoid\ether_suit.png") (C "#0F766E") (C "#134E4A") (C "#99F6E4") (C "#D4A017") (C "#67E8F9") $false
PaintArmorLayer (Join-Path $equipDir "humanoid_leggings\ether_suit.png") (C "#0F766E") (C "#134E4A") (C "#99F6E4") (C "#D4A017") (C "#67E8F9") $true

function IconArmor([string]$name, $base, $dark, $trim, [string]$kind) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    Fill $bmp 0 0 16 16 (A 0 0 0 0)
    switch ($kind) {
        "helmet" {
            Fill $bmp 4 3 8 7 $base
            Fill $bmp 3 5 10 5 $base
            Fill $bmp 4 3 8 1 $trim
            Fill $bmp 5 7 6 2 $dark
            Fill $bmp 4 10 8 2 $dark
        }
        "chest" {
            Fill $bmp 3 3 10 10 $base
            Fill $bmp 2 4 2 6 $dark
            Fill $bmp 12 4 2 6 $dark
            Fill $bmp 3 3 10 1 $trim
            Fill $bmp 7 6 2 4 $trim
        }
        "legs" {
            Fill $bmp 4 2 8 4 $base
            Fill $bmp 4 6 3 8 $base
            Fill $bmp 9 6 3 8 $base
            Fill $bmp 4 2 8 1 $trim
        }
        "boots" {
            Fill $bmp 3 6 4 7 $base
            Fill $bmp 9 6 4 7 $base
            Fill $bmp 3 11 5 2 $dark
            Fill $bmp 9 11 5 2 $dark
            Fill $bmp 3 6 4 1 $trim
            Fill $bmp 9 6 4 1 $trim
        }
    }
    SavePng $bmp (Join-Path $itemDir ($name + ".png"))
}

IconArmor "battlemage_helmet" (C "#1E3A5F") (C "#0F2744") (C "#D4A017") "helmet"
IconArmor "battlemage_chestplate" (C "#1E3A5F") (C "#0F2744") (C "#D4A017") "chest"
IconArmor "battlemage_leggings" (C "#1E3A5F") (C "#0F2744") (C "#D4A017") "legs"
IconArmor "battlemage_boots" (C "#1E3A5F") (C "#0F2744") (C "#D4A017") "boots"
IconArmor "ether_helmet" (C "#0F766E") (C "#134E4A") (C "#67E8F9") "helmet"
IconArmor "ether_chestplate" (C "#0F766E") (C "#134E4A") (C "#67E8F9") "chest"
IconArmor "ether_leggings" (C "#0F766E") (C "#134E4A") (C "#67E8F9") "legs"
IconArmor "ether_boots" (C "#0F766E") (C "#134E4A") (C "#67E8F9") "boots"

function PageIcon([string]$name, $rune) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    Fill $bmp 0 0 16 16 (A 0 0 0 0)
    Fill $bmp 3 1 10 14 (C "#E8D7A8")
    Fill $bmp 3 1 10 1 (C "#C4A46A")
    Fill $bmp 3 14 10 1 (C "#C4A46A")
    Fill $bmp 4 3 8 1 (C "#8B6914")
    Fill $bmp 4 5 6 1 (C "#A16207")
    Fill $bmp 6 7 4 4 $rune
    SetP $bmp 7 8 (C "#FEF3C7")
    SavePng $bmp (Join-Path $itemDir ($name + ".png"))
}
PageIcon "bakers_page_furnace" (C "#DC2626")
PageIcon "bakers_page_haste" (C "#38BDF8")
PageIcon "bakers_page_mend" (C "#22C55E")
PageIcon "bakers_page_leap" (C "#A855F7")
PageIcon "bakers_page_ward" (C "#D4A017")

# parchment GUI
$gui = New-Object System.Drawing.Bitmap 256, 256
Fill $gui 0 0 256 256 (C "#3F2A14")
Fill $gui 8 8 240 240 (C "#E6D3A3")
for ($y = 10; $y -lt 246; $y += 3) {
    for ($x = 10; $x -lt 246; $x += 5) {
        if ((($x * 13 + $y * 7) % 11) -eq 0) { SetP $gui $x $y (C "#D6C08A") }
    }
}
Fill $gui 8 8 240 4 (C "#5C3B1E")
Fill $gui 8 244 240 4 (C "#5C3B1E")
Fill $gui 8 8 4 240 (C "#5C3B1E")
Fill $gui 244 8 4 240 (C "#5C3B1E")
# gold corners
foreach ($c in @(@(8,8), @(236,8), @(8,236), @(236,236))) {
    Fill $gui $c[0] $c[1] 12 3 (C "#D4A017")
    Fill $gui $c[0] $c[1] 3 12 (C "#D4A017")
}
SavePng $gui (Join-Path $guiDir "grimoire.png")

Write-Output "v0.15 textures painted."
