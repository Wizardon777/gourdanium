package com.gourdanium.entity;

import com.gourdanium.core.ElementType;
import com.gourdanium.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ElementalArrowEntity extends Arrow {
    private final ElementType element;

    public ElementalArrowEntity(Level level, LivingEntity shooter, ItemStack pickupStack, ItemStack weapon, ElementType element) {
        super(level, shooter, pickupStack, weapon);
        this.element = element;
        applyBaseElementStats();
    }

    public ElementalArrowEntity(Level level, double x, double y, double z, ItemStack pickupStack, ItemStack weapon, ElementType element) {
        super(level, x, y, z, pickupStack, weapon);
        this.element = element;
        applyBaseElementStats();
    }

    private void applyBaseElementStats() {
        if (this.element == null) return;
        switch (this.element) {
            case FIRE -> { this.igniteForSeconds(100); this.setBaseDamage(3.5); }
            case AIR -> this.setBaseDamage(3.0);
            case EARTH -> this.setBaseDamage(4.5);
            case LIGHT -> this.setBaseDamage(4.0);
            case DARK -> this.setBaseDamage(4.0);
            case DEATH -> this.setBaseDamage(5.0);
            case CHAOS -> { this.igniteForSeconds(100); this.setBaseDamage(6.5); }
            default -> {}
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        if (this.element == null) return;
        switch (this.element) {
            case EARTH -> {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
                Vec3 push = this.getDeltaMovement().normalize().scale(0.8).add(0, 0.3, 0);
                target.setDeltaMovement(target.getDeltaMovement().add(push));
                target.hurtMarked = true;
            }
            case WATER -> {
                target.clearFire();
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
            }
            case FIRE -> target.igniteForSeconds(6);
            case AIR -> {
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 1));
                target.setDeltaMovement(target.getDeltaMovement().add(0, 0.55, 0));
                target.hurtMarked = true;
            }
            case LIGHT -> {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                if (target.level() instanceof ServerLevel sl && sl.canSeeSky(target.blockPosition())) {
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl, EntitySpawnReason.TRIGGERED);
                    if (bolt != null) {
                        BlockPos bp = target.blockPosition();
                        bolt.setPos(bp.getX() + 0.5, bp.getY(), bp.getZ() + 0.5);
                        sl.addFreshEntity(bolt);
                    }
                }
            }
            case DARK -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
            }
            case LIFE -> {
                if (this.getOwner() instanceof LivingEntity shooter) {
                    shooter.heal(4.0f);
                    shooter.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1));
                }
            }
            case DEATH -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                if (target.level() instanceof ServerLevel sl) {
                    target.hurtServer(sl, this.damageSources().wither(), 4.0f);
                }
            }
            case CHAOS -> {
                target.igniteForSeconds(6);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
                if (target.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.PORTAL, target.getX(), target.getY() + 1.0, target.getZ(), 20, 0.4, 0.5, 0.4, 0.1);
                }
            }
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        if (this.element != null && ModItems.ELEMENTAL_ARROWS.containsKey(this.element)) {
            return new ItemStack(ModItems.ELEMENTAL_ARROWS.get(this.element).get());
        }
        return new ItemStack(Items.ARROW);
    }
}
