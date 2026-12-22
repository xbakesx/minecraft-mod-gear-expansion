package com.example.korokthrusters;

import com.example.korokthrusters.registry.ModComponents;
import com.example.korokthrusters.registry.ModItems;
import com.example.korokthrusters.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KorokThrustersMod implements ModInitializer {
    public static final String MOD_ID = "korok_thrusters";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModComponents.initialize();
        ModItems.initialize();
        ModRecipes.initialize();
        LOGGER.info("Initialized {} (Phase 3: items, combat & thruster boot crafting)", MOD_ID);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
