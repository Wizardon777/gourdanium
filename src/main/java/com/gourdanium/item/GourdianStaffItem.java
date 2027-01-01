package com.gourdanium.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GourdianStaffItem extends Item {
    public GourdianStaffItem(Properties props) {
        super(props
                .stacksTo(1)
                .rarity(Rarity.EPIC)
                .fireResistant()
                .enchantable(22)
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                .component(DataComponents.WEAPON, new Weapon(1))
                .component(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 11.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .build()));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            if (player.isShiftKeyDown()) {
                // Sneak + Right-Click: Meteor & Lightning Strike at where you're aiming (up to 28 blocks)
                Vec3 eye = player.getEyePosition();
                Vec3 look = player.getLookAngle();
                Vec3 end = eye.add(look.scale(28.0));
                HitResult hit = sl.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                Vec3 targetPos = hit.getLocation();

                sl.sendParticles(ParticleTypes.FLAME, targetPos.x, targetPos.y + 0.5, targetPos.z, 55, 2.5, 0.5, 2.5, 0.12);
                sl.sendParticles(ParticleTypes.WITCH, targetPos.x, targetPos.y + 0.8, targetPos.z, 40, 2.5, 0.8, 2.5, 0.15);
                sl.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.8F);

                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.setPos(targetPos.x, targetPos.y, targetPos.z);
                    sl.addFreshEntity(bolt);
                }

                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(targetPos.x - 4.5, targetPos.y - 2.0, targetPos.z - 4.5, targetPos.x + 4.5, targetPos.y + 4.0, targetPos.z + 4.5),
                        x -> x != player && !(x instanceof Player) && !(x instanceof TamableAnimal t && t.isTame()))) {
                    e.hurtServer(sl, player.damageSources().indirectMagic(player, player), 20.0F);
                    e.igniteForSeconds(6);
                }
                player.getCooldowns().addCooldown(stack, 80); // 4s cooldown
            } else {
                // Right-Click: Launches a real explosive Ghast-style Fireball
                Vec3 look = player.getLookAngle();
                Vec3 spawn = player.getEyePosition().add(look.scale(1.2));
                LargeFireball fireball = new LargeFireball(sl, player, look.scale(1.8), 1);
                fireball.setPos(spawn.x, spawn.y, spawn.z);
                sl.addFreshEntity(fireball);
                sl.sendParticles(ParticleTypes.FLAME, spawn.x, spawn.y, spawn.z, 12, 0.15, 0.15, 0.15, 0.04);
                sl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.getCooldowns().addCooldown(stack, 14);
            }
        }
        player.swing(hand, true);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
