$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$root = "C:\Users\eduar\IdeaProjects\The-Summoner-0.9\src\main\resources\assets\the_summoner"
$scrollTemplate = Join-Path $root "textures\item\scroll_canid.png"
$utf8 = New-Object System.Text.UTF8Encoding $false

$species = @{
    barkling   = @{ body = "#6B4F2A"; accent = "#C4B59A"; eye = "#F8E7A0" }
    arach      = @{ body = "#1F1630"; accent = "#6D28D9"; eye = "#F43F5E" }
    kamaitachi = @{ body = "#A16207"; accent = "#FDE68A"; eye = "#111827" }
    raiju      = @{ body = "#1D4ED8"; accent = "#67E8F9"; eye = "#F8FAFC" }
    felid      = @{ body = "#1C1917"; accent = "#A8A29E"; eye = "#FACC15" }
    anubid     = @{ body = "#292524"; accent = "#D6D3D1"; eye = "#F59E0B" }
    lycan      = @{ body = "#57534E"; accent = "#E7E5E4"; eye = "#F97316" }
    caladrius  = @{ body = "#F8FAFC"; accent = "#E2E8F0"; eye = "#38BDF8" }
    gryphowl   = @{ body = "#7C5A3A"; accent = "#F5E6C8"; eye = "#FDE047" }
    chamrosh   = @{ body = "#B45309"; accent = "#FDE68A"; eye = "#FEF3C7" }
    shrike     = @{ body = "#111827"; accent = "#6B7280"; eye = "#F87171" }
    vesp       = @{ body = "#CA8A04"; accent = "#1C1917"; eye = "#FEF08A" }
    strix      = @{ body = "#44403C"; accent = "#DC2626"; eye = "#FDBA74" }
    hydra      = @{ body = "#14532D"; accent = "#86EFAC"; eye = "#FACC15" }
    sobek      = @{ body = "#3F6212"; accent = "#A3E635"; eye = "#FEF08A" }
    nanaue     = @{ body = "#1E3A5F"; accent = "#93C5FD"; eye = "#F8FAFC" }
    oni        = @{ body = "#B91C1C"; accent = "#FECACA"; eye = "#FEF08A" }
    hippogriff = @{ body = "#92400E"; accent = "#FDE68A"; eye = "#FEF3C7" }
    sleipnir   = @{ body = "#44403C"; accent = "#D6D3D1"; eye = "#F8FAFC" }
    ahool      = @{ body = "#3F3F46"; accent = "#A1A1AA"; eye = "#F43F5E" }
}

function ColorOf([string]$hex) {
    return [System.Drawing.ColorTranslator]::FromHtml($hex)
}

function FillRect($bmp, [int]$x, [int]$y, [int]$w, [int]$h, $color) {
    for ($yy = $y; $yy -lt ($y + $h); $yy++) {
        for ($xx = $x; $xx -lt ($x + $w); $xx++) {
            if ($xx -ge 0 -and $yy -ge 0 -and $xx -lt $bmp.Width -and $yy -lt $bmp.Height) {
                $bmp.SetPixel($xx, $yy, $color)
            }
        }
    }
}

foreach ($name in $species.Keys) {
    $palette = $species[$name]
    $body = ColorOf $palette.body
    $accent = ColorOf $palette.accent
    $eye = ColorOf $palette.eye
    $dark = [System.Drawing.Color]::FromArgb(255, [Math]::Max(0, $body.R - 40), [Math]::Max(0, $body.G - 40), [Math]::Max(0, $body.B - 40))

    $bmp = New-Object System.Drawing.Bitmap 128, 64
    FillRect $bmp 0 0 128 64 $body
    FillRect $bmp 0 0 48 24 $dark
    FillRect $bmp 40 16 32 16 $accent
    FillRect $bmp 48 18 3 3 $eye
    FillRect $bmp 56 18 3 3 $eye
    FillRect $bmp 0 20 64 20 $body
    FillRect $bmp 0 40 80 16 $accent
    FillRect $bmp 80 0 48 32 $dark
    $bmp.Save((Join-Path $root "textures\entity\$name.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()

    $src = [System.Drawing.Bitmap]::FromFile($scrollTemplate)
    $scroll = New-Object System.Drawing.Bitmap $src
    $src.Dispose()
    FillRect $scroll 6 6 4 4 $accent
    $scroll.Save((Join-Path $root "textures\item\scroll_$name.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $scroll.Dispose()

    $model = "{`n  `"parent`": `"minecraft:item/generated`",`n  `"textures`": {`n    `"layer0`": `"the_summoner:item/scroll_$name`"`n  }`n}`n"
    [System.IO.File]::WriteAllText((Join-Path $root "models\item\scroll_$name.json"), $model, $utf8)

    $item = "{`n  `"model`": {`n    `"type`": `"minecraft:model`",`n    `"model`": `"the_summoner:item/scroll_$name`"`n  }`n}`n"
    [System.IO.File]::WriteAllText((Join-Path $root "items\scroll_$name.json"), $item, $utf8)
}

Write-Host "Generated assets for $($species.Count) demons"
