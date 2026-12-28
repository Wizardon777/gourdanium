package com.gourdanium.compat.jei;

import com.gourdanium.Gourdanium;
import com.gourdanium.recipe.DnaSmasherRecipes;
import com.gourdanium.recipe.DnaSmasherRecipes.SmasherRecipe;
import com.gourdanium.registry.ModBlocks;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

public class DnaSmasherJeiCategory implements IRecipeCategory<SmasherRecipe> {
    public static final IRecipeType<SmasherRecipe> RECIPE_TYPE =
            IRecipeType.create(Gourdanium.MOD_ID, "dna_smasher", SmasherRecipe.class);

    private final IDrawable icon;
    private final IDrawable slotDrawable;

    public DnaSmasherJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.PUMPKIN_DNA_SMASHER.get()));
        this.slotDrawable = guiHelper.getSlotDrawable();
    }

    @Override
    public IRecipeType<SmasherRecipe> getRecipeType() { return RECIPE_TYPE; }

    @Override
    public Component getTitle() { return Component.translatable("block.gourdanium.pumpkin_dna_smasher"); }

    @Override
    public int getWidth() { return 150; }

    @Override
    public int getHeight() { return 56; }

    @Override
    public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SmasherRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 8)
                .add(Fluids.WATER, recipe.waterMbCost())
                .setFluidRenderer(1000, false, 12, 36);

        builder.addSlot(RecipeIngredientRole.INPUT, 28, 8)
                .addItemStacks(recipe.validInputs());

        builder.addSlot(RecipeIngredientRole.INPUT, 28, 28)
                .addItemStacks(DnaSmasherRecipes.getRequiredSeedsFor(recipe.cropType()).stream().map(s -> new ItemStack(s, recipe.seedCount())).toList());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 118, 18)
                .add(recipe.output().copy());
    }

    @Override
    public void draw(SmasherRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gui, double mouseX, double mouseY) {
        slotDrawable.draw(gui, 27, 7);
        slotDrawable.draw(gui, 27, 27);
        slotDrawable.draw(gui, 117, 17);

        gui.fill(5, 7, 19, 45, 0xFF373737);
        gui.fill(54, 22, 106, 30, 0xFF8B8B8B);
        gui.fill(55, 23, 105, 29, 0xFFFFA000);

        Font font = Minecraft.getInstance().font;
        String rfText = String.format("%,d FE", recipe.rfCost());
        String xpText = recipe.xpLevels() + " XP Lvl";
        gui.text(font, rfText, 54, 8, 0xFF404040, false);
        gui.text(font, xpText, 54, 36, 0xFF2E7D32, false);
    }
}
