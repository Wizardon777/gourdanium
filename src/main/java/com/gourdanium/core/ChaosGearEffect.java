package com.gourdanium.core;

import com.gourdanium.item.*;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ChaosGearEffect {
    public static final String TOOL_NBT_KEY = "gourdanium_chaos_tool_mask";
    public static final String SWORD_NBT_KEY = "gourdanium_chaos_sword_mask";

    public enum ToolEffect {
        HASTE("Haste II", MobEffects.HASTE),
        FIRE_RESISTANCE("Fire Resistance", MobEffects.FIRE_RESISTANCE),
        NIGHT_VISION("Night Vision", MobEffects.NIGHT_VISION),
        SPEED("Speed I", MobEffects.SPEED),
        AREA_MINING("3x3 Area Mining", null),
        AUTO_SMELT("Auto-Smelt Drops", null),
        MAGNET_DROPS("Magnetic Pickup", null),
        XP_BOTTLES("XP Bottle Drops", null),
        FEED_REPLANT("Feed & Auto-Replant", null);

        public static final int ALL_MASK = (1 << values().length) - 1;
        private final String displayName;
        private final Holder<MobEffect> heldEffect;

        ToolEffect(String displayName, Holder<MobEffect> heldEffect) {
            this.displayName = displayName;
            this.heldEffect = heldEffect;
        }

        public String getDisplayName() { return displayName; }
        public Holder<MobEffect> getHeldEffect() { return heldEffect; }
        public int bit() { return 1 << ordinal(); }
    }

    public enum SwordEffect {
        EARTH("Earth (Slow & Weak)", ElementType.EARTH),
        WATER("Water (Fatigue & Douse)", ElementType.WATER),
        FIRE("Fire (6s Ignite)", ElementType.FIRE),
        AIR("Air (Wind Knockup)", ElementType.AIR),
        LIGHT("Light (Glow & Smite)", ElementType.LIGHT),
        DARK("Dark (Blind & Speed)", ElementType.DARK),
        LIFE("Life (Heal & Regen)", ElementType.LIFE),
        DEATH("Death (Wither & Poison)", ElementType.DEATH);

        public static final int ALL_MASK = (1 << values().length) - 1;
        private final String displayName;
        private final ElementType element;

        SwordEffect(String displayName, ElementType element) {
            this.displayName = displayName;
            this.element = element;
        }

        public String getDisplayName() { return displayName; }
        public ElementType getElement() { return element; }
        public int bit() { return 1 << ordinal(); }
    }

    public enum HeldChaosGear { NONE, TOOL, SWORD }

    private ChaosGearEffect() {}

    public static HeldChaosGear detectHeld(Player player) {
        HeldChaosGear main = classify(player.getMainHandItem());
        return main != HeldChaosGear.NONE ? main : classify(player.getOffhandItem());
    }

    public static HeldChaosGear classify(ItemStack stack) {
        if (stack.isEmpty()) return HeldChaosGear.NONE;
        Item item = stack.getItem();
        if (item instanceof ElementalSwordItem s && s.getElement() == ElementType.CHAOS) return HeldChaosGear.SWORD;
        if (item instanceof ElementalPickaxeItem p && p.getElement() == ElementType.CHAOS) return HeldChaosGear.TOOL;
        if (item instanceof ElementalAxeItem a && a.getElement() == ElementType.CHAOS) return HeldChaosGear.TOOL;
        if (item instanceof ElementalShovelItem sh && sh.getElement() == ElementType.CHAOS) return HeldChaosGear.TOOL;
        if (item instanceof ElementalHoeItem h && h.getElement() == ElementType.CHAOS) return HeldChaosGear.TOOL;
        return HeldChaosGear.NONE;
    }

    public static int getToolMask(Player player) {
        return player.getPersistentData().getIntOr(TOOL_NBT_KEY, ToolEffect.ALL_MASK) & ToolEffect.ALL_MASK;
    }

    public static void setToolMask(Player player, int mask) {
        player.getPersistentData().putInt(TOOL_NBT_KEY, mask & ToolEffect.ALL_MASK);
    }

    public static boolean isToolEnabled(Player player, ToolEffect eff) {
        return (getToolMask(player) & eff.bit()) != 0;
    }

    public static int getSwordMask(Player player) {
        return player.getPersistentData().getIntOr(SWORD_NBT_KEY, SwordEffect.ALL_MASK) & SwordEffect.ALL_MASK;
    }

    public static void setSwordMask(Player player, int mask) {
        player.getPersistentData().putInt(SWORD_NBT_KEY, mask & SwordEffect.ALL_MASK);
    }

    public static boolean isSwordEnabled(Player player, SwordEffect eff) {
        return (getSwordMask(player) & eff.bit()) != 0;
    }
}
