package com.example.gearexpansion.registry;

import com.example.gearexpansion.GearExpansionMod;
import com.example.gearexpansion.item.LeafBasedItem;
import com.example.gearexpansion.item.LeafStormItem;
import com.example.gearexpansion.item.WindOfTheForestItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.function.Function;

public final class ModItems {
    public static final Item LEAF = register(
            "leaf",
            LeafBasedItem::new,
            new Item.Properties()
    );

    public static final Item WIND_OF_THE_FOREST = register(
            "wind_of_the_forest",
            WindOfTheForestItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .attributes(WindOfTheForestItem.createAttributes())
    );

    public static final Item LEAF_STORM = register(
            "leaf_storm",
            LeafStormItem::new,
            new Item.Properties()
                    .tool(
                            ToolMaterial.IRON,
                            BlockTags.MINEABLE_WITH_AXE,
                            LeafStormItem.ATTACK_DAMAGE_BASELINE,
                            LeafStormItem.ATTACK_SPEED_BASELINE,
                            5.0F
                    )
                    .repairable(LEAF)
    );

    public static final ResourceKey<EquipmentAsset> MASK_OF_THE_FOREST_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, GearExpansionMod.id("mask_of_the_forest"));

    /** Player standing height is 1.8 blocks; multiplying scale by 5/9 yields an exact 1.0-block height. */
    public static final double MASK_SCALE_MODIFIER = (1.0 / 1.8) - 1.0;

    public static final Item MASK_OF_THE_FOREST = register(
            "mask_of_the_forest",
            LeafBasedItem::new,
            new Item.Properties()
                    .durability(ArmorType.HELMET.getDurability(ArmorMaterials.COPPER.durability()))
                    .enchantable(ArmorMaterials.COPPER.enchantmentValue())
                    .repairable(LEAF)
                    .component(
                            DataComponents.EQUIPPABLE,
                            Equippable.builder(EquipmentSlot.HEAD)
                                    .setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
                                    .setAsset(MASK_OF_THE_FOREST_ASSET)
                                    .build()
                    )
                    .attributes(ItemAttributeModifiers.builder()
                            .add(
                                    Attributes.SCALE,
                                    new AttributeModifier(
                                            GearExpansionMod.id("mask_of_the_forest_scale"),
                                            MASK_SCALE_MODIFIER,
                                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                                    ),
                                    EquipmentSlotGroup.HEAD
                            )
                            .build())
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
                        output.accept(LEAF_STORM);
                        output.accept(MASK_OF_THE_FOREST);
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
