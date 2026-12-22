package com.example.korokthrusters.registry;

import com.example.korokthrusters.KorokThrustersMod;
import com.example.korokthrusters.item.KorokLeafItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public final class ModItems {
    public static final Item LEAF = register(
            "leaf",
            Item::new,
            new Item.Properties()
    );

    public static final Item KOROK_LEAF = register(
            "korok_leaf",
            KorokLeafItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .attributes(KorokLeafItem.createAttributes())
    );

    public static final Item NETHERWART_THRUSTERS = register(
            "netherwart_thrusters",
            Item::new,
            new Item.Properties()
    );

    public static final ResourceKey<CreativeModeTab> KOROK_THRUSTERS_TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, KorokThrustersMod.id("korok_thrusters"));

    public static final CreativeModeTab KOROK_THRUSTERS_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            KOROK_THRUSTERS_TAB_KEY,
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(KOROK_LEAF))
                    .title(Component.translatable("itemGroup.korok_thrusters.korok_thrusters"))
                    .displayItems((parameters, output) -> {
                        output.accept(LEAF);
                        output.accept(KOROK_LEAF);
                        output.accept(NETHERWART_THRUSTERS);
                    })
                    .build()
    );

    private ModItems() {
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, KorokThrustersMod.id(name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        // Ensures static item and creative tab fields are initialized during mod startup.
    }
}
