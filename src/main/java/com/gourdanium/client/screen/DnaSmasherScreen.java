package com.gourdanium.client.screen;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.blockentity.DnaSmasherBlockEntity;
import com.gourdanium.menu.DnaSmasherMenu;
import com.gourdanium.recipe.DnaSmasherRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public class DnaSmasherScreen extends AbstractContainerScreen<DnaSmasherMenu> {

    private static final Identifier WATER_STILL_SPRITE = Identifier.withDefaultNamespace("block/water_still");
    private static final Identifier ENERGY_SPRITE = Identifier.withDefaultNamespace("block/lava_still");

    public DnaSmasherScreen(DnaSmasherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.titleLabelX = 8;
        this.titleLabelY = 5;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("Smash!"), _ -> {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
            }
        }).bounds(this.leftPos + 129, this.topPos + 36, 38, 18).build()).setAlpha(0.0F);
        this.addRenderableWidget(Button.builder(Component.empty(), _ -> {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 1);
            }
        }).bounds(this.leftPos + 160, this.topPos + 3, 10, 10).build()).setAlpha(0.0F);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gui);
        int x = this.leftPos, y = this.topPos;
        GourdaniumGuiUtils.drawRoundedGuiWindow(gui, x, y, imageWidth, imageHeight);

        drawRecessedPanel(gui, x + 6, y + 15, imageWidth - 12, 57, 0xFF1B1A22);

        drawMachineSlot(gui, x + 37, y + 25, false);
        drawMachineSlot(gui, x + 37, y + 47, false);
        drawMachineSlot(gui, x + 107, y + 36, true);

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                drawInvSlot(gui, x + 7 + col * 18, y + 83 + row * 18);
        for (int col = 0; col < 9; col++)
            drawInvSlot(gui, x + 7 + col * 18, y + 141);

        drawFramedGauge(gui, x + 9, y + 18, 10, 51, menu.getEnergy(), menu.getMaxEnergy(), 0xFFD32F2F, 0xFFFF6659);
        drawWaterTank(gui, x + 22, y + 18, 10, 51, menu.getWater(), menu.getMaxWater());

        int progFill = menu.getMaxProgress() > 0 ? (int) (40L * menu.getProgress() / menu.getMaxProgress()) : 0;
        drawProgressArrow(gui, x + 62, y + 38, progFill);

        drawRecessedPanel(gui, x + 61, y + 55, 42, 10, 0xFF111317);
        int xpFill = menu.getMaxXp() > 0 ? (int) (40L * Math.min(menu.getXp(), menu.getMaxXp()) / menu.getMaxXp()) : 0;
        if (xpFill > 0) {
            TextureAtlasSprite xpSprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(WATER_STILL_SPRITE);
            gui.enableScissor(x + 62, y + 56, x + 62 + xpFill, y + 64);
            for (int tileX = x + 62; tileX < x + 62 + xpFill; tileX += 16)
                gui.blitSprite(RenderPipelines.GUI_TEXTURED, xpSprite, tileX, y + 52, 16, 16, 0xFF7CB342);
            gui.disableScissor();
        }
    }

    private void drawWaterTank(GuiGraphicsExtractor gui, int x, int y, int w, int h, int val, int max) {
        drawRecessedPanel(gui, x, y, w, h, 0xFF111116);
        int filled = max > 0 ? (int) ((long) (h - 2) * Math.min(val, max) / max) : 0;
        if (filled > 0) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(WATER_STILL_SPRITE);
            int bottomY = y + h - 1, topY = bottomY - filled;
            gui.enableScissor(x + 1, topY, x + w - 1, bottomY);
            for (int tileY = bottomY - 16; tileY >= topY - 16; tileY -= 16)
                gui.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x + 1, tileY, 16, 16, 0xFF3F76E4);
            gui.disableScissor();
        }
        for (int q = 1; q <= 3; q++) gui.fill(x + 1, y + (h * q) / 4, x + 4, y + (h * q) / 4 + 1, 0x99000000);
    }

    private void drawProgressArrow(GuiGraphicsExtractor gui, int x, int y, int fillW) {
        drawArrowMask(gui, x, y, 40, 0xFF2E2D38);
        if (fillW > 0) drawArrowMask(gui, x, y, Math.min(40, fillW), 0xFFE67E00);
    }

    private void drawArrowMask(GuiGraphicsExtractor gui, int x, int y, int maxW, int color) {
        if (Math.min(28, maxW) > 0) gui.fill(x, y + 3, x + Math.min(28, maxW), y + 9, color);
        for (int dx = 28; dx < maxW && dx < 40; dx++) {
            int step = (dx - 28) / 2;
            if (y + 12 - step > y + step) gui.fill(x + dx, y + step, x + dx + 1, y + 12 - step, color);
        }
    }

    private void drawRecessedPanel(GuiGraphicsExtractor gui, int x, int y, int w, int h, int bg) {
        gui.fill(x, y, x + w, y + h, bg);
        gui.fill(x, y, x + w, y + 1, 0xFF0E0E12);
        gui.fill(x, y, x + 1, y + h, 0xFF0E0E12);
        gui.fill(x + 1, y + h - 1, x + w, y + h, 0xFF4A4957);
        gui.fill(x + w - 1, y + 1, x + w, y + h, 0xFF4A4957);
    }

    private void drawMachineSlot(GuiGraphicsExtractor gui, int x, int y, boolean isOutput) {
        int dark = isOutput ? 0xFF8C5311 : 0xFF0E0E12, light = isOutput ? 0xFFFFB74D : 0xFF525061;
        gui.fill(x, y, x + 18, y + 18, 0xFF2C2B36);
        gui.fill(x, y, x + 18, y + 1, dark);
        gui.fill(x, y, x + 1, y + 18, dark);
        gui.fill(x + 1, y + 17, x + 18, y + 18, light);
        gui.fill(x + 17, y + 1, x + 18, y + 18, light);
    }

    private void drawInvSlot(GuiGraphicsExtractor gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        gui.fill(x, y, x + 17, y + 1, 0xFF373737);
        gui.fill(x, y, x + 1, y + 17, 0xFF373737);
        gui.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        gui.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
    }

    private void drawFramedGauge(GuiGraphicsExtractor gui, int x, int y, int w, int h, int val, int max, int mainCol, int shineCol) {
        drawRecessedPanel(gui, x, y, w, h, 0xFF111116);
        int filled = max > 0 ? (int) ((long) (h - 2) * Math.min(val, max) / max) : 0;
        if (filled > 0) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(ENERGY_SPRITE);
            int bottomY = y + h - 1, topY = bottomY - filled;
            gui.enableScissor(x + 1, topY, x + w - 1, bottomY);
            for (int tileY = bottomY - 16; tileY >= topY - 16; tileY -= 16)
                gui.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x + 1, tileY, 16, 16, 0xFFFF5722);
            gui.disableScissor();
        }
        for (int q = 1; q <= 3; q++) gui.fill(x + 1, y + (h * q) / 4, x + 4, y + (h * q) / 4 + 1, 0x99000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(gui, mouseX, mouseY, partialTick);
        this.extractTooltip(gui, mouseX, mouseY);
        int x = this.leftPos, y = this.topPos;
        boolean silenced = menu.isSilenced();
        boolean hoverMute = isHovering(160, 3, 10, 10, mouseX, mouseY);
        GourdaniumGuiUtils.drawHeaderButton10(gui, x + 160, y + 3, hoverMute);
        GourdaniumGuiUtils.drawSpeakerIcon10(gui, x + 160, y + 3, silenced);
        var invH = menu.blockEntity.itemHandler;
        ItemStack oreIn = invH.getResource(DnaSmasherBlockEntity.SLOT_ORE).toStack(invH.getAmountAsInt(DnaSmasherBlockEntity.SLOT_ORE));
        ItemStack seedIn = invH.getResource(DnaSmasherBlockEntity.SLOT_SEED).toStack(invH.getAmountAsInt(DnaSmasherBlockEntity.SLOT_SEED));
        var activeRec = DnaSmasherRecipes.findMatchingRecipe(oreIn, seedIn);
        String statusText = menu.getProgress() > 0 ? "Infusing..." : activeRec.isEmpty() ? "Insert Items" : menu.getXp() < activeRec.get().xpPointsCost() ? "Need XP" : menu.getWater() < GourdaniumConfig.DNA_SMASHER_WATER_COST.get() ? "Need Water" : menu.getEnergy() <= 0 ? "Low FE" : "Ready";
        int statusColor = menu.getProgress() > 0 ? 0xFF4AEDD9 : activeRec.isEmpty() ? 0xFF9E9E9E : menu.getXp() < activeRec.get().xpPointsCost() ? 0xFFFF5252 : menu.getWater() < GourdaniumConfig.DNA_SMASHER_WATER_COST.get() ? 0xFF42A5F5 : menu.getEnergy() <= 0 ? 0xFFFF7043 : 0xFF69F0AE;
        gui.text(this.font, statusText, x + 61, y + 23, statusColor, false);
        boolean hoverSmash = isHovering(129, 36, 38, 18, mouseX, mouseY);
        int sx = x + 129, sy = y + 36, sw = 38, sh = 18;
        int face = hoverSmash ? 0xFFF2F2F2 : 0xFFE2E2E2;
        gui.fill(sx + 1, sy, sx + sw - 1, sy + sh, 0xFF1A1A1A);
        gui.fill(sx, sy + 1, sx + sw, sy + sh - 1, 0xFF1A1A1A);
        gui.fill(sx + 1, sy + 1, sx + sw - 1, sy + sh - 1, face);
        gui.fill(sx + 1, sy + 1, sx + sw - 1, sy + 2, 0xFFFFFFFF);
        gui.fill(sx + 1, sy + 1, sx + 2, sy + sh - 1, 0xFFFFFFFF);
        gui.fill(sx + 1, sy + sh - 2, sx + sw - 1, sy + sh - 1, 0xFF707070);
        gui.fill(sx + sw - 2, sy + 1, sx + sw - 1, sy + sh - 1, 0xFF707070);
        gui.text(this.font, "Smash!", sx + (sw - this.font.width("Smash!")) / 2, sy + 5, 0xFF2B2B2B, false);
        if (hoverMute) {
            gui.setTooltipForNextFrame(this.font, List.of(Component.literal(silenced ? "Sound: Silenced (Click to unmute)" : "Sound: Active (Click to silence)")), Optional.empty(), mouseX, mouseY);
            return;
        }
        if (isHovering(9, 18, 10, 51, mouseX, mouseY)) {
            gui.setTooltipForNextFrame(this.font, List.of(Component.literal("Energy: " + menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE")), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(22, 18, 10, 51, mouseX, mouseY)) {
            gui.setTooltipForNextFrame(this.font, List.of(Component.literal("Water: " + menu.getWater() + " / " + menu.getMaxWater() + " mB")), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(61, 55, 42, 10, mouseX, mouseY)) {
            gui.setTooltipForNextFrame(this.font, List.of(Component.literal("XP: " + menu.getXp() + " / " + menu.getMaxXp() + " pts")), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(129, 36, 38, 18, mouseX, mouseY)) {
            var h = menu.blockEntity.itemHandler;
            ItemStack ore = h.getResource(DnaSmasherBlockEntity.SLOT_ORE).toStack(h.getAmountAsInt(DnaSmasherBlockEntity.SLOT_ORE));
            ItemStack seed = h.getResource(DnaSmasherBlockEntity.SLOT_SEED).toStack(h.getAmountAsInt(DnaSmasherBlockEntity.SLOT_SEED));
            var rec = DnaSmasherRecipes.findMatchingRecipe(ore, seed);
            if (rec.isPresent()) {
                int need = rec.get().xpPointsCost();
                gui.setTooltipForNextFrame(this.font, List.of(
                        Component.literal("XP Needed: " + need + " pts").withStyle(menu.getXp() >= need ? ChatFormatting.GREEN : ChatFormatting.RED),
                        Component.literal("Click to infuse XP & start craft").withStyle(ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
            } else {
                gui.setTooltipForNextFrame(this.font, List.of(
                        Component.literal("Insert Ore & Pumpkin Seeds").withStyle(ChatFormatting.YELLOW),
                        Component.literal("Click to infuse XP & start craft").withStyle(ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
            }
        }
    }
}
