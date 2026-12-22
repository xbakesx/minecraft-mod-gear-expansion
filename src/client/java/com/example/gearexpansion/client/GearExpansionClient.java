package com.example.gearexpansion.client;

import com.example.gearexpansion.GearExpansionMod;
import com.example.gearexpansion.client.input.JumpInputTracker;
import com.example.gearexpansion.registry.ModComponents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class GearExpansionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        JumpInputTracker.register();

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (ModComponents.hasThrusters(stack)) {
                lines.add(Component.translatable("tooltip.gear_expansion.thrusters_equipped")
                        .withStyle(ChatFormatting.GOLD));
            }
        });

        GearExpansionMod.LOGGER.info("Initialized {} client (Phase 4: complete)", GearExpansionMod.MOD_ID);
    }
}
