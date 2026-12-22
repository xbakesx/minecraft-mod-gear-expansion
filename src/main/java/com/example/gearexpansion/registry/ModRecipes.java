package com.example.gearexpansion.registry;

import com.example.gearexpansion.GearExpansionMod;
import com.example.gearexpansion.recipe.ThrusterBootRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class ModRecipes {
    public static final RecipeSerializer<ThrusterBootRecipe> THRUSTER_BOOT_RECIPE_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            GearExpansionMod.id("crafting_special_thruster_boots"),
            ThrusterBootRecipe.SERIALIZER
    );

    private ModRecipes() {
    }

    public static void initialize() {
        // Ensures static recipe serializer registration runs during mod startup.
    }
}
