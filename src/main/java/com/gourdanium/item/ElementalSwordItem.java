package com.gourdanium.item;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ElementType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;

public class ElementalSwordItem extends Item {
    private final ElementType element;

    public ElementalSwordItem(ElementType element, Properties props) {
        super(applySwordProps(element, props));
        this.element = element;
    }

    public ElementType getElement() { return element; }

    private static Properties applySwordProps(ElementType el, Properties props) {
        boolean isChaos = el == ElementType.CHAOS;
        boolean isHighTier = el == ElementType.LIGHT || el == ElementType.DARK || el == ElementType.LIFE || el == ElementType.DEATH;
        double bonusDamage = isChaos ? 35.0 : (isHighTier ? 9.0 : 7.0);
        double speedMod = isChaos ? -2.2 : -2.4;

        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, bonusDamage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, speedMod, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();

        Properties p = props
                .stacksTo(1)
                .enchantable(isChaos ? 22 : (isHighTier ? 15 : 12))
                .component(DataComponents.ATTRIBUTE_MODIFIERS, modifiers)
                .component(DataComponents.WEAPON, new Weapon(1));

        if (isChaos) {
            return p.fireResistant().component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        }
        return p.durability(isHighTier ? 1650 : 350);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (GourdaniumConfig.ENABLE_SWORD_EFFECTS.get()) applyElementEffect(element, target, attacker);
        if (element != ElementType.CHAOS) {
            stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        }
    }

    private static void applyElementEffect(ElementType el, LivingEntity target, LivingEntity attacker) {
        switch (el) {
            case EARTH -> {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            }
            case WATER -> {
                target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 80, 1));
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0));
                attacker.clearFire();
            }
            case FIRE -> target.igniteForSeconds(6.0f);
            case AIR -> {
                float yaw = attacker.getYRot() * ((float) Math.PI / 180F);
                target.push(-Mth.sin(yaw) * 1.1, 0.35, Mth.cos(yaw) * 1.1);
                target.hurtMarked = true;
            }
            case LIGHT -> {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
                if (target.isInvertedHealAndHarm()) {
                    if (target.level() instanceof ServerLevel serverLevel) target.hurtServer(serverLevel, attacker.damageSources().magic(), 4.0f);
                }
            }
            case DARK -> {
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                attacker.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0));
            }
            case LIFE -> {
                attacker.heal(2.0f);
                attacker.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0));
            }
            case DEATH -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            }
            case CHAOS -> {
                Player p = attacker instanceof Player pl ? pl : null;
                for (ChaosGearEffect.SwordEffect se : ChaosGearEffect.SwordEffect.values()) {
                    if (p == null || ChaosGearEffect.isSwordEnabled(p, se)) applyElementEffect(se.getElement(), target, attacker);
                }
            }
        }
    }
}
