package com.example.korokthrusters.registry;

import com.example.korokthrusters.KorokThrustersMod;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;

public final class ModComponents {
    public static final DataComponentType<Boolean> HAS_NETHERWART_THRUSTERS = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            KorokThrustersMod.id("has_netherwart_thrusters"),
            DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build()
    );

    private ModComponents() {
    }

    public static boolean hasThrusters(ItemStack stack) {
        return !stack.isEmpty() && Boolean.TRUE.equals(stack.get(HAS_NETHERWART_THRUSTERS));
    }

    public static void initialize() {
        // Ensures static DataComponentType registration runs during mod startup.
    }
}
