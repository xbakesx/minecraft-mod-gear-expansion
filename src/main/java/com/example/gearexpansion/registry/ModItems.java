package com.example.gearexpansion.registry;

import com.example.gearexpansion.GearExpansionMod;
import com.example.gearexpansion.item.WindOfTheForestItem;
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

    public static final Item WIND_OF_THE_FOREST = register(
            "wind_of_the_forest",
            WindOfTheForestItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .attributes(WindOfTheForestItem.createAttributes())
    );

    public static final Item NETHERWART_THRUSTERS = register(
            "netherwart_thrusters",
            Item::new,
            new Item.Properties()
    );

    public static final ResourceKey<CreativeModeTab> GEAR_EXPANSION_TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, GearExpansionMod.id("gear_expansion"));

    public static final CreativeModeTab GEAR_EXPANSION_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            GEAR_EXPANSION_TAB_KEY,
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(WIND_OF_THE_FOREST))
                    .title(Component.translatable("itemGroup.gear_expansion.gear_expansion"))
                    .displayItems((parameters, output) -> {
                        output.accept(LEAF);
                        output.accept(WIND_OF_THE_FOREST);
                        output.accept(NETHERWART_THRUSTERS);
                    })
                    .build()
    );

    private ModItems() {
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, GearExpansionMod.id(name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        // Ensures static item and creative tab fields are initialized during mod startup.
    }
}
