package com.example.gearexpansion.movement;

import com.example.gearexpansion.registry.ModComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ThrusterJumpManager {
    public static final int MAX_AIR_JUMPS = 1;
    public static final double VERTICAL_BOOST = 0.56;
    public static final double FORWARD_BOOST = 0.68;
    public static final double NETHER_BOOST_MULTIPLIER = 1.5;
    private static final int COOLDOWN_TICKS = 4;

    private static final Map<UUID, PlayerJumpState> PLAYER_STATES = new ConcurrentHashMap<>();

    private ThrusterJumpManager() {
    }

    public static boolean hasThrusterBootsEquipped(Player player) {
        return ModComponents.hasThrusters(player.getItemBySlot(EquipmentSlot.FEET));
    }

    public static boolean canResetCharges(Player player) {
        return player.onGround()
                || player.isInWater()
                || player.isInLava()
                || player.onClimbable()
                || player.getAbilities().flying
                || player.isFallFlying()
                || player.isPassenger();
    }

    public static Vec3 computeThrustVelocity(Player player) {
        float yawRad = player.getYRot() * (float) (Math.PI / 180.0);
        double forwardX = -Mth.sin(yawRad);
        double forwardZ = Mth.cos(yawRad);
        double multiplier = player.level().dimension() == Level.NETHER ? NETHER_BOOST_MULTIPLIER : 1.0;
        // Purely yaw-based so client prediction and server-authoritative motion match exactly
        // (ServerPlayer.getDeltaMovement() does not reflect client-driven horizontal input).
        return new Vec3(
                forwardX * FORWARD_BOOST * multiplier,
                VERTICAL_BOOST * multiplier,
                forwardZ * FORWARD_BOOST * multiplier
        );
    }

    public static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (canResetCharges(player)) {
                PlayerJumpState state = PLAYER_STATES.get(player.getUUID());
                if (state != null) {
                    state.airJumpsRemaining = MAX_AIR_JUMPS;
                }
            }
        }
    }

    public static void handleJumpRequest(ServerPlayer player) {
        if (!hasThrusterBootsEquipped(player) || player.isSpectator()) {
            return;
        }
        if (canResetCharges(player)) {
            PlayerJumpState state = PLAYER_STATES.get(player.getUUID());
            if (state != null) {
                state.airJumpsRemaining = MAX_AIR_JUMPS;
            }
            return;
        }

        PlayerJumpState state = PLAYER_STATES.computeIfAbsent(player.getUUID(), id -> new PlayerJumpState());
        if (state.airJumpsRemaining <= 0) {
            return;
        }

        int currentTick = player.tickCount;
        // Handle respawn/tickCount reset safely so a fresh entity is never stuck on cooldown.
        if (currentTick >= state.lastJumpTick && (currentTick - state.lastJumpTick) < COOLDOWN_TICKS) {
            return;
        }

        state.airJumpsRemaining--;
        state.lastJumpTick = currentTick;

        Vec3 thrust = computeThrustVelocity(player);
        player.setDeltaMovement(thrust);
        player.needsSync = true;
        // Reset accumulated fall distance at ignition so mid-air recovery saves the player;
        // falling farther after the boost still accrues normal fall distance.
        player.resetFallDistance();
        player.connection.send(new ClientboundSetEntityMotionPacket(player));

        spawnThrusterEffects(player.level(), player);
    }

    public static void removePlayer(UUID playerId) {
        PLAYER_STATES.remove(playerId);
    }

    private static void spawnThrusterEffects(ServerLevel level, ServerPlayer player) {
        double x = player.getX();
        double y = player.getY() + 0.05;
        double z = player.getZ();

        level.sendParticles(ParticleTypes.FLAME, x, y, z, 14, 0.25, 0.08, 0.25, 0.06);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, x, y, z, 18, 0.3, 0.12, 0.3, 0.08);
        level.sendParticles(ParticleTypes.SMOKE, x, y, z, 8, 0.22, 0.08, 0.22, 0.03);

        level.playSound(null, player, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.75F, 1.25F);
        level.playSound(null, player, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.45F, 1.55F);
    }

    private static final class PlayerJumpState {
        int airJumpsRemaining = MAX_AIR_JUMPS;
        int lastJumpTick = -COOLDOWN_TICKS;
    }
}
