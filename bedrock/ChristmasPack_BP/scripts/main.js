// Christmas Pack — Bedrock scripting (Script API v2, @minecraft/server 2.12.0)
// Implements: Candy Blaster, Mystery Gift Block (loot + fireworks + Krampus wave), Santa Jetpack.
// Tuning mirrors shared-assets/spec.json.

import {
  world,
  system,
  ItemStack,
  EquipmentSlot,
  EntityDamageCause,
} from "@minecraft/server";

// ---------------------------------------------------------------------------
// Tuning (keep in sync with shared-assets/spec.json)
// ---------------------------------------------------------------------------
const BLASTER = { cooldownTicks: 10, range: 20, damage: 4 };

const JETPACK = {
  boostIntervalTicks: 2,
  boostVertical: 0.25,
  maxVerticalSpeed: 0.45,
};

const BOSS = {
  chance: 0.08,
  evokerType: "minecraft:evoker",
  vindicatorType: "minecraft:vindicator",
  bossName: "Krampus",
  minionName: "Krampus Minion",
  minionCount: 3,
  effectDurationTicks: 600,
  bonusDrops: [
    { item: "minecraft:netherite_ingot", min: 1, max: 1 },
    { item: "minecraft:diamond", min: 2, max: 2 },
  ],
};

const LOOT_TIERS = [
  {
    id: "common",
    weight: 55,
    entries: [
      { item: "minecraft:cookie", min: 2, max: 4 },
      { item: "minecraft:snowball", min: 4, max: 8 },
      { item: "minecraft:coal", min: 1, max: 2 },
      { item: "minecraft:iron_nugget", min: 4, max: 8 },
    ],
  },
  {
    id: "uncommon",
    weight: 28,
    entries: [
      { item: "minecraft:emerald", min: 1, max: 2 },
      { item: "minecraft:golden_apple", min: 1, max: 1 },
      { item: "minecraft:diamond", min: 1, max: 1 },
    ],
  },
  {
    id: "rare",
    weight: 12,
    entries: [
      { item: "minecraft:diamond", min: 2, max: 3 },
      { item: "minecraft:firework_rocket", min: 3, max: 3 },
    ],
  },
  {
    id: "jackpot",
    weight: 5,
    entries: [{ item: "minecraft:netherite_ingot", min: 1, max: 1 }],
  },
];

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------
const lastBlasterUse = new Map(); // player.id -> system tick of last shot
const bossEntityIds = new Set(); // entity ids spawned as part of a Krampus wave

function randInt(min, max) {
  return min + Math.floor(Math.random() * (max - min + 1));
}

function pickWeighted(tiers) {
  const total = tiers.reduce((sum, t) => sum + t.weight, 0);
  let roll = Math.random() * total;
  for (const tier of tiers) {
    roll -= tier.weight;
    if (roll < 0) return tier;
  }
  return tiers[tiers.length - 1];
}

function spawnLoot(dimension, location, entries) {
  for (const entry of entries) {
    try {
      const stack = new ItemStack(entry.item, randInt(entry.min, entry.max));
      dimension.spawnItem(stack, location);
    } catch {
      // invalid item or unloaded chunk — skip
    }
  }
}

