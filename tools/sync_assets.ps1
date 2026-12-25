# Sync generated shared assets into the Bedrock resource pack and Fabric mod resources.
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$tex = Join-Path $root "shared-assets\textures"
$snd = Join-Path $root "shared-assets\sounds"

$rpTex = Join-Path $root "bedrock\ChristmasPack_RP\textures"
$javaAssets = Join-Path $root "java-fabric\src\main\resources\assets\xmas"

$dirs = @(
    (Join-Path $rpTex "items"),
    (Join-Path $rpTex "blocks"),
    (Join-Path $rpTex "entity"),
    (Join-Path $javaAssets "textures\item"),
    (Join-Path $javaAssets "textures\block"),
    (Join-Path $javaAssets "textures\entity"),
    (Join-Path $javaAssets "textures\entity\equipment\humanoid"),
    (Join-Path $root "bedrock\ChristmasPack_BP"),
    (Join-Path $root "bedrock\ChristmasPack_RP")
)
foreach ($d in $dirs) { New-Item -ItemType Directory -Force -Path $d | Out-Null }

$copies = @(
    @("$tex\candy_blaster.png", "$rpTex\items\candy_blaster.png"),
    @("$tex\candy_blaster.png", "$javaAssets\textures\item\candy_blaster.png"),
    @("$tex\gift_block.png", "$rpTex\blocks\gift_block.png"),
    @("$tex\gift_block.png", "$javaAssets\textures\block\gift_block.png"),
    @("$tex\santa_jetpack.png", "$rpTex\items\santa_jetpack.png"),
    @("$tex\santa_jetpack.png", "$javaAssets\textures\item\santa_jetpack.png"),
    @("$tex\santa_jetpack_layer.png", "$rpTex\entity\santa_jetpack.png"),
    @("$tex\santa_jetpack_layer.png", "$javaAssets\textures\entity\equipment\humanoid\santa_jetpack.png"),
    @("$tex\sleigh_bell.png", "$rpTex\items\sleigh_bell.png"),
    @("$tex\sleigh_bell.png", "$javaAssets\textures\item\sleigh_bell.png"),
    @("$tex\flying_sleigh.png", "$rpTex\entity\flying_sleigh.png"),
    @("$tex\flying_sleigh.png", "$javaAssets\textures\entity\flying_sleigh.png"),
    @("$tex\pack_icon.png", "$root\bedrock\ChristmasPack_BP\pack_icon.png"),
    @("$tex\pack_icon.png", "$root\bedrock\ChristmasPack_RP\pack_icon.png"),
    @("$tex\pack_icon.png", "$javaAssets\icon.png")
)
foreach ($c in $copies) {
    Copy-Item $c[0] $c[1] -Force
    Write-Host "copied $($c[0] | Split-Path -Leaf) -> $($c[1] | Split-Path -Leaf)"
}

# Optional custom OGGs (only if gen_sounds.py had ffmpeg available)
$oggs = Get-ChildItem $snd -Filter *.ogg -ErrorAction SilentlyContinue
if ($oggs) {
    $rpSnd = Join-Path $root "bedrock\ChristmasPack_RP\sounds"
    $javaSnd = Join-Path $javaAssets "sounds"
    New-Item -ItemType Directory -Force -Path $rpSnd, $javaSnd | Out-Null
    foreach ($o in $oggs) {
        Copy-Item $o.FullName (Join-Path $rpSnd $o.Name) -Force
        Copy-Item $o.FullName (Join-Path $javaSnd $o.Name) -Force
        Write-Host "copied sound $($o.Name)"
    }
} else {
    Write-Host "no .ogg files in shared-assets\sounds -> vanilla sound references will be used"
}
Write-Host "asset sync done."
