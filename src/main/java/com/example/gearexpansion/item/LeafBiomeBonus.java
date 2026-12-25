package com.example.gearexpansion.item;

import net.minecraft.tags.BiomeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

public final class LeafBiomeBonus {
    public static final float FOREST_DAMAGE_MULTIPLIER = 2.0F;

    private LeafBiomeBonus() {
    }

    public static boolean isInForestBiome(Entity entity) {
        return entity != null && entity.level().getBiome(entity.blockPosition()).is(BiomeTags.IS_FOREST);
    }

    /**
     * Returns the extra damage added by {@code Item.getAttackDamageBonus} so leaf-based items
     * deal double damage when used in a forest biome.
     */
    public static float computeBonusDamage(Entity victim, float baseDamage, DamageSource damageSource) {
        Entity sourceEntity = damageSource.getEntity();
        Entity checkEntity = sourceEntity != null ? sourceEntity : victim;
        return isInForestBiome(checkEntity) ? baseDamage * (FOREST_DAMAGE_MULTIPLIER - 1.0F) : 0.0F;
    }
}
