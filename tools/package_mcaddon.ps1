# Package bedrock/ChristmasPack_BP + ChristmasPack_RP into bedrock/ChristmasPack.mcaddon
# NOTE: Windows PowerShell 5.1 zip APIs (Compress-Archive / ZipFile.CreateFromDirectory)
# write backslash entry separators, which Bedrock import handles poorly. This script
# writes entry names manually with forward slashes.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$bp   = Join-Path $root "bedrock\ChristmasPack_BP"
$rp   = Join-Path $root "bedrock\ChristmasPack_RP"
$out  = Join-Path $root "bedrock\ChristmasPack.mcaddon"

if (-not (Test-Path $bp)) { throw "Missing $bp" }
if (-not (Test-Path $rp)) { throw "Missing $rp" }

if (Test-Path $out) { Remove-Item -Force $out }

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$tmp = Join-Path $env:TEMP ("xmas-mcaddon-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Force $tmp | Out-Null
try {
    Copy-Item -Recurse $bp (Join-Path $tmp "ChristmasPack_BP")
    Copy-Item -Recurse $rp (Join-Path $tmp "ChristmasPack_RP")

    $fs = [System.IO.File]::Open($out, [System.IO.FileMode]::Create)
    try {
        $archive = New-Object System.IO.Compression.ZipArchive($fs, [System.IO.Compression.ZipArchiveMode]::Create)
        try {
            Get-ChildItem -Recurse -File $tmp | ForEach-Object {
                $rel = $_.FullName.Substring($tmp.Length + 1).Replace('\', '/')
                [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
                    $archive, $_.FullName, $rel, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
            }
        } finally {
            $archive.Dispose()
        }
    } finally {
        $fs.Dispose()
    }
} finally {
    Remove-Item -Recurse -Force $tmp -ErrorAction SilentlyContinue
}

Write-Host "Packaged: $out ($((Get-Item $out).Length) bytes)"
