package com.christmas.xmas;

import com.christmas.xmas.block.GiftBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final ResourceKey<Block> GIFT_BLOCK_KEY =
            ResourceKey.create(Registries.BLOCK, XmasMod.id("gift_block"));

    public static final Block GIFT_BLOCK = Registry.register(
            BuiltInRegistries.BLOCK,
            GIFT_BLOCK_KEY,
            new GiftBlock(BlockBehaviour.Properties.of()
                    .setId(GIFT_BLOCK_KEY)
                    .strength(1.5F)
                    .noLootTable())
    );

    private ModBlocks() {
    }

    public static void register() {
        // Static initialisers perform the registration.
    }
}
