<#
.SYNOPSIS
Remove installed Christmas Pack Bedrock add-on copies and stale world pack references.

.DESCRIPTION
Scans Minecraft Bedrock com.mojang folders (new launcher and UWP package roots) for
behavior/resource packs whose manifest UUID matches the Christmas Pack. Dry run by
default. With -Execute it moves matching pack folders to the Recycle Bin (unless
-PermanentDelete) and removes matching entries from each world's
world_behavior_packs.json / world_resource_packs.json after backing them up.

.EXAMPLE
pwsh tools/cleanup_bedrock_packs.ps1
pwsh tools/cleanup_bedrock_packs.ps1 -Execute
pwsh tools/cleanup_bedrock_packs.ps1 -Execute -PermanentDelete
#>
param(
    [switch]$Execute,
    [switch]$PermanentDelete,
    [switch]$KeepWorldRefs,
    [string[]]$MojangRoot,
    [string]$BackupDir
)

$ErrorActionPreference = 'Stop'

$BP_UUID = '6f3a1c2e-8b4d-4e5f-9a6b-7c8d9e0f1a2b'
$RP_UUID = '9c6d4f51-be70-4b8c-ad9e-0f1a2b3c4d5e'
$PACK_UUIDS = @($BP_UUID, $RP_UUID)
$PACK_DIRS = @('behavior_packs', 'resource_packs', 'development_behavior_packs', 'development_resource_packs')

function Get-DefaultMojangRoots {
    $roots = @()

    $uwpPackages = @(
        'Microsoft.MinecraftUWP_8wekyb3d8bbwe',
        'Microsoft.MinecraftWindowsBeta_8wekyb3d8bbwe',
        'Microsoft.MinecraftPreview_8wekyb3d8bbwe'
    )
    foreach ($pkg in $uwpPackages) {
        $candidate = Join-Path $env:LOCALAPPDATA "Packages\$pkg\LocalState\games\com.mojang"
        if (Test-Path -LiteralPath $candidate) {
            $roots += $candidate
        }
    }

    $usersDir = Join-Path $env:APPDATA 'Minecraft Bedrock\Users'
    if (Test-Path -LiteralPath $usersDir) {
        Get-ChildItem -LiteralPath $usersDir -Directory -ErrorAction SilentlyContinue | ForEach-Object {
            $candidate = Join-Path $_.FullName 'games\com.mojang'
            if (Test-Path -LiteralPath $candidate) {
                $roots += $candidate
            }
        }
    }

    return $roots | Select-Object -Unique
}

function Get-ManifestHeader {
    param([string]$PackDir)

    $manifestPath = Join-Path $PackDir 'manifest.json'
    if (-not (Test-Path -LiteralPath $manifestPath)) {
        return $null
    }
    try {
        $json = Get-Content -LiteralPath $manifestPath -Raw -ErrorAction Stop | ConvertFrom-Json -ErrorAction Stop
        return $json.header
    } catch {
        return $null
    }
}

if ($MojangRoot) {
    $roots = @($MojangRoot)
} else {
    $roots = @(Get-DefaultMojangRoots)
}

if ($roots.Count -eq 0) {
    Write-Host 'No Minecraft Bedrock com.mojang folders were found.'
    exit 0
}

$packFolders = New-Object System.Collections.Generic.List[object]
foreach ($root in $roots) {
    foreach ($sub in $PACK_DIRS) {
        $dir = Join-Path $root $sub
        if (-not (Test-Path -LiteralPath $dir)) {
            continue
        }
        Get-ChildItem -LiteralPath $dir -Directory -ErrorAction SilentlyContinue | ForEach-Object {
            $header = Get-ManifestHeader $_.FullName
            if ($null -eq $header) {
                return
            }
            $uuid = [string]$header.uuid
            if ($PACK_UUIDS -notcontains $uuid) {
                return
            }
            $version = if ($header.version) { ($header.version -join '.') } else { '?' }
            $kind = if ($uuid -eq $BP_UUID) { 'Behavior' } else { 'Resource' }
            $packFolders.Add([pscustomobject]@{
                Kind    = $kind
                Uuid    = $uuid
                Version = $version
                Path    = $_.FullName
            })
        }
    }
}