// ---------------------------------------------------------------------------
// Candy Blaster
// ---------------------------------------------------------------------------
function fireBlaster(player) {
  const now = system.currentTick;
  const last = lastBlasterUse.get(player.id);
  if (last !== undefined && now - last < BLASTER.cooldownTicks) return;
  lastBlasterUse.set(player.id, now);

  const dimension = player.dimension;
  const eye = player.getHeadLocation();
  const dir = player.getViewDirection();

  // nearest of entity hit vs block hit
  let end = {
    x: eye.x + dir.x * BLASTER.range,
    y: eye.y + dir.y * BLASTER.range,
    z: eye.z + dir.z * BLASTER.range,
  };
  let hitEntity;

  let entityHits = [];
  try {
    entityHits = dimension.getEntitiesFromRay(eye, dir, {
      maxDistance: BLASTER.range,
      excludeTypes: ["minecraft:player"],
    });
  } catch {
    entityHits = [];
  }
  const entityHit = entityHits[0];

  let blockHit;
  try {
    blockHit = player.getBlockFromViewDirection({
      maxDistance: BLASTER.range,
      includePassableBlocks: false,
      includeLiquidBlocks: false,
    });
  } catch {
    blockHit = undefined;
  }

  const entityDist = entityHit ? entityHit.distance : Infinity;
  const blockCenter = blockHit
    ? {
        x: blockHit.block.location.x + 0.5,
        y: blockHit.block.location.y + 0.5,
        z: blockHit.block.location.z + 0.5,
      }
    : undefined;
  const blockDist = blockCenter
    ? Math.hypot(blockCenter.x - eye.x, blockCenter.y - eye.y, blockCenter.z - eye.z)
    : Infinity;

  if (entityHit && entityDist <= blockDist) {
    hitEntity = entityHit.entity;
    try {
      end = hitEntity.getHeadLocation();
    } catch {
      end = hitEntity.location;
    }
  } else if (blockCenter) {
    end = blockCenter;
  }

  // beam particles (eye -> end)
  const start = {
    x: eye.x + dir.x * 0.5,
    y: eye.y + dir.y * 0.5,
    z: eye.z + dir.z * 0.5,
  };
  drawBeam(dimension, start, end);

  // impact burst
  try {
    dimension.spawnParticle("minecraft:critical_hit_emitter", end);
  } catch {
    // ignore
  }

  // damage
  if (hitEntity) {
    try {
      hitEntity.applyDamage(BLASTER.damage, {
        cause: EntityDamageCause.entityAttack,
        damagingEntity: player,
      });
    } catch {
      // target became invalid — ignore
    }
  }

  try {
    dimension.playSound("firework.shoot", player.location, { volume: 1.0, pitch: 1.2 });
  } catch {
    // ignore
  }
}

function drawBeam(dimension, from, to) {
  const dx = to.x - from.x;
  const dy = to.y - from.y;
  const dz = to.z - from.z;
  const len = Math.hypot(dx, dy, dz);
  if (len < 0.1) return;
  const steps = Math.max(1, Math.floor(len / 0.6));
  for (let i = 0; i <= steps; i++) {
    const t = i / steps;
    try {
      dimension.spawnParticle("minecraft:endrod", {
        x: from.x + dx * t,
        y: from.y + dy * t,
        z: from.z + dz * t,
      });
    } catch {
      // unloaded chunk — stop drawing
      break;
    }
  }
}

// ---------------------------------------------------------------------------
// Mystery Gift Block
// ---------------------------------------------------------------------------
function celebrate(dimension, loc) {
  for (let i = 0; i < 2; i++) {
    try {
      dimension.spawnEntity("minecraft:fireworks_rocket", {
        x: loc.x + (Math.random() - 0.5) * 2,
        y: loc.y + 1,
        z: loc.z + (Math.random() - 0.5) * 2,
      });
    } catch {
      try {
        dimension.spawnParticle("minecraft:large_explosion", loc);
      } catch {
        // ignore
      }
    }
  }
  try {
    dimension.playSound("firework.launch", loc, { volume: 1.0, pitch: 1.0 });
  } catch {
    // ignore
  }
}

