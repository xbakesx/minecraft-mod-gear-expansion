package com.example.gearexpansion.client.mixin;

import com.example.gearexpansion.registry.ModItems;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin {
    @Inject(method = "evaluateWhichHandsToRender", at = @At("HEAD"), cancellable = true)
    private static void gearExpansion$hideOffhandForTwoHanded(
            LocalPlayer player,
            CallbackInfoReturnable<FirstPersonHandsAndItemsRenderState.HandRenderSelection> cir
    ) {
        if (player.getMainHandItem().is(ModItems.LEAF_STORM)) {
            cir.setReturnValue(FirstPersonHandsAndItemsRenderState.HandRenderSelection.RENDER_MAIN_HAND_ONLY);
        }
    }
}
