package com.christmas.xmas.block;

import com.christmas.xmas.logic.BossEvent;
import com.christmas.xmas.logic.LootRoller;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class GiftBlock extends Block {
    public static final double BOSS_CHANCE = 0.08;

    public GiftBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
                              BlockEntity blockEntity, ItemStack destroyedWith) {
        Vec3 center = Vec3.atCenterOf(pos);
        RandomSource random = level.getRandom();

        // Sparkle (mirrors Bedrock: endrod + random.orb)
        level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z, 12, 0.35, 0.35, 0.35, 0.02);
        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.4F);

        // Weighted loot tier (spec: 55 / 28 / 12 / 5)
        LootRoller.Result result = LootRoller.roll(random);
        for (ItemStack stack : result.drops()) {
            Block.popResource(level, pos, stack);
        }

        // Fireworks on rare or better
        if (result.tier() == LootRoller.Tier.RARE || result.tier() == LootRoller.Tier.JACKPOT) {
            celebrate(level, center);
        }

        // Independent mini-boss roll
        if (random.nextDouble() < BOSS_CHANCE) {
            BossEvent.spawnKrampusWave(level, center, player);
        }
    }

    private static void celebrate(ServerLevel level, Vec3 loc) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < 2; i++) {
            double ox = (random.nextDouble() - 0.5) * 2.0;
            double oz = (random.nextDouble() - 0.5) * 2.0;
            FireworkRocketEntity firework = new FireworkRocketEntity(
                    level, loc.x + ox, loc.y + 0.5, loc.z + oz, new ItemStack(Items.FIREWORK_ROCKET));
            level.addFreshEntity(firework);
        }
        level.playSound(null, loc.x, loc.y, loc.z,
                SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
