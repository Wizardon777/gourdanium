package com.gourdanium.compat.jei;

import com.gourdanium.Gourdanium;
import com.gourdanium.client.screen.BioGeneratorScreen;
import com.gourdanium.client.screen.DnaSmasherScreen;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import com.gourdanium.recipe.DnaSmasherRecipes;
import com.gourdanium.registry.ModBlocks;
import com.gourdanium.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import java.util.List;

@JeiPlugin
public class GourdaniumJeiPlugin implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new DnaSmasherJeiCategory(registration.getJeiHelpers().getGuiHelper()), new BioGeneratorJeiCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(DnaSmasherJeiCategory.RECIPE_TYPE, DnaSmasherRecipes.getAllRecipes());
        registration.addRecipes(BioGeneratorJeiCategory.RECIPE_TYPE, BioGeneratorJeiCategory.getAllFuels());

        for (ElementType element : ElementType.values()) {
            registration.addItemStackInfo(
                    new ItemStack(ModItems.ELEMENTS.get(element).get()),
                    Component.translatable("jei.gourdanium." + element.getId() + "_element.desc")
            );
            registration.addItemStackInfo(
                    new ItemStack(ModItems.ELEMENTAL_MASK_ITEMS.get(element).get()),
                    Component.translatable("jei.gourdanium." + element.getId() + "_pumpkin_mask.desc")
            );
        }

        registration.addItemStackInfo(
                new ItemStack(ModBlocks.PUMPKIN_BIO_GENERATOR.get()),
                Component.literal("Generates FE (Forge Energy) by burning pumpkins, carved pumpkins, jack o'lanterns, pumpkin pie, and pumpkin seeds. Automatically pushes FE to adjacent machines and energy cables.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModBlocks.PUMPKIN_DNA_SMASHER.get()),
                Component.literal("Splices Ore Blocks with Pumpkin Seeds using FE, Water, and Experience (player XP levels or piped liquid XP) to create renewable Ore Pumpkin Seeds.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModBlocks.PUMPKIN_HARVESTER.get()),
                Component.literal("Scans a 7x7x1 zone directly in front of its face and mines grown ore blocks for 1600 FE each using an inserted Pickaxe (respecting minimum mining tier). Auto-pushes drops into inventories placed directly above it.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModBlocks.GROWTH_CATALYST.get()),
                Component.literal("Place directly beneath farmland or mature Ore Pumpkin Stems to boost crop growth speed. Also functions as a 1.5x speed soil inside Botany Pots.")
        );
        registration.addItemStackInfo(
                List.of(
                        new ItemStack(ModBlocks.GROWTH_ACCELERATOR_T1.get()),
                        new ItemStack(ModBlocks.GROWTH_ACCELERATOR_T2.get()),
                        new ItemStack(ModBlocks.GROWTH_ACCELERATOR_T3.get())
                ),
                Component.literal("Stack vertically beneath farmland to pulse extra growth ticks upward into crops above them. Also works as a Botany Pots fertilizer (T1: 250, T2: 600, T3: 1,500 ticks).")
        );
        registration.addItemStackInfo(
                List.of(
                        new ItemStack(ModItems.CHAOS_CHESTPLATE.get()),
                        new ItemStack(ModItems.CHAOS_LEGGINGS.get()),
                        new ItemStack(ModItems.CHAOS_BOOTS.get()),
                        new ItemStack(ModItems.ELEMENTAL_MASK_ITEMS.get(ElementType.CHAOS).get())
                ),
                Component.literal("Endgame Netherite-tier armor forged from Chaos Shards. Wearing the full Chaos Set (Chestplate, Leggings, Boots + Chaos Pumpkin Mask) grants +10 Hearts (+20 Max Health), Wither immunity, and 13 combined elemental buffs. Press Shift + G (rebindable in Controls) to open the Chaos Effect Controller GUI and toggle individual buffs ON or OFF.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModItems.SANCTUM_COMPASS.get()),
                Component.literal("Right-click in the Overworld to attune the needle to the nearest Gourdian Sanctum boss arena, where 4 Elemental Pumpkin Masks are already waiting on the ritual ring.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModBlocks.GOURDIAN_TROPHY.get()),
                Component.literal("How to Obtain: Guaranteed commemorative drop when defeating The Gourdian boss. How to Use: Place anywhere in your base to emit a Sanctum Blessing aura granting Regeneration I and Haste I to nearby players within 16 blocks (right-click empty-handed for a resonant chime). Empowerment: Right-click the placed Trophy with a Gourdian Heart to permanently empower it, doubling its Sanctum Blessing range to 32 blocks.")
        );

        registration.addItemStackInfo(
                new ItemStack(ModItems.GOURDIAN_HEART.get()),
                Component.literal("Dropped by The Gourdian boss. Summon The Gourdian by placing a Chaos Pumpkin Mask surrounded by all 8 unique Elemental Pumpkin Masks at offsets (±3,0,0), (0,0,±3), and (±2,0,±2), then right-clicking the Chaos Pumpkin Mask with a Chaos Element. Used to craft the Gourdian Amulet and Chaos Ring.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModItems.GOURDIAN_AMULET.get()),
                Component.literal("Curios Necklace relic forged with a Gourdian Heart. Grants +10 Hearts (+20 Max Health) while carried anywhere in your inventory or equipped in the Curios Necklace slot.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModItems.CHAOS_RING.get()),
                Component.literal("Curios Ring relic forged from a Gourdian Heart and Chaos Shards. Grants Creative Flight while carried anywhere in your inventory or equipped in a Curios Ring slot.")
        );
        registration.addItemStackInfo(
                new ItemStack(ModItems.ELEMENTAL_SWORDS.get(ElementType.CHAOS).get()),
                Component.literal("Unbreakable 36 Attack Damage Chaos blade that unleashes all 8 elemental strike effects on hit (Slowness/Weakness, Mining Fatigue, 6s Ignite, Wind Knockup, Glow/Blind + Undead Smite, Darkness/Speed, Life Heal/Regen, and Wither II/Poison). Press Shift + G while holding to toggle individual strike effects ON or OFF.")
        );
        registration.addItemStackInfo(
                List.of(
                        new ItemStack(ModItems.ELEMENTAL_PICKAXES.get(ElementType.CHAOS).get()),
                        new ItemStack(ModItems.ELEMENTAL_AXES.get(ElementType.CHAOS).get()),
                        new ItemStack(ModItems.ELEMENTAL_SHOVELS.get(ElementType.CHAOS).get()),
                        new ItemStack(ModItems.ELEMENTAL_HOES.get(ElementType.CHAOS).get())
                ),
                Component.literal("Unbreakable Netherite-tier Chaos tools combining every elemental perk: Haste II, Fire Resistance, Night Vision, Speed I while held, crouch 3x3 Area Mining, Auto-Smelt drops, Magnetic Pickup to inventory, 25% XP Bottle drops, hunger restoration on mine, and auto-replanting crops (Hoe). Press Shift + G while holding to toggle individual abilities ON or OFF.")
        );

        for (OreCropType crop : OreCropType.values()) {
            if (!crop.isEnabled()) continue;
            registration.addItemStackInfo(
                    new ItemStack(ModItems.ORE_PUMPKIN_SEEDS.get(crop).get()),
                    Component.literal("Crafted in the Pumpkin DNA Smasher (" + crop.getXpLevels() + " XP levels). Plant on farmland adjacent to empty dirt/grass to grow renewable " + crop.getDisplayName() + " ore blocks—or grow directly inside a Botany Pot!" + (crop.requiresGrowthCatalyst() ? " Requires a Growth Catalyst directly beneath the farmland (or as soil in Botany Pots / Cloches)." : "") )
            );
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(DnaSmasherJeiCategory.RECIPE_TYPE, new ItemStack(ModBlocks.PUMPKIN_DNA_SMASHER.get()));
        registration.addCraftingStation(BioGeneratorJeiCategory.RECIPE_TYPE, new ItemStack(ModBlocks.PUMPKIN_BIO_GENERATOR.get()));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(DnaSmasherScreen.class, 68, 38, 40, 12, DnaSmasherJeiCategory.RECIPE_TYPE);
        registration.addRecipeClickArea(BioGeneratorScreen.class, 78, 55, 20, 8, BioGeneratorJeiCategory.RECIPE_TYPE);
    }
}
