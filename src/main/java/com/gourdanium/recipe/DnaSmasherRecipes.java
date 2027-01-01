package com.gourdanium.recipe;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import com.gourdanium.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.*;

public class DnaSmasherRecipes {
    public record SmasherRecipe(OreCropType cropType, List<ItemStack> validInputs, int inputCount, List<Item> requiredSeeds, int seedCount, int waterMbCost, int rfCost, int xpLevels, int xpPointsCost, ItemStack output) {}

    public static List<Item> getInputsFor(OreCropType crop) {
        return switch (crop) {
            case EARTH -> List.of(Items.DIRT);
            case WATER -> List.of(Items.WATER_BUCKET);
            case FIRE -> List.of(Items.LAVA_BUCKET);
            case AIR -> List.of(Items.FEATHER);
            case LIGHT -> List.of(Items.GLOWSTONE_DUST);
            case DARK -> List.of(Items.OBSIDIAN);
            case LIFE -> List.of(Items.BEEF, Items.PORKCHOP, Items.CHICKEN, Items.MUTTON, Items.RABBIT, Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH);
            case DEATH -> List.of(Items.ROTTEN_FLESH, Items.BONE);
            case CHAOS -> List.of(Items.NETHER_STAR);
            case COLORFUL -> {
                Set<Item> dyes = new LinkedHashSet<>();
                TagKey<Item> dyeTag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "dyes"));
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(dyeTag)) dyes.add(holder.value());
                if (dyes.isEmpty()) dyes.addAll(List.of(Items.WHITE_DYE, Items.ORANGE_DYE, Items.MAGENTA_DYE, Items.LIGHT_BLUE_DYE, Items.YELLOW_DYE, Items.LIME_DYE, Items.PINK_DYE, Items.GRAY_DYE, Items.LIGHT_GRAY_DYE, Items.CYAN_DYE, Items.PURPLE_DYE, Items.BLUE_DYE, Items.BROWN_DYE, Items.GREEN_DYE, Items.RED_DYE, Items.BLACK_DYE));
                dyes.remove(Items.AIR);
                yield new ArrayList<>(dyes);
            }
            case COAL -> List.of(Items.COAL_ORE, Items.DEEPSLATE_COAL_ORE);
            case COPPER -> List.of(Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE);
            case IRON -> List.of(Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE);
            case GOLD -> List.of(Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE, Items.NETHER_GOLD_ORE);
            case REDSTONE -> List.of(Items.REDSTONE_ORE, Items.DEEPSLATE_REDSTONE_ORE);
            case LAPIS -> List.of(Items.LAPIS_ORE, Items.DEEPSLATE_LAPIS_ORE);
            case DIAMOND -> List.of(Items.DIAMOND_ORE, Items.DEEPSLATE_DIAMOND_ORE);
            case EMERALD -> List.of(Items.EMERALD_ORE, Items.DEEPSLATE_EMERALD_ORE);
            case IRONWOOD -> List.of(BuiltInRegistries.ITEM.getOptional(Identifier.parse("twilightforest:raw_ironwood")).orElse(Items.AIR), crop.getOreBlock().asItem());
