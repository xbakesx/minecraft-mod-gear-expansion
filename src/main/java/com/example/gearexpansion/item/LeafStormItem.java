package com.example.gearexpansion.item;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class LeafStormItem extends Item {
    /** Matches iron axe attack damage bonus (6.0 baseline + 2.0 ToolMaterial.IRON = 8.0, 9.0 total with player base). */
    public static final float ATTACK_DAMAGE_BASELINE = 6.0F;

    /** Slightly slower than an iron axe (-3.1F -> 0.9 attacks/s; -3.3F -> 0.7 attacks/s). */
    public static final float ATTACK_SPEED_BASELINE = -3.3F;

    /** Small left-click nudge (~0.5 blocks of knockback). */
    private static final double LEFT_CLICK_KNOCKBACK_POWER = 0.22;

    /** Right-click spin cooldown (5 seconds). */
    public static final int SPIN_COOLDOWN_TICKS = 100;

    /** Duration of the first-person spin animation at the start of the cooldown. */
    public static final int SPIN_ANIMATION_TICKS = 10;

    public static final double SPIN_RADIUS = 3.5;
    public static final float SPIN_DAMAGE_MULTIPLIER = 2.0F;

    /** Vanilla Knockback enchantment adds +1.0 per level and divides by 2.0 (Knockback 5 -> power 2.5). */
    public static final double SPIN_KNOCKBACK_LEVEL = 5.0;
    public static final double SPIN_KNOCKBACK_POWER = SPIN_KNOCKBACK_LEVEL / 2.0;

    private static final double MIN_RESISTANCE_FACTOR = 0.25;
    private static final double SPIN_UPWARD_LIFT = 0.42;
    private static final int LEAF_COLOR_ARGB = 0xFF5E8A2E;

    public LeafStormItem(Properties properties) {
        super(properties);
    }

    @Override
    public float getAttackDamageBonus(Entity victim, float damage, DamageSource damageSource) {
        return LeafBiomeBonus.computeBonusDamage(victim, damage, damageSource);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel)) {
            return;
        }

        double resistance = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        double power = LEFT_CLICK_KNOCKBACK_POWER * Math.max(0.0, 1.0 - resistance);
        if (power <= 0.0) {
            return;
        }

        float yawRad = attacker.getYRot() * (float) (Math.PI / 180.0);
        double dirX = -Mth.sin(yawRad);
        double dirZ = Mth.cos(yawRad);

        Vec3 current = target.getDeltaMovement();
        target.setDeltaMovement(current.x + dirX * power, current.y, current.z + dirZ * power);
        target.needsSync = true;
        if (target instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(target));
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        // Two-handed main-hand weapon; block off-hand usage.
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.FAIL;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        player.getCooldowns().addCooldown(stack, SPIN_COOLDOWN_TICKS);

        if (level instanceof ServerLevel serverLevel) {
            performSpinAttack(serverLevel, player, stack, hand);
        }

        return InteractionResult.SUCCESS;
    }

    private void performSpinAttack(ServerLevel level, Player player, ItemStack stack, InteractionHand hand) {
        DamageSource damageSource = level.damageSources().playerAttack(player);
        float baseAttackDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float biomeMultiplier = LeafBiomeBonus.isInForestBiome(player) ? LeafBiomeBonus.FOREST_DAMAGE_MULTIPLIER : 1.0F;

        AABB sweepBox = player.getBoundingBox().inflate(SPIN_RADIUS, 1.0, SPIN_RADIUS);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, sweepBox);

        double px = player.getX();
        double pz = player.getZ();
        double maxDistSq = SPIN_RADIUS * SPIN_RADIUS;

        for (LivingEntity target : targets) {
            if (target == player
                    || player.isAlliedTo(target)
                    || (target instanceof ArmorStand armorStand && armorStand.isMarker())
                    || (target instanceof Player targetPlayer && (targetPlayer.isCreative() || targetPlayer.isSpectator()))) {
                continue;
            }

            double dx = target.getX() - px;
            double dz = target.getZ() - pz;
            double distSq = dx * dx + dz * dz;
            if (distSq > maxDistSq) {
                continue;
            }

            float targetDamage = EnchantmentHelper.modifyDamage(level, stack, target, damageSource, baseAttackDamage);
            targetDamage *= SPIN_DAMAGE_MULTIPLIER * biomeMultiplier;

            if (target.hurtServer(level, damageSource, targetDamage)) {
                applyRadialKnockback(player, target, dx, dz, distSq);
                EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
            }
        }

        stack.hurtAndBreak(2, player, hand.asEquipmentSlot());
        spawnSpinEffects(level, player);
    }

    private static void applyRadialKnockback(Player player, LivingEntity target, double dx, double dz, double distSq) {
        double dirX;
        double dirZ;
        if (distSq < 1.0E-5) {
            float yawRad = player.getYRot() * (float) (Math.PI / 180.0);
            dirX = -Mth.sin(yawRad);
            dirZ = Mth.cos(yawRad);
        } else {
            double invDist = 1.0 / Math.sqrt(distSq);
            dirX = dx * invDist;
            dirZ = dz * invDist;
        }

        double resistance = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        double resistanceFactor = Math.max(MIN_RESISTANCE_FACTOR, 1.0 - resistance);
        double effectivePower = SPIN_KNOCKBACK_POWER * resistanceFactor;

        Vec3 current = target.getDeltaMovement();
        double vy = target.onGround()
                ? Math.max(current.y * 0.5, SPIN_UPWARD_LIFT)
                : Math.max(current.y, SPIN_UPWARD_LIFT * 0.7);

        target.setDeltaMovement(dirX * effectivePower, vy, dirZ * effectivePower);
        target.needsSync = true;
        if (target instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(target));
        }
    }

    private static void spawnSpinEffects(ServerLevel level, Player player) {
        double cx = player.getX();
        double cy = player.getY(0.5);
        double cz = player.getZ();

        int points = 8;
        for (int i = 0; i < points; i++) {
            double angle = (2.0 * Math.PI * i) / points;
            double ox = Math.cos(angle);
            double oz = Math.sin(angle);
            double rx = cx + ox * 2.1;
            double rz = cz + oz * 2.1;
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, rx, cy, rz, 0, ox, 0.0, oz, 0.0);
            level.sendParticles(
                    ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, LEAF_COLOR_ARGB),
                    cx + ox * 2.4, cy, cz + oz * 2.4,
                    4, 0.25, 0.2, 0.25, 0.1
            );
        }

        level.sendParticles(ParticleTypes.GUST, cx, cy, cz, 3, 0.6, 0.2, 0.6, 0.08);
        level.playSound(null, player, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.85F);
        level.playSound(null, player, SoundEvents.WIND_CHARGE_BURST, SoundSource.PLAYERS, 0.9F, 1.15F);
    }
}