$worldEdits = New-Object System.Collections.Generic.List[object]
if (-not $KeepWorldRefs) {
    foreach ($root in $roots) {
        $worldsDir = Join-Path $root 'minecraftWorlds'
        if (-not (Test-Path -LiteralPath $worldsDir)) {
            continue
        }
        Get-ChildItem -LiteralPath $worldsDir -Directory -ErrorAction SilentlyContinue | ForEach-Object {
            $world = $_
            $targets = @(
                [pscustomobject]@{ File = 'world_behavior_packs.json'; Uuid = $BP_UUID; Kind = 'Behavior' },
                [pscustomobject]@{ File = 'world_resource_packs.json'; Uuid = $RP_UUID; Kind = 'Resource' }
            )
            foreach ($target in $targets) {
                $path = Join-Path $world.FullName $target.File
                if (-not (Test-Path -LiteralPath $path)) {
                    continue
                }
                try {
                    $raw = Get-Content -LiteralPath $path -Raw -ErrorAction Stop
                    $entries = @()
                    if ($raw.Trim()) {
                        # PS 5.1 writes a JSON array to the pipeline as one object; assign first.
                        $parsed = ConvertFrom-Json -InputObject $raw -ErrorAction Stop
                        if ($null -ne $parsed) {
                            if ($parsed -is [System.Array]) {
                                $entries = $parsed
                            } else {
                                $entries = @($parsed)
                            }
                        }
                    }
                } catch {
                    Write-Warning "Skipping unreadable $path : $($_.Exception.Message)"
                    continue
                }
                $keep = @($entries | Where-Object { $_.pack_id -ne $target.Uuid })
                if ($keep.Count -ne $entries.Count) {
                    $worldEdits.Add([pscustomobject]@{
                        Kind    = $target.Kind
                        Uuid    = $target.Uuid
                        World   = $world.Name
                        Path    = $path
                        Keep    = $keep
                        Removed = $entries.Count - $keep.Count
                    })
                }
            }
        }
    }
}

Write-Host 'Christmas Pack Bedrock cleanup'
Write-Host 'Roots scanned:'
$roots | ForEach-Object { Write-Host "  $_" }

if ($packFolders.Count -eq 0) {
    Write-Host 'Installed pack folders found: 0'
} else {
    Write-Host "Installed pack folders found: $($packFolders.Count)"
    foreach ($m in $packFolders) {
        Write-Host ("  [{0}] v{1}  {2}" -f $m.Kind, $m.Version, $m.Path)
    }
}

if ($KeepWorldRefs) {
    Write-Host 'World pack references: skipped (-KeepWorldRefs)'
} elseif ($worldEdits.Count -eq 0) {
    Write-Host 'World pack references to clean: 0'
} else {
    Write-Host "World pack references to clean: $($worldEdits.Count)"
    foreach ($edit in $worldEdits) {
        $unit = if ($edit.Removed -eq 1) { 'entry' } else { 'entries' }
        Write-Host ("  {0} ({1}) - remove {2} {3}" -f $edit.Path, $edit.Kind, $edit.Removed, $unit)
    }
}

if ($packFolders.Count -eq 0 -and ($KeepWorldRefs -or $worldEdits.Count -eq 0)) {
    Write-Host 'Nothing to clean.'
    exit 0
}

if (-not $Execute) {
    Write-Host ''
    Write-Host 'DRY RUN: no files were changed. Re-run with -Execute to apply.'
    exit 0
}

$running = @(Get-Process -Name 'Minecraft.Windows', 'Minecraft.Client' -ErrorAction SilentlyContinue)
if ($running.Count -gt 0) {
    throw 'Minecraft Bedrock is running. Close it before running this script with -Execute.'
}

if (-not $KeepWorldRefs -and $worldEdits.Count -gt 0) {
    if (-not $BackupDir) {
        $BackupDir = Join-Path $env:TEMP ('xmas-bedrock-cleanup-backup-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
    }
    New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null

    $index = 0
    foreach ($edit in $worldEdits) {
        $index++
        $safeName = '{0:D2}_{1}_{2}_{3}' -f $index, $edit.Kind, $edit.World, (Split-Path $edit.Path -Leaf)
        Copy-Item -LiteralPath $edit.Path -Destination (Join-Path $BackupDir $safeName) -Force

        $keepArray = @($edit.Keep)
        $parts = @()
        foreach ($entry in $keepArray) {
            $ver = @($entry.version)
            $parts += '{"pack_id":"' + [string]$entry.pack_id + '","version":[' + ($ver -join ',') + ']}'
        }
        if ($parts.Count -eq 0) {
            $json = '[]'
        } else {
            $json = '[' + ($parts -join "`r`n") + ']'
        }
        Set-Content -LiteralPath $edit.Path -Value $json -Encoding ASCII
        $unit = if ($edit.Removed -eq 1) { 'entry' } else { 'entries' }
        Write-Host ("Cleaned world {0} {1}: removed {2} {3}" -f $edit.World, (Split-Path $edit.Path -Leaf), $edit.Removed, $unit)
    }
    Write-Host "World pack reference backups: $BackupDir"
}

$failed = $false
if ($packFolders.Count -gt 0) {
    if (-not $PermanentDelete) {
        Add-Type -AssemblyName Microsoft.VisualBasic
    }
    foreach ($m in $packFolders) {
        try {
            if ($PermanentDelete) {
                Remove-Item -LiteralPath $m.Path -Recurse -Force -ErrorAction Stop
                Write-Host "Deleted: $($m.Path)"
            } else {
                [Microsoft.VisualBasic.FileIO.FileSystem]::DeleteDirectory($m.Path, 'OnlyErrorDialogs', 'SendToRecycleBin')
                Write-Host "Recycled: $($m.Path)"
            }
        } catch {
            $failed = $true
            Write-Warning "Could not remove $($m.Path): $($_.Exception.Message)"
        }
    }
}

Write-Host 'Cleanup complete.'
if ($failed) {
    exit 1
}
