package com.christmas.xmas;

import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModArmor {
    /** Client-rendered equipment asset: assets/xmas/equipment/santa_jetpack.json */
    public static final ResourceKey<EquipmentAsset> SANTA_JETPACK_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, XmasMod.id("santa_jetpack"));

    public static final ArmorMaterial SANTA_JETPACK_MATERIAL = new ArmorMaterial(
            15,                                          // durability multiplier (x16 => 240)
            ArmorMaterials.makeDefense(0, 0, 6, 0, 0),   // chest defense = 6 (spec: protection 6)
            9,                                           // enchantment value
            SoundEvents.ARMOR_EQUIP_IRON,                // Holder<SoundEvent>
            0.0F,                                        // toughness
            0.0F,                                        // knockback resistance
            ItemTags.REPAIRS_IRON_ARMOR,
            SANTA_JETPACK_ASSET
    );

    private ModArmor() {
    }
}
