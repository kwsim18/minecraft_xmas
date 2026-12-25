# Christmas Edition Add-On / Mod — Dual-Edition Build Plan

A custom Minecraft Christmas gift pack containing:
1. **Candy Blaster** (`xmas:candy_blaster`) — Hitscan blaster/wand with cooldown and particle tracer beam.
2. **Mystery Gift Block** (`xmas:gift_block`) — Breakable Christmas present with weighted random loot, fireworks, and mini-boss events.
3. **Santa Jetpack** (`xmas:santa_jetpack`) — Equippable chestplate that gives mid-air boost when sneaking + airborne.

**Status: IMPLEMENTED** (all phases A–D complete; see README.md for install + test checklist).

---

## 0. Targets (verified Dec 25, 2026)

| Component | Version |
|---|---|
| Java Edition | 26.4.1 |
| Fabric Loader / API / Loom | 0.20.1 / 0.170.0+26.4.1 / 1.20-SNAPSHOT |
| Java toolchain | 25 (JDK at `~\.jdks\jdk-25.0.5.1+2`) |
| Bedrock Edition | 26.71 |
| Bedrock Script API | `@minecraft/server` 2.12.0 (stable, Scripting V2) |

---

## 1. Gameplay Spec (parity contract = `shared-assets/spec.json`)

### Candy Blaster
- Right-click: hitscan eye → 20 blocks (nearest entity or block); 4 damage; 10-tick cooldown; no ammo; stack 1.
- Beam: particle line at 0.6-block steps; impact burst; firework-launch sound (vanilla reference).
- Recipe: `DGD / _S_ / _S_` (red dye / gold ingot / stick).

### Mystery Gift Block
- Break → weighted tier: common 55 (cookies 2–4, snowballs 4–8, coal 1–2, iron nuggets 4–8) · uncommon 28 (emerald 1–2, golden apple 1, diamond 1) · rare 12 (diamond 2–3 + firework rockets 3) · jackpot 5 (netherite ingot 1).
- Fireworks (2 rockets + launch sound) on rare/jackpot. Sparkle always.
- Independent 8 % roll → **Krampus wave**: title "Krampus is coming!", Evoker *Krampus* (Speed + Strength, 600 ticks) + 3 Vindicator *Krampus Minion* (Speed, 600 ticks). Wave mobs are tagged; on death drop bonus (netherite ingot + 2 diamonds) + totem particles + level-up sound.
- Recipe: `PPP / PRP / PPP` (oak planks / red dye).

### Santa Jetpack
- Chest-slot armor (defense 6, durability 240, iron equip sound; custom equipment asset `xmas:santa_jetpack`).
- Server tick: equipped + sneaking + airborne + not flying/gliding → boost 0.12 vertical every 2 ticks, cap 0.45 b/t; snowflakes + firework sound every 10 ticks.
- Recipe: `IRI / IFI / F F` (iron ingot / redstone / firework rocket).

---

## 2. Shared Assets & Generation Strategy

- `tools/gen_textures.py` (Python + Pillow) — procedural pixel art: 3× 16×16 item/block textures, 64×32 humanoid armor layer, pack icons (128×128).
- `tools/gen_sounds.py` — stdlib WAV synth → Ogg via ffmpeg (not installed → v1 uses vanilla sound events; WAVs kept in `shared-assets/sounds/`).
- `tools/sync_assets.ps1` — copies shared textures into Bedrock RP and Fabric resources.
- `tools/package_mcaddon.ps1` — zips BP + RP into `bedrock/ChristmasPack.mcaddon`.
- Models: hand-authored JSON (cube-all block; Bedrock attachable geometry). Blockbench optional for later polish.

## 3. Final Structure

```text
minecraft/
├── plan.md · README.md
├── shared-assets/ (spec.json, textures/, sounds/)
├── tools/ (gen_textures.py, gen_sounds.py, sync_assets.ps1, package_mcaddon.ps1)
├── bedrock/
│   ├── ChristmasPack_BP/ (manifest, items, blocks, recipes, scripts/main.js, texts)
│   ├── ChristmasPack_RP/ (manifest, attachables, textures, blocks.json, texts)
│   └── ChristmasPack.mcaddon
└── java-fabric/
    ├── build.gradle · settings.gradle · gradle.properties (foojay toolchain resolver)
    └── src/main/
        ├── java/com/christmas/xmas/ (XmasMod, ModBlocks, ModArmor, ModItems)
        │   ├── block/GiftBlock.java
        │   └── logic/ (BlasterEvents, BossEvent, JetpackTicker, LootRoller)
        └── resources/ (fabric.mod.json, assets/xmas/{items,models,blockstates,equipment,textures,lang}, data/xmas/recipe)
```

## 4. Implementation Phases

- [x] **A. Scaffolding + assets** — spec.json, texture generator (+ sync), sounds tool, packaging script.
- [x] **B. Bedrock add-on** — BP/RP manifests, items (cooldown/wearable JSON), block, recipes, `scripts/main.js` (Scripting V2 custom components at `system.beforeEvents.startup`), attachable + geometry, `.mcaddon` packaged; all JSON + JS syntax validated.
- [x] **C. Java Fabric mod** — template for 26.4.1, registries (items/block/sounds-free v1), BlasterEvents (`UseItemCallback` + `ProjectileUtil.getHitResultOnViewVector` + `ItemCooldowns`), GiftBlock (`playerDestroy` override + LootRoller + FireworkRocketEntity + BossEvent via `ServerLivingEntityEvents.AFTER_DEATH`), JetpackTicker (`ServerTickEvents.END_SERVER_TICK`, impulse + `ClientboundSetEntityMotionPacket`), resources (1.21.4+ `items/*.json` model defs, `equipment/santa_jetpack.json`, `data/xmas/recipe/*.json` singular folder).
- [x] **D. Verify + docs** — `gradlew build` OK · dev-server smoke test OK (mod loaded, `setblock xmas:gift_block`, `give` parses items) · 13/13 JSON valid · README + in-game checklist.

## 5. Key 26.4.1 API notes (from decompiled sources)

- Mapped names are Mojang-style (`net.minecraft.resources.Identifier`, `Level`, `ServerLevel.sendParticles`).
- Armor = `Item.Properties.humanoidArmor(ArmorMaterial, ArmorType)` + custom `ResourceKey<EquipmentAsset>`; rendering from `assets/<ns>/equipment/<name>.json`.
- Dyes are a `ColorCollection`: `Items.DYE.red()` (not `Items.RED_DYE`).
- Entity types live in `EntityTypes` (`EVOKER`, `VINDICATOR`); spawn reason enum = `EntitySpawnReason`.
- Velocity sync for players: `addDeltaMovement` + `connection.send(new ClientboundSetEntityMotionPacket(player))` (vanilla `ApplyEntityImpulse` pattern).
- Creative tabs via Fabric `CreativeModeTabEvents.modifyOutputEvent(ResourceKey<CreativeModeTab>)`.
- Recipe JSON: `key`/`pattern`/`result.id` inline item ids; folders `data/<ns>/recipe/`.

## 6. Optional follow-ups

1. Custom `.ogg` sounds (install ffmpeg → `gen_sounds.py` → add `sound_definitions.json` / `sounds.json` + register sound events).
2. Custom `xmas:krampus` entity instead of buffed vanilla Evoker.
3. Jetpack fuel system (100 fuel, regen on ground).
4. Blockbench-modeled jetpack attachable / richer gift block model.
5. Client run verification (`gradlew runClient`) — GUI checklist in README.