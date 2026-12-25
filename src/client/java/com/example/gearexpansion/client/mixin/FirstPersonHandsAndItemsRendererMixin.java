package com.example.gearexpansion.client.mixin;

import com.example.gearexpansion.item.LeafStormItem;
import com.example.gearexpansion.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
    @Inject(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
                    ordinal = 1
            )
    )
    private void gearExpansion$applyLeafStormSpin(
            PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState state,
            float partialTicks,
            float xRot,
            InteractionHand hand,
            float attack,
            ItemStack itemStack,
            float inverseArmHeight,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            CallbackInfo ci
    ) {
        if (hand != InteractionHand.MAIN_HAND || !itemStack.is(ModItems.LEAF_STORM)) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        float cooldownPercent = player.getCooldowns().getCooldownPercent(itemStack, partialTicks);
        if (cooldownPercent <= 0.0F) {
            return;
        }

        float elapsedTicks = (1.0F - cooldownPercent) * LeafStormItem.SPIN_COOLDOWN_TICKS;
        if (elapsedTicks < 0.0F || elapsedTicks >= LeafStormItem.SPIN_ANIMATION_TICKS) {
            return;
        }

        float progress = elapsedTicks / LeafStormItem.SPIN_ANIMATION_TICKS;
        // Smooth ease-out full 360-degree horizontal spin sweep.
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        float invert = player.getMainArm() == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        float arc = Mth.sin(progress * (float) Math.PI);

        poseStack.translate(invert * -0.35F * arc, 0.05F * arc, -0.3F * arc);
        poseStack.rotateDegrees(Axis.XP, 35.0F * arc);
        poseStack.rotateDegrees(Axis.YP, invert * eased * 360.0F);
    }
}
