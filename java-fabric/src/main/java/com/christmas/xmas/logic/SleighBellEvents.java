package com.christmas.xmas.logic;

import com.christmas.xmas.ModEntities;
import com.christmas.xmas.ModItems;
import com.christmas.xmas.entity.FlyingSleigh;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/**
 * Sleigh Bell: summons Santa's Flying Sleigh under the user and mounts them.
 * Cooldown and tuning mirror shared-assets/spec.json.
 */
public final class SleighBellEvents {
    private SleighBellEvents() {
    }

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(ModItems.SLEIGH_BELL)) {
                return InteractionResult.PASS;
            }
            if (player.getCooldowns().isOnCooldown(stack)) {
                return InteractionResult.FAIL;
            }
            if (player.getVehicle() instanceof FlyingSleigh || player.isShiftKeyDown()) {
                return InteractionResult.FAIL;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                ServerLevel serverLevel = serverPlayer.level();
                FlyingSleigh sleigh = new FlyingSleigh(ModEntities.FLYING_SLEIGH, serverLevel);
                sleigh.setPos(serverPlayer.getX(), serverPlayer.getY() + 0.1, serverPlayer.getZ());
                sleigh.setYRot(serverPlayer.getYRot());
                serverLevel.addFreshEntity(sleigh);
                if (serverPlayer.startRiding(sleigh, true, true)) {
                    serverPlayer.getCooldowns().addCooldown(stack, FlyingSleigh.SUMMON_COOLDOWN_TICKS);
                    serverLevel.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9F, 1.6F);
                    serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                            serverPlayer.getX(), serverPlayer.getY() + 0.6, serverPlayer.getZ(),
                            12, 0.35, 0.35, 0.35, 0.02);
                } else {
                    sleigh.discard();
                    return InteractionResult.FAIL;
                }
            }
            return InteractionResult.SUCCESS;
        });
    }
}
