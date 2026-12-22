package com.example.korokthrusters.network;

import com.example.korokthrusters.KorokThrustersMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ThrusterJumpPayload() implements CustomPacketPayload {
    public static final ThrusterJumpPayload INSTANCE = new ThrusterJumpPayload();
    public static final CustomPacketPayload.Type<ThrusterJumpPayload> TYPE =
            new CustomPacketPayload.Type<>(KorokThrustersMod.id("thruster_jump"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ThrusterJumpPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
