package com.example.gearexpansion;

import com.example.gearexpansion.movement.ThrusterJumpManager;
import com.example.gearexpansion.network.ThrusterJumpPayload;
import com.example.gearexpansion.registry.ModComponents;
import com.example.gearexpansion.registry.ModItems;
import com.example.gearexpansion.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GearExpansionMod implements ModInitializer {
    public static final String MOD_ID = "gear_expansion";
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

        // Two-handed Leaf Storm prevents any off-hand action (shields, maps, etc.) while selected.
        UseItemCallback.EVENT.register((player, level, hand) ->
                hand == InteractionHand.OFF_HAND && player.getMainHandItem().is(ModItems.LEAF_STORM)
                        ? InteractionResult.FAIL
                        : InteractionResult.PASS
        );
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) ->
                hand == InteractionHand.OFF_HAND && player.getMainHandItem().is(ModItems.LEAF_STORM)
                        ? InteractionResult.FAIL
                        : InteractionResult.PASS
        );
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) ->
                hand == InteractionHand.OFF_HAND && player.getMainHandItem().is(ModItems.LEAF_STORM)
                        ? InteractionResult.FAIL
                        : InteractionResult.PASS
        );

        LOGGER.info("Initialized {} (Phase 4: complete)", MOD_ID);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
