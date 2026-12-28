package com.gourdanium.event;

import com.gourdanium.Gourdanium;
import com.gourdanium.block.ElementalPumpkinMaskBlock;
import com.gourdanium.block.OreStemBlock;
import com.gourdanium.item.ElementalArrowItem;
import com.gourdanium.item.ElementalAxeItem;
import com.gourdanium.item.ElementalHoeItem;
import com.gourdanium.item.ElementalPickaxeItem;
import com.gourdanium.item.ElementalShovelItem;
import com.gourdanium.item.ElementalSwordItem;
import com.gourdanium.core.ElementType;
import com.gourdanium.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Map;

@EventBusSubscriber(modid = Gourdanium.MOD_ID)
public class ElementalTooltipEvents {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();


        if (item instanceof ElementalSwordItem sword) {
            String desc = switch (sword.getElement()) {
                case EARTH -> "On Hit: Slowness II & Weakness";
                case WATER -> "On Hit: Mining Fatigue II, Slowness & Extinguish";
                case FIRE -> "On Hit: Ignites target for 6s (Fire Aspect)";
                case AIR -> "On Hit: High Knockback & Updraft";
                case LIGHT -> "On Hit: Glowing, Blindness & +4 Undead Smite";
                case DARK -> "On Hit: Darkness, Blindness & Speed Boost";
                case LIFE -> "On Hit: Lifesteal (+1 Heart) & Regeneration";
                case DEATH -> "On Hit: Wither II & Poison";
                case CHAOS -> "Unbreakable | Combines All 8 Elemental Powers";
            };
            event.getToolTip().add(Component.literal(desc).withStyle(sword.getElement() == ElementType.CHAOS ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA));
            return;
        }

        ElementType toolEl = null;
        if (item instanceof ElementalPickaxeItem p) toolEl = p.getElement();
        else if (item instanceof ElementalAxeItem a) toolEl = a.getElement();
        else if (item instanceof ElementalShovelItem s) toolEl = s.getElement();
        else if (item instanceof ElementalHoeItem h) toolEl = h.getElement();
        if (toolEl != null) {
            String desc = switch (toolEl) {
                case EARTH -> "Held Perk: Haste I";
                case WATER -> "Held Perk: Conduit Power in Water/Rain";
                case FIRE -> "Perk: Auto-Smelts Mined Drops & Fire Resistance";
                case AIR -> "Perk: Magnetic Block Drops, Speed I & Jump Boost I";
                case LIGHT -> "Held Perk: Night Vision";
                case DARK -> "Perk: Sneak Speed II & Bonus XP Drops";
                case LIFE -> "Perk: Restores Hunger on Mine & Auto-Replants Crops (Hoe)";
                case DEATH -> "Perk: Sneak to Mine 3x3 Area & Bonus XP Drops";
                case CHAOS -> "Unbreakable | Auto-Smelt, Magnetic Drops, 3x3 Sneak Mine, Auto-Replant & Buffs";
            };
            event.getToolTip().add(Component.literal(desc).withStyle(toolEl == ElementType.CHAOS ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA));
            return;
        }

        if (item instanceof ElementalArrowItem arrow) {
            String desc = switch (arrow.getElement()) {
                case EARTH -> "On Hit: Slowness II & Weakness";
                case WATER -> "On Hit: Mining Fatigue II, Slowness & Water Damage";
                case FIRE -> "On Hit: Ignites target for 8s";
                case AIR -> "On Hit: Gale Knockback & Levitation";
                case LIGHT -> "On Hit: Glowing, Blindness & +6 Undead Smite";
                case DARK -> "On Hit: Darkness, Blindness & Shooter Speed II";
                case LIFE -> "On Hit: Heals Shooter (+2 Hearts) & Regeneration II";
                case DEATH -> "On Hit: Wither II, Poison II & Wither Burst";
                case CHAOS -> "On Hit: Triggers All 8 Elemental Arrow Powers + Magic Burst";
            };
            event.getToolTip().add(Component.literal(desc).withStyle(arrow.getElement() == ElementType.CHAOS ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA));
            return;
        }

        if (item instanceof BlockItem bi && bi.getBlock() instanceof OreStemBlock stem) {
            if (stem.getOreType() == com.gourdanium.core.OreCropType.VIBRANIUM) event.getToolTip().add(Component.literal("Mod: Allthemodium").withStyle(ChatFormatting.GOLD));
            if (stem.getOreType() == com.gourdanium.core.OreCropType.IMMERSIVE_VIBRANIUM) event.getToolTip().add(Component.literal("Mod: ImmersiveOres").withStyle(ChatFormatting.GOLD));
            if (stem.getOreType().requiresGrowthCatalyst()) {
            event.getToolTip().add(Component.literal("Requires Growth Catalyst beneath farmland").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            return;
        }

        for (Map.Entry<ElementType, ?> entry : ModItems.ELEMENTS.entrySet()) {
            ElementType el = entry.getKey();
            if (ModItems.ELEMENTS.get(el).get() == item) {
                event.getToolTip().add(Component.translatable("tooltip.gourdanium.element.header").withStyle(ChatFormatting.GOLD));
                event.getToolTip().add(Component.translatable("tooltip.gourdanium." + el.getId() + "_element").withStyle(ChatFormatting.GRAY));
                return;
            }
        }

        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ElementalPumpkinMaskBlock mask) {
            ElementType el = mask.getElement();
            event.getToolTip().add(Component.translatable("tooltip.gourdanium.mask.header").withStyle(ChatFormatting.GOLD));
            event.getToolTip().add(Component.translatable("tooltip.gourdanium." + el.getId() + "_pumpkin_mask").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.gourdanium.mask.enderman").withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (item == ModItems.CHAOS_CHESTPLATE.get() || item == ModItems.CHAOS_LEGGINGS.get() || item == ModItems.CHAOS_BOOTS.get()
                || item == ModItems.ELEMENTAL_MASK_ITEMS.get(ElementType.CHAOS).get()) {
            event.getToolTip().add(Component.literal("Full Chaos Set (4/4): +10 Hearts (+20 Max Health)").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (item == ModItems.GROWTH_ACCELERATOR_T1_ITEM.get()) {
            event.getToolTip().add(Component.literal("Accelerates crops & budding blocks (3x3x3) | 160 RF/t").withStyle(ChatFormatting.GREEN));
        } else if (item == ModItems.GROWTH_ACCELERATOR_T2_ITEM.get()) {
            event.getToolTip().add(Component.literal("Accelerates crops & budding blocks 2x faster (5x3x5) | 640 RF/t").withStyle(ChatFormatting.AQUA));
        } else if (item == ModItems.GROWTH_ACCELERATOR_T3_ITEM.get()) {
            event.getToolTip().add(Component.literal("Accelerates crops & budding blocks 4x faster (7x5x7) | 2560 RF/t").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
