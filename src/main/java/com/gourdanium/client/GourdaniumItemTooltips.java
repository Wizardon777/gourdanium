package com.gourdanium.client;

import com.gourdanium.Gourdanium;
import com.gourdanium.GourdaniumConfig;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import com.gourdanium.item.ElementalAxeItem;
import com.gourdanium.item.ElementalHoeItem;
import com.gourdanium.item.ElementalPickaxeItem;
import com.gourdanium.item.ElementalShovelItem;
import com.gourdanium.item.ElementalSwordItem;
import com.gourdanium.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Locale;

@EventBusSubscriber(modid = Gourdanium.MOD_ID, value = Dist.CLIENT)
public class GourdaniumItemTooltips {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();
        List<Component> tip = event.getToolTip();
        boolean shift = event.getFlags().hasShiftDown();

        // 1. Machines
        if (stack.is(ModItems.CHAOS_BOW.get())) {
            tip.add(Component.literal("3x draw speed & 3x power with auto-fire and built-in Chaos Infinity").withStyle(ChatFormatting.LIGHT_PURPLE));
            tip.add(Component.literal("• Hold Right-Click to rapidly auto-fire infused Chaos Arrows").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (stack.is(ModItems.GOURDIAN_STAFF.get())) {
            tip.add(Component.literal("Channels The Gourdian's fiery wrath").withStyle(ChatFormatting.DARK_PURPLE));
            tip.add(Component.literal("• Right-Click: Launch an explosive Fireball").withStyle(ChatFormatting.GRAY));
            tip.add(Component.literal("• Sneak + Right-Click: Call down a Lightning & Flame meteor strike at your cursor").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (stack.is(ModItems.PUMPKIN_BIO_GENERATOR_ITEM.get())) {
            tip.add(Component.literal("Generates Forge Energy (FE) from organic & gourd fuels").withStyle(ChatFormatting.GRAY));
            if (shift) {
                tip.add(stat("Output Multiplier", String.format(Locale.ROOT, "%.2fx", GourdaniumConfig.BIO_GEN_OUTPUT_MULTIPLIER.get()), ChatFormatting.GOLD));
                tip.add(stat("Burn Duration", String.format(Locale.ROOT, "%.2fx", GourdaniumConfig.BIO_GEN_BURN_TIME_MULTIPLIER.get()), ChatFormatting.YELLOW));
                tip.add(Component.literal("• Auto-pushes FE to adjacent blocks").withStyle(ChatFormatting.DARK_GRAY));
            } else {
                addShiftHint(tip);
            }
            return;
        }

        if (stack.is(ModItems.PUMPKIN_DNA_SMASHER_ITEM.get())) {
            tip.add(Component.literal("Infuses Elemental Essence into Pumpkin Seeds using Water, XP & FE").withStyle(ChatFormatting.GRAY));
            if (shift) {
                tip.add(stat("Water / Craft", GourdaniumConfig.DNA_SMASHER_WATER_COST.get() + " mB", ChatFormatting.AQUA));
                tip.add(stat("Energy Multiplier", String.format(Locale.ROOT, "%.2fx", GourdaniumConfig.DNA_SMASHER_ENERGY_MULTIPLIER.get()), ChatFormatting.RED));
                tip.add(stat("XP Multiplier", String.format(Locale.ROOT, "%.2fx", GourdaniumConfig.DNA_SMASHER_XP_MULTIPLIER.get()), ChatFormatting.GREEN));
            } else {
                addShiftHint(tip);
            }
            return;
        }

        if (stack.is(ModItems.PUMPKIN_HARVESTER_ITEM.get())) {
            tip.add(Component.literal("Automatically harvests mature Ore Pumpkins in a 7x7 area ahead").withStyle(ChatFormatting.GRAY));
            if (shift) {
                tip.add(stat("Energy / Harvest", GourdaniumConfig.HARVESTER_FE_PER_HARVEST.get() + " FE", ChatFormatting.RED));
                tip.add(stat("Requirement", "Pickaxe in tool slot", ChatFormatting.YELLOW));
                tip.add(Component.literal("• Auto-ejects harvested ores into inventories above").withStyle(ChatFormatting.DARK_GRAY));
            } else {
                addShiftHint(tip);
            }
            return;
        }

        // 2. Growth Accelerators (T1, T2, T3)
        int accelTier = 0;
        if (stack.is(ModItems.GROWTH_ACCELERATOR_T1_ITEM.get())) accelTier = 1;
        else if (stack.is(ModItems.GROWTH_ACCELERATOR_T2_ITEM.get())) accelTier = 2;
        else if (stack.is(ModItems.GROWTH_ACCELERATOR_T3_ITEM.get())) accelTier = 3;
        if (accelTier > 0) {
            tip.add(Component.literal("Pulses nearby crops & ore stems with accelerated growth ticks").withStyle(ChatFormatting.GRAY));
            if (shift) {
                int fe = switch (accelTier) {
                    case 2 -> GourdaniumConfig.ACCELERATOR_T2_FE_PER_TICK.get();
                    case 3 -> GourdaniumConfig.ACCELERATOR_T3_FE_PER_TICK.get();
                    default -> GourdaniumConfig.ACCELERATOR_T1_FE_PER_TICK.get();
                };
                int bonus = switch (accelTier) {
                    case 2 -> GourdaniumConfig.ACCELERATOR_T2_BONUS_TICKS.get();
                    case 3 -> GourdaniumConfig.ACCELERATOR_T3_BONUS_TICKS.get();
                    default -> GourdaniumConfig.ACCELERATOR_T1_BONUS_TICKS.get();
                };
                String range = switch (accelTier) {
                    case 2 -> "5x3x5";
                    case 3 -> "7x5x7";
                    default -> "3x3x3";
                };
                tip.add(stat("Power Drain", String.format(Locale.ROOT, "%,d FE/t", fe), ChatFormatting.RED));
                tip.add(stat("Growth Pulse", "+" + bonus + " random ticks / cycle", ChatFormatting.GREEN));
                tip.add(stat("Area of Effect", range, ChatFormatting.AQUA));
            } else {
                addShiftHint(tip);
            }
            return;
        }

        // 2b. Gourdian Heart Boss Relic
        if (stack.is(ModItems.GOURDIAN_HEART.get())) {
            tip.add(Component.literal("Pulsating core ripped from The Gourdian").withStyle(ChatFormatting.DARK_PURPLE));
            tip.add(Component.literal("Combine in an Anvil with any Tool, Weapon, or Armor").withStyle(ChatFormatting.GOLD));
            tip.add(Component.literal("• Forges the item permanently Unbreakable (15 XP Levels)").withStyle(ChatFormatting.GREEN));
            return;
        }

        // 2c. Gourdian Amulet & Chaos Ring
        if (stack.is(ModItems.GOURDIAN_AMULET.get())) {
            tip.add(Component.literal("Grants +10 Extra Hearts (+20 Max Health)").withStyle(ChatFormatting.RED));
            tip.add(Component.literal("• Active while in your Inventory or Necklace Curio slot").withStyle(ChatFormatting.GOLD));
            return;
        }
        if (stack.is(ModItems.SANCTUM_COMPASS.get())) {
            event.getToolTip().add(Component.literal("• Right-click to attune to the nearest Gourdian Sanctum").withStyle(ChatFormatting.GOLD));
            LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
            if (tracker != null && tracker.target().isPresent()) {
                var pos = tracker.target().get().pos();
                event.getToolTip().add(Component.literal("• Locked: X " + pos.getX() + ", Z " + pos.getZ()).withStyle(ChatFormatting.LIGHT_PURPLE));
            } else {
                event.getToolTip().add(Component.literal("• Unattuned — use in the Overworld to search").withStyle(ChatFormatting.GRAY));
            }
        }
        if (stack.is(ModItems.CHAOS_RING.get())) {
            tip.add(Component.literal("Grants Creative Flight").withStyle(ChatFormatting.LIGHT_PURPLE));
            tip.add(Component.literal("• Active while in inventory or equipped in a Ring Curio slot").withStyle(ChatFormatting.AQUA));
            return;
        }

        // 3. Chaos Armor Set
        if (stack.is(ModItems.CHAOS_CHESTPLATE.get()) || stack.is(ModItems.CHAOS_LEGGINGS.get()) || stack.is(ModItems.CHAOS_BOOTS.get())) {
            tip.add(Component.literal("Forged from Chaotic Gourd Essence").withStyle(ChatFormatting.LIGHT_PURPLE));
            if (shift) {
                double hp = GourdaniumConfig.CHAOS_SET_BONUS_HEALTH.get();
                tip.add(stat("Full Chaos Set Bonus", String.format(Locale.ROOT, "+%.0f Max Health", hp), ChatFormatting.LIGHT_PURPLE));
                tip.add(Component.literal("• Pair with Chaos Pumpkin Mask for full set resonance").withStyle(ChatFormatting.DARK_GRAY));
            } else {
                addShiftHint(tip);
            }
            return;
        }

        // 4. Ore Pumpkin Seeds
        for (OreCropType crop : OreCropType.values()) {
            var deferred = ModItems.ORE_PUMPKIN_SEEDS.get(crop);
            if (deferred != null && stack.is(deferred.get())) {
                tip.add(Component.literal("Grows: ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(crop.getOreBlock().getName().copy().withStyle(Style.EMPTY.withColor(crop.getColor()))));
                if (crop.requiresGrowthCatalyst()) {
                    tip.add(Component.literal("★ Requires Growth Catalyst beneath Farmland").withStyle(ChatFormatting.LIGHT_PURPLE));
                }
                if (shift) {
                    tip.add(stat("Base DNA Cost", crop.getXpLevels() + " XP Levels", ChatFormatting.GREEN));
                    tip.add(Component.literal("• Leave an empty dirt/grass block beside the mature stem").withStyle(ChatFormatting.DARK_GRAY));
                } else {
                    addShiftHint(tip);
                }
                return;
            }
        }

        // 5. Elemental Masks & 3x3 Tools
        for (ElementType el : ElementType.values()) {
            var maskItem = ModItems.ELEMENTAL_MASK_ITEMS.get(el);
            if (maskItem != null && stack.is(maskItem.get())) {
                tip.add(Component.literal("Channeling: ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(el.getDisplayName()).withStyle(ChatFormatting.AQUA)));
                if (el == ElementType.CHAOS) {
                    tip.add(Component.literal("• Completes the Chaos Armor Set Bonus").withStyle(ChatFormatting.LIGHT_PURPLE));
                }
                return;
            }
        }

        if (item instanceof ElementalPickaxeItem || item instanceof ElementalAxeItem || item instanceof ElementalShovelItem || item instanceof ElementalHoeItem) {
            if (stack.is(ModItems.ELEMENTAL_PICKAXES.get(ElementType.DEATH).get())
                    || stack.is(ModItems.ELEMENTAL_PICKAXES.get(ElementType.CHAOS).get())
                    || stack.is(ModItems.ELEMENTAL_AXES.get(ElementType.DEATH).get())
                    || stack.is(ModItems.ELEMENTAL_AXES.get(ElementType.CHAOS).get())
                    || stack.is(ModItems.ELEMENTAL_SHOVELS.get(ElementType.DEATH).get())
                    || stack.is(ModItems.ELEMENTAL_SHOVELS.get(ElementType.CHAOS).get())) {
                tip.add(Component.literal("Crouch while mining for 3x3 Area Excavation").withStyle(ChatFormatting.DARK_PURPLE));
            }
        }
    }

    private static Component stat(String label, String value, ChatFormatting color) {
        return Component.literal("  " + label + ": ")
                .withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.literal(value).withStyle(color));
    }

    private static void addShiftHint(List<Component> tip) {
        tip.add(Component.literal("Hold ")
                .withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.literal("[Shift]").withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(" for machine & crop specs").withStyle(ChatFormatting.DARK_GRAY)));
    }
}
