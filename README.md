# Christmas Pack — Minecraft Dual-Edition Add-On / Mod

A Christmas gift pack for **both** Minecraft editions, built from one shared spec and asset pipeline.

| Feature | ID | Summary |
|---|---|---|
| 🍬 Candy Blaster | `xmas:candy_blaster` | Hitscan wand: 20-block range, 4 damage, 0.5 s cooldown, particle beam + firework sound |
| 🎁 Mystery Gift Block | `xmas:gift_block` | Breakable present: weighted loot (55 / 28 / 12 / 5), fireworks on rare+, 8 % **Krampus** mini-boss wave |
| 🚀 Santa Jetpack | `xmas:santa_jetpack` | Chestplate: sneak + airborne → vertical boost (0.12 / 2 ticks, capped at 0.45 b/t), snowflake trail |
| 🛷 Santa's Flying Sleigh | `xmas:sleigh_bell` → `xmas:flying_sleigh` | 2-seat conjured mount: look direction steers in 3D (0.55 b/t cruise), dismount grants Slow Falling, sleigh vanishes after the last rider leaves; 40-tick cooldown |

Verified targets (Dec 2026):
- **Bedrock Edition 26.71** — Script API `@minecraft/server` 2.12.0 (stable, Scripting V2 custom components)
- **Java Edition 26.4.1** — Fabric Loader 0.20.1 · Fabric API 0.170.0+26.4.1 · Loom 1.20 · Java 25

---

## Download

Ready-to-install files live in [`dist/`](dist/):

| File | Edition | Notes |
|---|---|---|
| [`dist/ChristmasPack.mcaddon`](dist/ChristmasPack.mcaddon) | Bedrock 26.71 | Contains both the Behavior Pack and Resource Pack |
| [`dist/xmas-1.1.0.jar`](dist/xmas-1.1.0.jar) | Java 26.4.1 (Fabric) | Requires Fabric Loader + Fabric API |

---

## Install — Bedrock Edition (Minecraft 26.71)

1. **Download** [`dist/ChristmasPack.mcaddon`](dist/ChristmasPack.mcaddon) (open the file on GitHub, then click the download button to save it).
2. **Import the add-on into Minecraft** — double-click the `.mcaddon` on Windows, or use *Open with → Minecraft* on Android / iOS. Both packs (**Christmas Pack BP** + **Christmas Pack RP**) install automatically.
   - *Manual install alternative:* unzip the `.mcaddon` and copy `ChristmasPack_BP` into `com.mojang/behavior_packs` and `ChristmasPack_RP` into `com.mojang/resource_packs`.
3. **Enable it on your world:** create or edit a world → **Resource Packs** → activate **Christmas Pack RP** → **Behavior Packs** → activate **Christmas Pack BP**.
4. No experimental toggles required. Done — try `/give @s xmas:candy_blaster` or craft a gift block.

## Install — Java Edition (Minecraft 26.4.1, Fabric)

1. **Install Fabric Loader 0.20.1** for Minecraft 26.4.1: run the installer from https://fabricmc.net/use/installer/ and select *Minecraft 26.4.1*.
2. **Download the two mods:**
   - [`dist/xmas-1.1.0.jar`](dist/xmas-1.1.0.jar) — this mod
   - **Fabric API** `0.170.x+26.4.1` from https://modrinth.com/mod/fabric-api/versions?g=26.4.1
