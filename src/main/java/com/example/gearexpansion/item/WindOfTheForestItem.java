package com.example.gearexpansion.item;

import com.example.gearexpansion.GearExpansionMod;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.phys.Vec3;

public class WindOfTheForestItem extends Item {
    /** Player base attack damage is 1.0, so +3.0 yields exactly 4.0 total damage on a full-strength hit. */
    public static final double ATTACK_DAMAGE_BONUS = 3.0;

    /** Vanilla Knockback enchantment adds +1.0 per level and LivingEntity.getKnockback divides by 2.0. */
    public static final double KNOCKBACK_LEVEL = 10.0;
    public static final double KNOCKBACK_POWER = KNOCKBACK_LEVEL / 2.0;

    /** Ensures high-knockback-resistance mobs (e.g. Ravagers, Iron Golems) are still visibly launched. */
    private static final double MIN_RESISTANCE_FACTOR = 0.25;
    private static final double UPWARD_LIFT = 0.45;
    private static final int LEAF_COLOR_ARGB = 0xFF5E8A2E;

    public WindOfTheForestItem(Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                Item.BASE_ATTACK_DAMAGE_ID,
                                ATTACK_DAMAGE_BONUS,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_KNOCKBACK,
                        new AttributeModifier(
                                GearExpansionMod.id("wind_of_the_forest_knockback"),
                                KNOCKBACK_LEVEL,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    @Override
    public float getAttackDamageBonus(Entity victim, float damage, DamageSource damageSource) {
        return LeafBiomeBonus.computeBonusDamage(victim, damage, damageSource);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        // Vanilla Attributes.ATTACK_KNOCKBACK is clamped to [0.0, 5.0] (max power 2.5),
        // so apply the full Knockback 10 impulse directly along the attacker's horizontal look vector.
        float yawRad = attacker.getYRot() * (float) (Math.PI / 180.0);
        double dirX = -Mth.sin(yawRad);
        double dirZ = Mth.cos(yawRad);

        double resistance = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        double resistanceFactor = Math.max(MIN_RESISTANCE_FACTOR, 1.0 - resistance);
        double effectivePower = KNOCKBACK_POWER * resistanceFactor;

        Vec3 current = target.getDeltaMovement();
        double vx = dirX * effectivePower;
        double vz = dirZ * effectivePower;
        double vy = target.onGround()
                ? Math.max(current.y * 0.5, UPWARD_LIFT)
                : Math.max(current.y, UPWARD_LIFT * 0.7);

        target.setDeltaMovement(vx, vy, vz);
        target.needsSync = true;
        if (target instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(target));
        }

        spawnHitFeedback(level, target);
    }

    private static void spawnHitFeedback(ServerLevel level, LivingEntity target) {
        double cx = target.getX();
        double cy = target.getY(0.5);
        double cz = target.getZ();

        level.sendParticles(ParticleTypes.GUST, cx, cy, cz, 2, 0.25, 0.2, 0.25, 0.05);
        level.sendParticles(
                ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, LEAF_COLOR_ARGB),
                cx, cy, cz,
                14, 0.4, 0.35, 0.4, 0.15
        );

        level.playSound(null, target, SoundEvents.WIND_CHARGE_BURST, SoundSource.PLAYERS, 0.7F, 1.35F);
        level.playSound(null, target, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6F, 1.25F);
    }
}