function spawnBossWave(dimension, loc, player) {
  const types = [BOSS.evokerType];
  for (let i = 0; i < BOSS.minionCount; i++) types.push(BOSS.vindicatorType);

  types.forEach((type, index) => {
    const pos = {
      x: loc.x + (Math.random() * 6 - 3),
      y: loc.y,
      z: loc.z + (Math.random() * 6 - 3),
    };
    let mob;
    try {
      mob = dimension.spawnEntity(type, pos);
    } catch {
      return;
    }
    const isBoss = index === 0;
    try {
      mob.nameTag = isBoss ? BOSS.bossName : BOSS.minionName;
      mob.addEffect("speed", BOSS.effectDurationTicks, { amplifier: 0 });
      if (isBoss) {
        mob.addEffect("strength", BOSS.effectDurationTicks, { amplifier: 0 });
      }
    } catch {
      // ignore
    }
    bossEntityIds.add(mob.id);
  });

  try {
    dimension.playSound("mob.evocation_illager.prepare_attack", loc, { volume: 1.2 });
  } catch {
    // ignore
  }

  if (player) {
    try {
      player.onScreenDisplay.setTitle("§cKrampus is coming!", {
        fadeInDuration: 5,
        stayDuration: 50,
        fadeOutDuration: 10,
        subtitle: "§7A gift gone wrong...",
      });
    } catch {
      // ignore
    }
  }
}

const giftBlockComponent = {
  onPlayerBreak(event) {
    const block = event.block;
    const dimension = block.dimension;
    const loc = {
      x: block.location.x + 0.5,
      y: block.location.y + 0.5,
      z: block.location.z + 0.5,
    };

    // sparkle
    try {
      dimension.spawnParticle("minecraft:endrod", loc);
      dimension.playSound("random.orb", loc, { volume: 0.8, pitch: 1.4 });
    } catch {
      // ignore
    }

    // weighted loot
    const tier = pickWeighted(LOOT_TIERS);
    spawnLoot(dimension, loc, tier.entries);

    // fireworks on rare or better
    if (tier.id === "rare" || tier.id === "jackpot") {
      celebrate(dimension, loc);
    }

    // independent mini-boss roll
    if (Math.random() < BOSS.chance) {
      spawnBossWave(dimension, loc, event.player);
    }
  },
};

// Bonus drop when Krampus dies
world.afterEvents.entityDie.subscribe((event) => {
  const dead = event.deadEntity;
  if (!dead || !bossEntityIds.has(dead.id)) return;
  bossEntityIds.delete(dead.id);
  try {
    spawnLoot(dead.dimension, dead.location, BOSS.bonusDrops);
    dead.dimension.spawnParticle("minecraft:totem_particle", dead.location);
    dead.dimension.playSound("random.levelup", dead.location, { volume: 1.0 });
  } catch {
    // ignore
  }
});

// ---------------------------------------------------------------------------
// Santa Jetpack
// ---------------------------------------------------------------------------
system.runInterval(() => {
  for (const player of world.getAllPlayers()) {
    try {
      const equippable = player.getComponent("minecraft:equippable");
      const chest = equippable?.getEquipment(EquipmentSlot.Chest);
      if (!chest || chest.typeId !== "xmas:santa_jetpack") continue;

      if (!player.isSneaking || player.isOnGround) continue;
      if (player.isFlying || player.isGliding) continue;

      const velocity = player.getVelocity();
      if (velocity.y >= JETPACK.maxVerticalSpeed) continue;

      // applyImpulse cannot be used on players; applyKnockback with zero
      // horizontal force gives a clean vertical boost.
      player.applyKnockback({ x: 0, z: 0 }, JETPACK.boostVertical);

      const feet = player.location;
      player.dimension.spawnParticle("minecraft:basic_flame_particle", {
        x: feet.x,
        y: feet.y + 0.2,
        z: feet.z,
      });
      if (system.currentTick % 10 === 0) {
        player.playSound("firework.launch", { volume: 0.35, pitch: 1.6 });
      }
    } catch {
      // player left / invalid state — skip
    }
  }
}, JETPACK.boostIntervalTicks);

// ---------------------------------------------------------------------------
// Custom component registration (Script API v2 startup event)
// ---------------------------------------------------------------------------
system.beforeEvents.startup.subscribe((event) => {
  event.itemComponentRegistry.registerCustomComponent("xmas:candy_blaster", {
    onUse(useEvent) {
      const source = useEvent.source;
      if (!source || source.typeId !== "minecraft:player") return;
      fireBlaster(source);
    },
  });
  event.blockComponentRegistry.registerCustomComponent("xmas:gift_block", giftBlockComponent);
});
