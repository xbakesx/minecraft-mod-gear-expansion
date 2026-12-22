package com.example.korokthrusters;

import com.example.korokthrusters.movement.ThrusterJumpManager;
import com.example.korokthrusters.network.ThrusterJumpPayload;
import com.example.korokthrusters.registry.ModComponents;
import com.example.korokthrusters.registry.ModItems;
import com.example.korokthrusters.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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

        PayloadTypeRegistry.serverboundPlay().register(ThrusterJumpPayload.TYPE, ThrusterJumpPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ThrusterJumpPayload.TYPE, (payload, context) ->
                context.server().execute(() -> ThrusterJumpManager.handleJumpRequest(context.player()))
        );
        ServerTickEvents.END_SERVER_TICK.register(ThrusterJumpManager::onServerTick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                ThrusterJumpManager.removePlayer(handler.player.getUUID())
        );

        LOGGER.info("Initialized {} (Phase 4: complete)", MOD_ID);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