3. **Put both `.jar` files into your `mods` folder** (create it if missing):
   - Windows: `%APPDATA%\.minecraft\mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
   - Linux: `~/.minecraft/mods`
4. **Launch Minecraft** with the `fabric-loader-0.20.1-26.4.1` profile. Done — try `/give @s xmas:candy_blaster` or craft a gift block.

---

## Crafting recipes (identical in both editions)

| Item | Pattern | Keys |
|---|---|---|
| Candy Blaster | `DGD` / ` S ` / ` S ` | D = red dye, G = gold ingot, S = stick |
| Mystery Gift Block | `PPP` / `PRP` / `PPP` | P = oak planks, R = red dye |
| Santa Jetpack | `IRI` / `IFI` / `F F` | I = iron ingot, R = redstone, F = firework rocket |
| Sleigh Bell | ` G ` / `GGG` / ` S ` | G = gold ingot, S = stick |

## Gameplay details (parity contract — `shared-assets/spec.json`)

**Candy Blaster** — right-click to fire; hits the nearest entity or block along your view up to 20 blocks; 4 damage; 10-tick cooldown; end-rod beam + firework impact.

**Mystery Gift Block** — break to roll one weighted tier:
- 55 % common — cookies 2–4, snowballs 4–8, coal 1–2, iron nuggets 4–8
- 28 % uncommon — emerald 1–2, golden apple 1, diamond 1
- 12 % rare — diamond 2–3 + firework rockets 3 → **fireworks show**
- 5 % jackpot — netherite ingot 1 → **fireworks show**
- Independent 8 % roll: **Krampus wave** — "Krampus is coming!" title, Evoker *Krampus* (Speed + Strength 30 s) + 3 *Krampus Minion* Vindicators (Speed 30 s). Each wave mob drops a bonus (netherite ingot + 2 diamonds) when killed.

**Santa Jetpack** — worn in the chest slot; while sneaking and airborne (not flying/gliding/on ground) you get a vertical boost every 2 ticks, clamped at 0.45 blocks/tick; snowflake particles + boost sound. Armor: chest defense 6, 240 durability.

**Sleigh Bell / Santa's Flying Sleigh** — right-click (not sneaking) to conjure `xmas:flying_sleigh` under you and mount it; 40-tick summon cooldown. Point where you want to go: the sleigh accelerates smoothly along your view direction (including up/down) to 0.55 blocks/tick with no gravity, colliding with terrain. Seat 0 is the pilot; a second player can right-click the sleigh to ride as passenger. Sneak to dismount — an airborne dismount grants Slow Falling (10 s); once the last rider leaves, the sleigh lingers 10 ticks, puffs snow, and vanishes.

---

## Repository layout

```text
minecraft/
├── plan.md                     # full build plan (all phases complete)
├── README.md
├── dist/                       # ready-to-install release artifacts
│   ├── ChristmasPack.mcaddon   #   ← Bedrock
│   └── xmas-1.1.0.jar          #   ← Java (Fabric)
├── shared-assets/
│   ├── spec.json               # single source of truth: loot weights, recipes, tuning
│   ├── textures/               # generated item/block/entity PNGs + armor layer + pack icon
│   └── sounds/                 # generated WAVs (Ogg step needs ffmpeg — optional)
├── tools/
│   ├── gen_textures.py         # procedural pixel-art generator (Pillow)
│   ├── gen_sounds.py           # WAV synth; OGG via ffmpeg if available
│   ├── sync_assets.ps1         # copies shared-assets into both editions
│   ├── package_mcaddon.ps1     # repackages bedrock/ChristmasPack.mcaddon
│   └── cleanup_bedrock_packs.ps1  # removes stale installed Bedrock packs + world refs
├── bedrock/
│   ├── ChristmasPack_BP/       # behavior pack (items, block, entities, recipes, scripts/main.js)
│   ├── ChristmasPack_RP/       # resource pack (textures, attachable, entity models, lang)
│   └── ChristmasPack.mcaddon   # ← Bedrock artifact
└── java-fabric/                # Fabric mod source (Gradle project; src/main + src/client)
    └── build/libs/xmas-1.1.0.jar   # ← Java artifact (after `gradlew build`)
```

## Development

**Java (Fabric)**
```powershell
$env:JAVA_HOME="C:\Users\kwsim\.jdks\jdk-25.0.5.1+2"   # JDK 25 required by Loom 1.20
cd java-fabric
.\gradlew build        # → build/libs/xmas-1.1.0.jar
.\gradlew runClient    # dev client with the mod
.\gradlew runServer    # dev server (run/eula.txt already accepted)
```

**Bedrock**
- Scripts live in `bedrock/ChristmasPack_BP/scripts/main.js` (plain JS, no bundler needed — imports `@minecraft/server`).
- After editing packs: `pwsh tools/package_mcaddon.ps1` to rebuild `ChristmasPack.mcaddon`.
- If an old installed pack shadows a new import, run `pwsh tools/cleanup_bedrock_packs.ps1` (dry run by default); add `-Execute` to move matching `com.mojang` behavior/resource pack folders to the Recycle Bin and clean stale world pack references (original world JSON files are backed up to `%TEMP%\xmas-bedrock-cleanup-backup-*`; add `-PermanentDelete` to skip the Recycle Bin).

**Assets**
```powershell
python tools/gen_textures.py     # rewrite textures in shared-assets/textures
pwsh tools/sync_assets.ps1       # copy into Bedrock RP + Fabric resources
```
Custom sound effects are stubbed: WAVs exist in `shared-assets/sounds/`; v1 uses vanilla sound events on both editions. Run `python tools/gen_sounds.py` when ffmpeg is installed to produce `.ogg`s, then add a `sound_definitions.json` (Bedrock) / `sounds.json` (Java).

## Verified so far

- Bedrock: all JSON validated, `main.js` syntax-checked, `.mcaddon` packaged (in-game test still recommended — see checklist below).
- Java: `gradlew build` ✅ · dev-server smoke test ✅ (`xmas 1.1.0` loaded, `setblock xmas:gift_block` OK, `/summon xmas:flying_sleigh` OK, `sleigh_bell` item parses, spawned sleigh auto-vanishes when empty) · all resource JSONs validated.

### In-game test checklist (both editions)

1. `/give @s xmas:candy_blaster` → shoot a mob: 2 hearts damage, 0.5 s cooldown, visible beam, sound.
2. Place + break 15–20 `xmas:gift_block` → drops match tiers, fireworks on rare+, boss wave at ~8 % (title + Krampus) with bonus drop on kill.
3. Craft all four recipes from the recipe book.
4. Wear the jetpack, jump + hold sneak → you rise to the cap; particles + sound; jetpack renders on your back.
5. Use `xmas:sleigh_bell` → Santa's Sleigh appears and mounts you; look up/down/left/right to fly in any direction; a second player right-clicks to board; sneak to dismount → Slow Falling if airborne, sleigh puffs snow and vanishes ~0.5 s later; bell cooldown ~2 s.