case KNIGHTMETAL -> List.of(BuiltInRegistries.ITEM.getOptional(Identifier.parse("twilightforest:knightmetal_ingot")).orElse(Items.AIR), crop.getOreBlock().asItem());
case FIERY -> List.of(BuiltInRegistries.ITEM.getOptional(Identifier.parse("twilightforest:fiery_ingot")).orElse(Items.AIR), crop.getOreBlock().asItem());
case COMPRESSED_IRON -> List.of(BuiltInRegistries.ITEM.getOptional(Identifier.parse("pneumaticcraft:ingot_iron_compressed")).orElse(Items.AIR), crop.getOreBlock().asItem());
case SOURCE_GEM -> List.of(BuiltInRegistries.ITEM.getOptional(Identifier.parse("ars_nouveau:source_gem")).orElse(Items.AIR), crop.getOreBlock().asItem());
case PULSATING_CRYSTAL -> List.of(BuiltInRegistries.ITEM.getOptional(Identifier.parse("enderio:pulsating_crystal")).orElse(Items.AIR), crop.getOreBlock().asItem());
case VIBRANT_CRYSTAL -> List.of(BuiltInRegistries.ITEM.getOptional(Identifier.parse("enderio:vibrant_crystal")).orElse(Items.AIR), crop.getOreBlock().asItem());
case VIBRANIUM, IMMERSIVE_VIBRANIUM -> List.of(crop.getOreBlock().asItem());
            default -> {
                Set<Item> items = new LinkedHashSet<>();
                items.add(crop.getOreBlock().asItem());
                TagKey<Item> oreTag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ores/" + crop.getId()));
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(oreTag)) items.add(holder.value());
                items.remove(Items.AIR);
                yield new ArrayList<>(items);
            }
        };
    }

    public static int getInputCountFor(OreCropType crop) { if (crop == OreCropType.COLORFUL) return 64; return (crop == OreCropType.WATER || crop == OreCropType.FIRE || crop == OreCropType.CHAOS) ? 1 : 8; }

    public static List<Item> getRequiredSeedsFor(OreCropType crop) {
        return switch (crop) {
            case LIGHT, DARK, LIFE, DEATH -> List.of(
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.EARTH).get(),
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.WATER).get(),
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.FIRE).get(),
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.AIR).get()
            );
            case CHAOS -> List.of(
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.LIGHT).get(),
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.DARK).get(),
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.LIFE).get(),
                    ModItems.ORE_PUMPKIN_SEEDS.get(OreCropType.DEATH).get()
            );
            default -> List.of(Items.PUMPKIN_SEEDS);
        };
    }

    public static Item getRequiredSeedFor(OreCropType crop) { return getRequiredSeedsFor(crop).getFirst(); }

    public static List<SmasherRecipe> getAllRecipes() {
        List<SmasherRecipe> list = new ArrayList<>();
        double xpMult = GourdaniumConfig.SPEC.isLoaded() ? GourdaniumConfig.DNA_SMASHER_XP_MULTIPLIER.get() : 1.0;
        double feMult = GourdaniumConfig.SPEC.isLoaded() ? GourdaniumConfig.DNA_SMASHER_ENERGY_MULTIPLIER.get() : 1.0;
        int waterCost = GourdaniumConfig.SPEC.isLoaded() ? GourdaniumConfig.DNA_SMASHER_WATER_COST.get() : 1000;

        for (OreCropType crop : OreCropType.values()) {
            if (!crop.isEnabled()) continue;
            int levels = crop.getXpLevels(), count = getInputCountFor(crop);
            int scaledLevels = Math.max(0, (int) Math.round(levels * xpMult));
            List<ItemStack> inputs = getInputsFor(crop).stream().map(item -> new ItemStack(item, count)).toList();
            ItemStack out = new ItemStack(ModItems.ORE_PUMPKIN_SEEDS.get(crop).get());

            ElementType matchedElement = null;
            for (ElementType el : ElementType.values()) {
                if (el.getSerializedName().equals(crop.getId())) {
                    matchedElement = el;
                    break;
                }
            }

            if (matchedElement != null) {
                int synthesisLevels = scaledLevels * 2;
                list.add(new SmasherRecipe(crop, inputs, count, getRequiredSeedsFor(crop), 1, waterCost, (int) Math.round(8000 * levels * feMult), synthesisLevels, levelsToXpPoints(synthesisLevels), out));

                Item elemItem = ModItems.ELEMENTS.get(matchedElement).get();
                list.add(new SmasherRecipe(crop, List.of(new ItemStack(elemItem, 16)), 16, List.of(Items.PUMPKIN_SEEDS), 1, waterCost, (int) Math.round(4000 * levels * feMult), scaledLevels, levelsToXpPoints(scaledLevels), out.copy()));
            } else {
                list.add(new SmasherRecipe(crop, inputs, count, getRequiredSeedsFor(crop), 1, waterCost, (int) Math.round(4000 * levels * feMult), scaledLevels, levelsToXpPoints(scaledLevels), out));
            }
        }
        return list;
    }

    public static Optional<SmasherRecipe> findMatchingRecipe(ItemStack topInput, ItemStack seedStack) {
        if (topInput.isEmpty() || seedStack.getCount() < 1) return Optional.empty();
        for (SmasherRecipe recipe : getAllRecipes()) {
            boolean validSeed = recipe.requiredSeeds().stream().anyMatch(seedStack::is);
            if (validSeed && topInput.getCount() >= recipe.inputCount()) {
                for (ItemStack valid : recipe.validInputs()) if (topInput.is(valid.getItem())) return Optional.of(recipe);
            }
        }
        return Optional.empty();
    }

    public static int levelsToXpPoints(int levels) {
        if (levels <= 16) return levels * levels + 6 * levels;
        if (levels <= 31) return (int) (2.5 * levels * levels - 40.5 * levels + 360);
        return (int) (4.5 * levels * levels - 162.5 * levels + 2220);
    }
}
