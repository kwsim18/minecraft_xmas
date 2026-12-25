package com.christmas.xmas.logic;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * "Krampus" mini-boss wave: 1 Evoker + 3 Vindicators.
 * Mirrors the Bedrock spawnBossWave + entityDie bonus-drop logic.
 */
public final class BossEvent {
    public static final String BOSS_TAG = "xmas_boss";
    private static final int MINION_COUNT = 3;
    private static final int EFFECT_DURATION_TICKS = 600;

    private BossEvent() {
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!entity.entityTags().contains(BOSS_TAG)) {
                return;
            }
            if (!(entity.level() instanceof ServerLevel level)) {
                return;
            }

            Vec3 loc = entity.position();
            for (ItemStack stack : LootRoller.bossBonusDrops()) {
                Block.popResource(level, entity.blockPosition(), stack);
            }
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    loc.x, loc.y + 0.5, loc.z, 30, 0.3, 0.5, 0.3, 0.2);
            level.playSound(null, loc.x, loc.y, loc.z,
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        });
    }

    public static void spawnKrampusWave(ServerLevel level, Vec3 center, ServerPlayer player) {
        BlockPos origin = BlockPos.containing(center);

        Evoker boss = EntityTypes.EVOKER.spawn(level, origin.above(), EntitySpawnReason.EVENT);
        if (boss != null) {
            boss.setCustomName(Component.translatable("xmas.boss.krampus"));
            boss.setCustomNameVisible(true);
            boss.addEffect(new MobEffectInstance(MobEffects.SPEED, EFFECT_DURATION_TICKS, 0), null);
            boss.addEffect(new MobEffectInstance(MobEffects.STRENGTH, EFFECT_DURATION_TICKS, 0), null);
            boss.entityTags().add(BOSS_TAG);
        }

        for (int i = 0; i < MINION_COUNT; i++) {
            int ox = level.getRandom().nextInt(7) - 3;
            int oz = level.getRandom().nextInt(7) - 3;
            Vindicator minion = EntityTypes.VINDICATOR.spawn(level, origin.offset(ox, 0, oz), EntitySpawnReason.EVENT);
            if (minion != null) {
                minion.setCustomName(Component.translatable("xmas.boss.minion"));
                minion.setCustomNameVisible(true);
                minion.addEffect(new MobEffectInstance(MobEffects.SPEED, EFFECT_DURATION_TICKS, 0), null);
                minion.entityTags().add(BOSS_TAG);
            }
        }

        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.2F, 1.0F);

        if (player != null) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 10));
            player.connection.send(new ClientboundSetTitleTextPacket(
                    Component.translatable("xmas.boss.title").withStyle(ChatFormatting.RED)));
            player.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.translatable("xmas.boss.subtitle").withStyle(ChatFormatting.GRAY)));
        }
    }
}
