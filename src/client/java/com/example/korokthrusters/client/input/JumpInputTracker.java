package com.example.korokthrusters.client.input;

import com.example.korokthrusters.movement.ThrusterJumpManager;
import com.example.korokthrusters.network.ThrusterJumpPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class JumpInputTracker {
    private static final int MIN_AIRBORNE_TICKS = 2;

    private static boolean wasJumpDown;
    private static boolean hasReleasedSinceAirborne;
    private static int airJumpsRemaining = ThrusterJumpManager.MAX_AIR_JUMPS;
    private static int ticksAirborne;

    private JumpInputTracker() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(JumpInputTracker::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> resetState());
    }

    private static void resetState() {
        wasJumpDown = false;
        hasReleasedSinceAirborne = false;
        airJumpsRemaining = ThrusterJumpManager.MAX_AIR_JUMPS;
        ticksAirborne = 0;
    }

    private static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            resetState();
            return;
        }

        boolean jumpDown = minecraft.options.keyJump.isDown();
        if (minecraft.gui.screen() != null || minecraft.gui.overlay() != null) {
            // Avoid firing immediately when closing a screen while holding Space.
            hasReleasedSinceAirborne = false;
            wasJumpDown = jumpDown;
            return;
        }

        if (ThrusterJumpManager.canResetCharges(player)) {
            airJumpsRemaining = ThrusterJumpManager.MAX_AIR_JUMPS;
            hasReleasedSinceAirborne = false;
            ticksAirborne = 0;
            wasJumpDown = jumpDown;
            return;
        }

        ticksAirborne++;
        if (!jumpDown) {
            hasReleasedSinceAirborne = true;
        } else if (!wasJumpDown
                && hasReleasedSinceAirborne
                && ticksAirborne >= MIN_AIRBORNE_TICKS
                && airJumpsRemaining > 0
                && !player.isSpectator()
                && ThrusterJumpManager.hasThrusterBootsEquipped(player)) {
            airJumpsRemaining--;
            hasReleasedSinceAirborne = false;

            // Predict locally for zero-latency feel; server validates and broadcasts effects.
            player.setDeltaMovement(ThrusterJumpManager.computeThrustVelocity(player));
            player.resetFallDistance();
            ClientPlayNetworking.send(ThrusterJumpPayload.INSTANCE);
        }

        wasJumpDown = jumpDown;
    }
}
