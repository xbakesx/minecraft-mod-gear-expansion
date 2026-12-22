package com.example.korokthrusters.recipe;

import com.example.korokthrusters.registry.ModComponents;
import com.example.korokthrusters.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;

public class ThrusterBootRecipe extends CustomRecipe {
    public static final String NAME_SUFFIX = " with Netherwart Thrusters";

    public static final ThrusterBootRecipe INSTANCE = new ThrusterBootRecipe();
    public static final MapCodec<ThrusterBootRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, ThrusterBootRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<ThrusterBootRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private ThrusterBootRecipe() {
    }

    public static boolean isBootItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ItemTags.FOOT_ARMOR)) {
            return true;
        }
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == EquipmentSlot.FEET;
    }

    private static ItemStack findEligibleBoots(CraftingInput input) {
        if (input.ingredientCount() != 2) {
            return ItemStack.EMPTY;
        }

        ItemStack boots = ItemStack.EMPTY;
        boolean foundThrusters = false;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.is(ModItems.NETHERWART_THRUSTERS)) {
                if (foundThrusters) {
                    return ItemStack.EMPTY;
                }
                foundThrusters = true;
            } else if (isBootItem(stack)) {
                if (!boots.isEmpty() || ModComponents.hasThrusters(stack)) {
                    return ItemStack.EMPTY;
                }
                boots = stack;
            } else {
                return ItemStack.EMPTY;
            }
        }

        return foundThrusters ? boots : ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !findEligibleBoots(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack sourceBoots = findEligibleBoots(input);
        if (sourceBoots.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // copyWithCount(1) preserves enchantments, durability, armor trims, dye color, custom name, and other components.
        ItemStack result = sourceBoots.copyWithCount(1);
        result.set(ModComponents.HAS_NETHERWART_THRUSTERS, true);

        Component originalName = result.getHoverName();
        if (!originalName.getString().endsWith(NAME_SUFFIX)) {
            boolean hadCustomName = result.has(DataComponents.CUSTOM_NAME);
            MutableComponent updatedName = originalName.copy().append(NAME_SUFFIX);
            if (!hadCustomName) {
                // Keep default boot names crisp and non-italic like vanilla items; preserve italic/style on anvil-renamed boots.
                updatedName = updatedName.withStyle(style -> style.withItalic(false));
            }
            result.set(DataComponents.CUSTOM_NAME, updatedName);
        }

        return result;
    }

    @Override
    public RecipeSerializer<ThrusterBootRecipe> getSerializer() {
        return SERIALIZER;
    }
}
