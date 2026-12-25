package com.christmas.xmas.logic;

import com.christmas.xmas.ModItems;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Candy Blaster hitscan: range 20, damage 4, cooldown 10 ticks.
 * Mirrors shared-assets/spec.json and bedrock/ChristmasPack_BP/scripts/main.js.
 */
public final class BlasterEvents {
    public static final int COOLDOWN_TICKS = 10;
    public static final double RANGE = 20.0;
    public static final float DAMAGE = 4.0F;
    private static final double BEAM_STEP = 0.6;

    private BlasterEvents() {
    }

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(ModItems.CANDY_BLASTER)) {
                return InteractionResult.PASS;
            }
            if (player.getCooldowns().isOnCooldown(stack)) {
                return InteractionResult.FAIL;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                fire(serverPlayer, stack);
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static void fire(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.level();
        Vec3 start = player.getEyePosition();

        // Hitscan: nearest of block or entity hit along the view vector
        HitResult hit = ProjectileUtil.getHitResultOnViewVector(
                player, entity -> entity.isPickable() && !entity.isSpectator(), RANGE);
        Vec3 end = hit.getLocation();

        drawBeam(level, start, end);

        // Impact burst
        level.sendParticles(ParticleTypes.FIREWORK, end.x, end.y, end.z, 8, 0.15, 0.15, 0.15, 0.05);

        if (hit instanceof EntityHitResult entityHit) {
            Entity target = entityHit.getEntity();
            target.hurtServer(level, level.damageSources().playerAttack(player), DAMAGE);
        }

        level.playSound(null, start.x, start.y, start.z,
                SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.8F, 1.4F);
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
    }

    private static void drawBeam(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        if (length < 0.1) {
            return;
        }
        int steps = Math.max(1, (int) Math.floor(length / BEAM_STEP));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.add(delta.scale((double) i / steps));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }
}
