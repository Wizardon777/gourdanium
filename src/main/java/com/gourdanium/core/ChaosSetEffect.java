package com.gourdanium.core;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import com.gourdanium.registry.ModItems;

public enum ChaosSetEffect {
    RESISTANCE("Resistance I", MobEffects.RESISTANCE, 0),
    HASTE("Haste I", MobEffects.HASTE, 0),
    WATER_BREATHING("Water Breathing", MobEffects.WATER_BREATHING, 0),
    DOLPHINS_GRACE("Dolphin's Grace", MobEffects.DOLPHINS_GRACE, 0),
    FIRE_RESISTANCE("Fire Resistance", MobEffects.FIRE_RESISTANCE, 0),
    SLOW_FALLING("Slow Falling", MobEffects.SLOW_FALLING, 0),
    JUMP_BOOST("Jump Boost II", MobEffects.JUMP_BOOST, 1),
    NIGHT_VISION("Night Vision", MobEffects.NIGHT_VISION, 0),
    INVISIBILITY("Invisibility", MobEffects.INVISIBILITY, 0),
    SPEED("Speed I", MobEffects.SPEED, 0),
    REGENERATION("Regeneration I", MobEffects.REGENERATION, 0),
    SATURATION("Saturation", MobEffects.SATURATION, 0),
    STRENGTH("Strength I", MobEffects.STRENGTH, 0),
    WITHER_IMMUNITY("Wither Immunity", null, 0);

    public static final int ALL_MASK = (1 << values().length) - 1;
    public static final String NBT_KEY = "gourdanium_chaos_effect_mask";

    private final String displayName;
    private final Holder<MobEffect> effect;
    private final int amplifier;

    ChaosSetEffect(String displayName, Holder<MobEffect> effect, int amplifier) {
        this.displayName = displayName;
        this.effect = effect;
        this.amplifier = amplifier;
    }

    public String getDisplayName() { return displayName; }
    public Holder<MobEffect> getEffect() { return effect; }
    public int getAmplifier() { return amplifier; }
    public int bit() { return 1 << ordinal(); }

    public static int getMask(Player player) {
        return player.getPersistentData().getIntOr(NBT_KEY, ALL_MASK);
    }

    public static void setMask(Player player, int mask) {
        player.getPersistentData().putInt(NBT_KEY, mask & ALL_MASK);
    }

    public static boolean isEnabled(int mask, ChaosSetEffect eff) {
        return (mask & eff.bit()) != 0;
    }

    public static boolean isWearingFullChaosSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ELEMENTAL_MASK_ITEMS.get(ElementType.CHAOS).get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CHAOS_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.CHAOS_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.CHAOS_BOOTS.get());
    }
}
