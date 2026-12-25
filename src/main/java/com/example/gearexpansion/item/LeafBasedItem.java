package com.example.gearexpansion.item;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

/**
 * Simple leaf-based item that deals double melee damage in forest biomes.
 */
public class LeafBasedItem extends Item {
    public LeafBasedItem(Properties properties) {
        super(properties);
    }

    @Override
    public float getAttackDamageBonus(Entity victim, float damage, DamageSource damageSource) {
        return LeafBiomeBonus.computeBonusDamage(victim, damage, damageSource);
    }
}
