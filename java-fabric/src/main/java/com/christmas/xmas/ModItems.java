package com.christmas.xmas;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModItems {
    public static final ResourceKey<Item> CANDY_BLASTER_KEY =
            ResourceKey.create(Registries.ITEM, XmasMod.id("candy_blaster"));
    public static final Item CANDY_BLASTER = Registry.register(
            BuiltInRegistries.ITEM,
            CANDY_BLASTER_KEY,
            new Item(new Item.Properties().setId(CANDY_BLASTER_KEY).stacksTo(1)));

    public static final ResourceKey<Item> SANTA_JETPACK_KEY =
            ResourceKey.create(Registries.ITEM, XmasMod.id("santa_jetpack"));
    public static final Item SANTA_JETPACK = Registry.register(
            BuiltInRegistries.ITEM,
            SANTA_JETPACK_KEY,
            new Item(new Item.Properties()
                    .setId(SANTA_JETPACK_KEY)
                    .humanoidArmor(ModArmor.SANTA_JETPACK_MATERIAL, ArmorType.CHESTPLATE)));

    public static final ResourceKey<Item> GIFT_BLOCK_ITEM_KEY =
            ResourceKey.create(Registries.ITEM, XmasMod.id("gift_block"));
    public static final Item GIFT_BLOCK = Registry.register(
            BuiltInRegistries.ITEM,
            GIFT_BLOCK_ITEM_KEY,
            new BlockItem(ModBlocks.GIFT_BLOCK, new Item.Properties()
                    .useBlockDescriptionPrefix()
                    .setId(GIFT_BLOCK_ITEM_KEY)));

    public static final ResourceKey<Item> SLEIGH_BELL_KEY =
            ResourceKey.create(Registries.ITEM, XmasMod.id("sleigh_bell"));
    public static final Item SLEIGH_BELL = Registry.register(
            BuiltInRegistries.ITEM,
            SLEIGH_BELL_KEY,
            new Item(new Item.Properties().setId(SLEIGH_BELL_KEY).stacksTo(1)));

    private ModItems() {
    }

    public static void register() {
        // Static initialisers perform the registration.
    }

    public static void registerCreativeTab() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> {
            output.accept(CANDY_BLASTER);
            output.accept(SANTA_JETPACK);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output ->
                output.accept(GIFT_BLOCK));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
                output.accept(SLEIGH_BELL));
    }
}
