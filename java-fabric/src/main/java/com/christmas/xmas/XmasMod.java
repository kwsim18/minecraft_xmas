package com.christmas.xmas;

import com.christmas.xmas.logic.BlasterEvents;
import com.christmas.xmas.logic.BossEvent;
import com.christmas.xmas.logic.JetpackTicker;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XmasMod implements ModInitializer {
    public static final String MOD_ID = "xmas";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModItems.registerCreativeTab();
        BlasterEvents.register();
        BossEvent.register();
        JetpackTicker.register();
        LOGGER.info("Christmas Pack loaded: Candy Blaster, Mystery Gift Block, Santa Jetpack");
    }
}
