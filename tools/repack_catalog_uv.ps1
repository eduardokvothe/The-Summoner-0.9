$ErrorActionPreference = "Stop"

$root = Split-Path $PSScriptRoot -Parent
$javaPath = Join-Path $root "src\client\java\com\thesummoner\client\model\CatalogDemonModel.java"
$java = Get-Content -Raw -Path $javaPath

function UvSize([int]$w, [int]$h, [int]$d) {
    return @{ w = 2 * ($w + $d); h = ($h + $d) }
}

function CanPlace($grid, [int]$tw, [int]$th, [int]$u, [int]$v, [int]$uw, [int]$uh) {
    if ($u + $uw -gt $tw -or $v + $uh -gt $th) { return $false }
    for ($y = $v; $y -lt ($v + $uh); $y++) {
        for ($x = $u; $x -lt ($u + $uw); $x++) {
            if ($grid[$x, $y]) { return $false }
        }
    }
    return $true
}

function Mark($grid, [int]$u, [int]$v, [int]$uw, [int]$uh) {
    for ($y = $v; $y -lt ($v + $uh); $y++) {
        for ($x = $u; $x -lt ($u + $uw); $x++) {
            $grid[$x, $y] = $true
        }
    }
}

function NextPow([int]$n) {
    foreach ($p in 32, 64, 128, 256, 512) {
        if ($p -ge $n) { return $p }
    }
    return 512
}

$methodRegex = [regex]'private static LayerDefinition (\w+)\(MeshDefinition mesh, PartDefinition root\) \{[\s\S]*?return LayerDefinition\.create\(mesh, (\d+), (\d+)\);'
$cubeRegex = [regex]'texOffs\(([-\d.]+)F?,\s*([-\d.]+)F?\)\.addBox\(([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?,\s*([-\d.]+)F?\)'

$out = $java
$matches = $methodRegex.Matches($java)
# Replace from the end so indices stay valid
for ($i = $matches.Count - 1; $i -ge 0; $i--) {
    $m = $matches[$i]
    $name = $m.Groups[1].Value
    $block = $m.Value
    $tw = [int]$m.Groups[2].Value
    $th = [int]$m.Groups[3].Value
    $origTh = $th

    $cubes = @()
    foreach ($c in $cubeRegex.Matches($block)) {
        $w = [int][math]::Round([double]$c.Groups[6].Value)
        $h = [int][math]::Round([double]$c.Groups[7].Value)
        $d = [int][math]::Round([double]$c.Groups[8].Value)
        $cubes += @{ index = $c.Index; length = $c.Length; w = $w; h = $h; d = $d; dummy = ($w -eq 0 -and $h -eq 0 -and $d -eq 0) }
    }

    $placed = $false
    while (-not $placed) {
        $grid = New-Object 'bool[,]' $tw, $th
        $ok = $true
        $assignments = @()
        foreach ($cube in $cubes) {
            if ($cube.dummy) {
                $assignments += @{ u = 0; v = 0 }
                continue
            }
            $size = UvSize $cube.w $cube.h $cube.d
            $found = $false
            for ($v = 0; $v -le ($th - $size.h) -and -not $found; $v++) {
                for ($u = 0; $u -le ($tw - $size.w); $u++) {
                    if (CanPlace $grid $tw $th $u $v $size.w $size.h) {
                        Mark $grid $u $v $size.w $size.h
                        $assignments += @{ u = $u; v = $v }
                        $found = $true
                        break
                    }
                }
            }
            if (-not $found) { $ok = $false; break }
        }
        if ($ok) {
            $placed = $true
            $newBlock = $block
            for ($k = $cubes.Count - 1; $k -ge 0; $k--) {
                $cube = $cubes[$k]
                $asg = $assignments[$k]
                $old = $newBlock.Substring($cube.index, $cube.length)
                $rest = $old.Substring($old.IndexOf(".addBox"))
                $neu = "texOffs($($asg.u).0F, $($asg.v).0F)$rest"
                $newBlock = $newBlock.Remove($cube.index, $cube.length).Insert($cube.index, $neu)
            }
            $newBlock = [regex]::Replace($newBlock, 'LayerDefinition\.create\(mesh, \d+, \d+\)', "LayerDefinition.create(mesh, $tw, $th)")
            $out = $out.Remove($m.Index, $m.Length).Insert($m.Index, $newBlock)
            Write-Host ("{0}: {1} cubes on {2}x{3}" -f $name, $cubes.Count, $tw, $th)
        } else {
            $th = NextPow ($th + 1)
            if ($th -gt 512) { throw "Could not pack $name" }
        }
    }
}

$utf8 = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllText($javaPath, $out, $utf8)
Write-Host "Repacked UVs in CatalogDemonModel.java"
