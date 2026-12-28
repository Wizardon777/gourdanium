package com.gourdanium.client.screen;

import com.gourdanium.menu.BioGeneratorMenu;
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

import java.util.List;
import java.util.Optional;

public class BioGeneratorScreen extends AbstractContainerScreen<BioGeneratorMenu> {

    private static final Identifier ENERGY_SPRITE = Identifier.withDefaultNamespace("block/lava_still");

    public BioGeneratorScreen(BioGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.titleLabelX = 8;
        this.titleLabelY = 5;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.empty(), btn -> {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
            }
        }).bounds(this.leftPos + 160, this.topPos + 3, 10, 10).build()).setAlpha(0.0F);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gui);
        int x = this.leftPos, y = this.topPos;

        GourdaniumGuiUtils.drawRoundedGuiWindow(gui, x, y, imageWidth, imageHeight);

        drawRecessedPanel(gui, x + 6, y + 15, imageWidth - 12, 57, 0xFF1B1A22);

        // Fuel slot box
        gui.fill(x + 79, y + 34, x + 97, y + 52, 0xFF2C2B36);
        gui.fill(x + 79, y + 34, x + 97, y + 35, 0xFF8C5311);
        gui.fill(x + 79, y + 34, x + 80, y + 52, 0xFF8C5311);
        gui.fill(x + 80, y + 51, x + 97, y + 52, 0xFFFFB74D);
        gui.fill(x + 96, y + 35, x + 97, y + 52, 0xFFFFB74D);

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                drawInvSlot(gui, x + 7 + col * 18, y + 83 + row * 18);
        for (int col = 0; col < 9; col++)
            drawInvSlot(gui, x + 7 + col * 18, y + 141);

        // Burn flame bar
        drawRecessedPanel(gui, x + 78, y + 55, 20, 8, 0xFF111116);
        if (menu.getMaxBurnTime() > 0 && menu.getBurnTime() > 0) {
            int burnW = (int) (18L * menu.getBurnTime() / menu.getMaxBurnTime());
            gui.fill(x + 79, y + 56, x + 79 + burnW, y + 62, 0xFFFF7000);
            gui.fill(x + 79, y + 56, x + 79 + burnW, y + 58, 0xFFFFCA28);
        }

        // Animated Plasma Energy bar
        drawRecessedPanel(gui, x + 148, y + 18, 12, 51, 0xFF111116);
        if (menu.getMaxEnergy() > 0 && menu.getEnergy() > 0) {
            int feH = (int) (49L * Math.min(menu.getEnergy(), menu.getMaxEnergy()) / menu.getMaxEnergy());
            if (feH > 0) {
                TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(ENERGY_SPRITE);
                int bottomY = y + 68, topY = bottomY - feH;
                gui.enableScissor(x + 149, topY, x + 159, bottomY);
                for (int tileY = bottomY - 16; tileY >= topY - 16; tileY -= 16)
                    gui.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x + 149, tileY, 16, 16, 0xFFFF5722);
                gui.disableScissor();
            }
        }
        for (int q = 1; q <= 3; q++) {
            int ty = y + 18 + (51 * q) / 4;
            gui.fill(x + 149, ty, x + 153, ty + 1, 0x99000000);
        }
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

        boolean active = menu.getBurnTime() > 0;
        String rate = active ? "+" + menu.getFePerTick() + " FE/t" : "Idle";
        gui.text(this.font, rate, x + 16, y + 39, active ? 0xFFFFB74D : 0xFF9E9E9E, false);

        if (hoverMute) {
            gui.setTooltipForNextFrame(this.font, List.of(
                    Component.literal(silenced ? "Sound: Silenced (Click to unmute)" : "Sound: Active (Click to silence)")
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(148, 18, 12, 51, mouseX, mouseY)) {
            gui.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Energy: " + menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE")
            ), Optional.empty(), mouseX, mouseY);
        }
    }

    private void drawRecessedPanel(GuiGraphicsExtractor gui, int x, int y, int w, int h, int bg) {
        gui.fill(x, y, x + w, y + h, bg);
        gui.fill(x, y, x + w, y + 1, 0xFF0E0E12);
        gui.fill(x, y, x + 1, y + h, 0xFF0E0E12);
        gui.fill(x + 1, y + h - 1, x + w, y + h, 0xFF4A4957);
        gui.fill(x + w - 1, y + 1, x + w, y + h, 0xFF4A4957);
    }

    private void drawInvSlot(GuiGraphicsExtractor gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        gui.fill(x, y, x + 17, y + 1, 0xFF373737);
        gui.fill(x, y, x + 1, y + 17, 0xFF373737);
        gui.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        gui.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
    }
}
