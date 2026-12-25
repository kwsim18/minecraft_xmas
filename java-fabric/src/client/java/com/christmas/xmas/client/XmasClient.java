package com.christmas.xmas.client;

import com.christmas.xmas.ModEntities;
import com.christmas.xmas.XmasMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;

public class XmasClient implements ClientModInitializer {
    public static final ModelLayerLocation FLYING_SLEIGH_LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(XmasMod.MOD_ID, "flying_sleigh"), "main");

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(FLYING_SLEIGH_LAYER, FlyingSleighModel::createBodyLayer);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER,
                ModEntities.FLYING_SLEIGH, FlyingSleighRenderer::new);
    }
}
