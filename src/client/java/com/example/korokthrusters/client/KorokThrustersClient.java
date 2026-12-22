package com.example.korokthrusters.client;

import com.example.korokthrusters.KorokThrustersMod;
import com.example.korokthrusters.client.input.JumpInputTracker;
import com.example.korokthrusters.registry.ModComponents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class KorokThrustersClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        JumpInputTracker.register();

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (ModComponents.hasThrusters(stack)) {
                lines.add(Component.translatable("tooltip.korok_thrusters.thrusters_equipped")
                        .withStyle(ChatFormatting.GOLD));
            }
        });

        KorokThrustersMod.LOGGER.info("Initialized {} client (Phase 4: complete)", KorokThrustersMod.MOD_ID);
    }
}
