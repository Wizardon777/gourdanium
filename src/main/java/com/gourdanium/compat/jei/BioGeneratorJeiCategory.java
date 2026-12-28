package com.gourdanium.compat.jei;

import com.gourdanium.Gourdanium;
import com.gourdanium.GourdaniumConfig;
import com.gourdanium.blockentity.BioGeneratorBlockEntity;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import com.gourdanium.registry.ModBlocks;
import com.gourdanium.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.ArrayList;
import java.util.List;

public class BioGeneratorJeiCategory implements IRecipeCategory<BioGeneratorJeiCategory.BioFuelRecipe> {
    public record BioFuelRecipe(List<ItemStack> fuels, int ticks, int fePerTick, int totalFe) {}

    public static final IRecipeType<BioFuelRecipe> RECIPE_TYPE =
            IRecipeType.create(Gourdanium.MOD_ID, "bio_generator", BioFuelRecipe.class);

    private final IDrawable icon;
    private final IDrawable slotDrawable;

    public BioGeneratorJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.PUMPKIN_BIO_GENERATOR.get()));
        this.slotDrawable = guiHelper.getSlotDrawable();
    }

    public static List<BioFuelRecipe> getAllFuels() {
        List<BioFuelRecipe> list = new ArrayList<>();
        double outMult = GourdaniumConfig.BIO_GEN_OUTPUT_MULTIPLIER.get();
        double timeMult = GourdaniumConfig.BIO_GEN_BURN_TIME_MULTIPLIER.get();

        addEntry(list, List.of(Items.PUMPKIN, Items.CARVED_PUMPKIN), outMult, timeMult);
        addEntry(list, List.of(Items.PUMPKIN_PIE), outMult, timeMult);
        addEntry(list, List.of(Items.JACK_O_LANTERN), outMult, timeMult);

        List<Item> seeds = new ArrayList<>();
        seeds.add(Items.PUMPKIN_SEEDS);
        for (OreCropType crop : OreCropType.values()) {
            if (crop.isEnabled()) seeds.add(ModItems.ORE_PUMPKIN_SEEDS.get(crop).get());
        }
        addEntry(list, seeds, outMult, timeMult);

        addEntry(list, List.of(ModItems.ELEMENTS.get(ElementType.EARTH).get(), ModItems.ELEMENTS.get(ElementType.WATER).get(), ModItems.ELEMENTS.get(ElementType.AIR).get()), outMult, timeMult);
        addEntry(list, List.of(ModItems.ELEMENTS.get(ElementType.FIRE).get()), outMult, timeMult);
        addEntry(list, List.of(ModItems.ELEMENTS.get(ElementType.LIGHT).get(), ModItems.ELEMENTS.get(ElementType.DARK).get(), ModItems.ELEMENTS.get(ElementType.LIFE).get(), ModItems.ELEMENTS.get(ElementType.DEATH).get()), outMult, timeMult);
        addEntry(list, List.of(ModItems.ELEMENTS.get(ElementType.CHAOS).get()), outMult, timeMult);
        return list;
    }

    private static void addEntry(List<BioFuelRecipe> list, List<Item> items, double outMult, double timeMult) {
        if (items.isEmpty()) return;
        BioGeneratorBlockEntity.FuelSpec spec = BioGeneratorBlockEntity.getFuelSpec(items.getFirst());
        if (spec == null) return;
        int ticks = Math.max(1, (int) Math.round(spec.ticks() * timeMult));
        int rate = Math.max(1, (int) Math.round(spec.fePerTick() * outMult));
        list.add(new BioFuelRecipe(items.stream().map(ItemStack::new).toList(), ticks, rate, ticks * rate));
    }

    @Override public IRecipeType<BioFuelRecipe> getRecipeType() { return RECIPE_TYPE; }
    @Override public Component getTitle() { return Component.translatable("block.gourdanium.pumpkin_bio_generator"); }
    @Override public int getWidth() { return 146; }
    @Override public int getHeight() { return 42; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BioFuelRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 12).addItemStacks(recipe.fuels());
    }

    @Override
    public void draw(BioFuelRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gui, double mouseX, double mouseY) {
        slotDrawable.draw(gui, 9, 11);
        gui.fill(34, 17, 56, 25, 0xFF373737);
        gui.fill(35, 18, 55, 24, 0xFFFF7000);
        gui.fill(35, 18, 55, 20, 0xFFFFCA28);

        Font font = Minecraft.getInstance().font;
        gui.text(font, String.format("%,d FE", recipe.totalFe()), 62, 6, 0xFFE65100, false);
        gui.text(font, recipe.fePerTick() + " FE/t", 62, 17, 0xFF404040, false);
        gui.text(font, String.format("%.1fs (%dt)", recipe.ticks() / 20.0, recipe.ticks()), 62, 28, 0xFF606060, false);
    }
}
