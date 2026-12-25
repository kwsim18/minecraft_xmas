package com.christmas.xmas;

import com.christmas.xmas.entity.FlyingSleigh;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;

public final class ModEntities {
    public static final ResourceKey<EntityType<?>> FLYING_SLEIGH_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, XmasMod.id("flying_sleigh"));

    public static final EntityType<FlyingSleigh> FLYING_SLEIGH = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            FLYING_SLEIGH_KEY,
            EntityType.Builder.<FlyingSleigh>of(FlyingSleigh::new, MobCategory.MISC)
                    .sized(1.2F, 1.1F)
                    // Java entity-space forward is +z; the model faces -z in model space.
                    .passengerAttachments(
                            new Vec3(0.0, 0.62, 0.30),
                            new Vec3(0.0, 0.62, -0.30))
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .fireImmune()
                    .build(FLYING_SLEIGH_KEY));

    private ModEntities() {
    }

    public static void register() {
        // Static initialiser performs the registration.
    }
}
