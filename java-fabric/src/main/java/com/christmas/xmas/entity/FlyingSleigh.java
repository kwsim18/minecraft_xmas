package com.christmas.xmas.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Santa's Flying Sleigh: a server-simulated, gravity-less mount steered by the
 * pilot's view direction. Mirrors shared-assets/spec.json and main.js.
 */
public class FlyingSleigh extends Entity {
    public static final int SEATS = 2;
    public static final int SUMMON_COOLDOWN_TICKS = 40;
    public static final int VANISH_DELAY_TICKS = 10;
    public static final double CRUISE_SPEED = 0.55;
    public static final double ACCELERATION = 0.18;
    public static final int DISMOUNT_SLOW_FALLING_TICKS = 200;
    private static final int TRAIL_INTERVAL_TICKS = 2;
    private static final int JINGLE_INTERVAL_TICKS = 20;

    private final Set<UUID> lastRiderIds = new HashSet<>();
    private int emptyTicks;

    public FlyingSleigh(EntityType<? extends FlyingSleigh> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && this.getPassengers().size() < SEATS;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        // The sleigh is server-simulated like a minecart: leaving this null stops
        // the controlling client from sending client-authoritative vehicle packets.
        return null;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        InteractionResult superInteraction = super.interact(player, hand, location);
        if (superInteraction != InteractionResult.PASS) {
            return superInteraction;
        }
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide()) {
            if (!player.isPassenger() && this.getPassengers().size() < SEATS && player.startRiding(this, true, true)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.serverTick(serverLevel);
        }
    }

    private void serverTick(ServerLevel level) {
        Set<UUID> currentRiderIds = new HashSet<>();
        for (Entity passenger : this.getPassengers()) {
            currentRiderIds.add(passenger.getUUID());
        }

        for (UUID oldId : this.lastRiderIds) {
            if (currentRiderIds.contains(oldId)) {
                continue;
            }
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(oldId);
            if (player != null && !player.onGround()) {
                player.addEffect(new MobEffectInstance(
                        MobEffects.SLOW_FALLING, DISMOUNT_SLOW_FALLING_TICKS, 0, false, false));
            }
        }
        this.lastRiderIds.clear();
        this.lastRiderIds.addAll(currentRiderIds);

        if (this.getPassengers().isEmpty()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.emptyTicks++;
            if (this.emptyTicks >= VANISH_DELAY_TICKS) {
                this.vanish(level);
            }
            return;
        }
        this.emptyTicks = 0;

        if (this.getFirstPassenger() instanceof Player pilot) {
            Vec3 view = pilot.getViewVector(1.0F);
            Vec3 target = view.scale(CRUISE_SPEED);
            Vec3 current = this.getDeltaMovement();
            Vec3 next = current.add(target.subtract(current).scale(ACCELERATION));
            this.setDeltaMovement(next);
            this.setYRot(pilot.getYRot());
            this.setXRot(pilot.getXRot());
            this.move(MoverType.SELF, next);
        }

        if (this.tickCount % TRAIL_INTERVAL_TICKS == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 0.15, this.getZ(),
                    2, 0.25, 0.1, 0.25, 0.01);
        }
        if (this.tickCount % JINGLE_INTERVAL_TICKS == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.35F, 1.8F);
        }
    }

    private void vanish(ServerLevel level) {
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                this.getX(), this.getY() + 0.4, this.getZ(),
                12, 0.35, 0.25, 0.35, 0.02);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 1.3F);
        this.discard();
    }
}
