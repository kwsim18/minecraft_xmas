package com.christmas.xmas.logic;

import com.christmas.xmas.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Santa Jetpack: while worn in the chest slot, sneaking and airborne, apply a
 * vertical boost every 2 ticks, capped at 0.45 blocks/tick.
 * Mirrors shared-assets/spec.json (boost_impulse 0.12, max_vertical_speed 0.45).
 */
public final class JetpackTicker {
    private static final int BOOST_INTERVAL_TICKS = 2;
    private static final double BOOST_IMPULSE = 0.12;
    private static final double MAX_VERTICAL_SPEED = 0.45;
    private static final int SOUND_INTERVAL_TICKS = 10;

    private JetpackTicker() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % BOOST_INTERVAL_TICKS != 0) {
                return;
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
                if (!chest.is(ModItems.SANTA_JETPACK)) {
                    continue;
                }
                if (!player.isShiftKeyDown() || player.onGround()) {
                    continue;
                }
                if (player.getAbilities().flying || player.isFallFlying()) {
                    continue;
                }

                Vec3 velocity = player.getDeltaMovement();
                if (velocity.y >= MAX_VERTICAL_SPEED) {
                    continue;
                }

                // Same impulse + client sync pattern vanilla uses (ApplyEntityImpulse)
                player.addDeltaMovement(new Vec3(0.0, BOOST_IMPULSE, 0.0));
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
                player.syncVelocity = false;
                player.applyPostImpulseGraceTime(10);

                ServerLevel level = player.level();
                level.sendParticles(ParticleTypes.SNOWFLAKE,
                        player.getX(), player.getY() + 0.2, player.getZ(), 2, 0.2, 0.1, 0.2, 0.01);
                if (server.getTickCount() % SOUND_INTERVAL_TICKS == 0) {
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.35F, 1.6F);
                }
            }
        });
    }
}
