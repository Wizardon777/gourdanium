package com.gourdanium.client.screen;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.menu.PumpkinHarvesterMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.*;

public class PumpkinHarvesterScreen extends AbstractContainerScreen<PumpkinHarvesterMenu> {
    private static final Identifier ENERGY_SPRITE = Identifier.withDefaultNamespace("block/lava_still");

    public PumpkinHarvesterScreen(PumpkinHarvesterMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.titleLabelX = 8;
        this.titleLabelY = 5;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 73;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && this.minecraft != null && this.minecraft.gameMode != null) {
            if (isHovering(136, 3, 10, 10, event.x(), event.y())) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
                return true;
            }
            if (isHovering(148, 3, 10, 10, event.x(), event.y())) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 1);
                return true;
            }
        }
        if (event.button() == 0 && this.minecraft != null && this.minecraft.gameMode != null && isHovering(160, 3, 10, 10, event.x(), event.y())) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 2);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gui);
        int x = this.leftPos, y = this.topPos;
        GourdaniumGuiUtils.drawRoundedGuiWindow(gui, x, y, imageWidth, imageHeight);
        gui.fill(x + 6, y + 14, x + imageWidth - 6, y + 72, 0xFF1B1A22);

        drawInvSlot(gui, x + 22, y + 28);
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                drawInvSlot(gui, x + 60 + c * 18, y + 16 + r * 18);
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                drawInvSlot(gui, x + 7 + c * 18, y + 83 + r * 18);
        for (int c = 0; c < 9; c++)
            drawInvSlot(gui, x + 7 + c * 18, y + 141);

        // Two centered 14x14 beveled icon toggle buttons (Area + Redstone)
        GourdaniumGuiUtils.drawHeaderButton10(gui, x + 136, y + 3, isHovering(136, 3, 10, 10, mouseX, mouseY));
        GourdaniumGuiUtils.drawAreaIcon10(gui, x + 136, y + 3, menu.isShowArea());
        GourdaniumGuiUtils.drawHeaderButton10(gui, x + 148, y + 3, isHovering(148, 3, 10, 10, mouseX, mouseY));
        boolean silenced = menu.isSilenced();
        GourdaniumGuiUtils.drawHeaderButton10(gui, x + 160, y + 3, isHovering(160, 3, 10, 10, mouseX, mouseY));
        GourdaniumGuiUtils.drawSpeakerIcon10(gui, x + 160, y + 3, silenced);

        // Energy bar
        gui.fill(x + 150, y + 18, x + 162, y + 69, 0xFF111116);
        if (menu.getMaxEnergy() > 0 && menu.getEnergy() > 0) {
            int feH = (int) (49L * Math.min(menu.getEnergy(), menu.getMaxEnergy()) / menu.getMaxEnergy());
            if (feH > 0) {
                TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(ENERGY_SPRITE);
                int bottomY = y + 68, topY = bottomY - feH;
                gui.enableScissor(x + 151, topY, x + 161, bottomY);
                for (int ty = bottomY - 16; ty >= topY - 16; ty -= 16)
                    gui.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x + 151, ty, 16, 16, 0xFFFF5722);
                gui.disableScissor();
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(gui, mouseX, mouseY, partialTick);
        ItemStack rsIcon = switch (menu.getRedstoneMode()) {
            case 1 -> new ItemStack(Items.REDSTONE);
            case 2 -> new ItemStack(Items.REDSTONE_TORCH);
            default -> new ItemStack(Items.GUNPOWDER);
        };
        gui.pose().pushMatrix();
        gui.pose().translate(this.leftPos + 149.0F, this.topPos + 4.0F);
        gui.pose().scale(0.5F, 0.5F);
        gui.fakeItem(rsIcon, 0, 0);
        gui.pose().popMatrix();

        this.extractTooltip(gui, mouseX, mouseY);
        int feCost = GourdaniumConfig.HARVESTER_FE_PER_HARVEST.get();
        String status = !menu.hasPickaxe() ? "No Tool" : menu.getEnergy() < feCost ? "Low Power" : "Active";
        int statusCol = !menu.hasPickaxe() ? 0xFFFF5252 : menu.getEnergy() < feCost ? 0xFFFFB74D : 0xFF69F0AE;
        int statusX = this.leftPos + 31 - (this.font.width(status) / 2);
        gui.text(this.font, status, statusX, this.topPos + 50, statusCol, false);

        if (isHovering(136, 3, 10, 10, mouseX, mouseY)) {
            gui.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Render Area: " + (menu.isShowArea() ? "ON" : "OFF")),
                    Component.literal("Click to toggle 7x7 outline")
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(148, 3, 10, 10, mouseX, mouseY)) {
            String modeName = switch (menu.getRedstoneMode()) {
                case 1 -> "On with Signal";
                case 2 -> "Off with Signal";
                default -> "Ignored";
            };
            gui.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Redstone: " + modeName),
                    Component.literal("Click to cycle mode")
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(160, 3, 10, 10, mouseX, mouseY)) {
            gui.setTooltipForNextFrame(this.font, List.of(
                    Component.literal(menu.isSilenced() ? "Sound: Silenced (Click to unmute)" : "Sound: Active (Click to silence)")
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(150, 18, 12, 51, mouseX, mouseY)) {
            gui.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Energy: " + menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE"),
                    Component.literal("Cost: " + feCost + " FE / harvest")
            ), Optional.empty(), mouseX, mouseY);
        }
    }

    private void drawToggleButton(GuiGraphicsExtractor gui, int x, int y, boolean active, boolean hovered) {
        int face = active ? (hovered ? 0xFFF2F2F2 : 0xFFE2E2E2) : (hovered ? 0xFF565E59 : 0xFF474E4A);
        int topLeft = active ? 0xFFFFFFFF : 0xFF282C2A;
        int botRight = active ? 0xFF707070 : 0xFF6A736E;
        gui.fill(x + 1, y, x + 13, y + 14, 0xFF1A1A1A);
        gui.fill(x, y + 1, x + 14, y + 13, 0xFF1A1A1A);
        gui.fill(x + 1, y + 1, x + 13, y + 13, face);
        gui.fill(x + 1, y + 1, x + 13, y + 2, topLeft);
        gui.fill(x + 1, y + 1, x + 2, y + 13, topLeft);
        gui.fill(x + 1, y + 12, x + 13, y + 13, botRight);
        gui.fill(x + 12, y + 1, x + 13, y + 13, botRight);
    }

    private void drawAreaIcon(GuiGraphicsExtractor gui, int x, int y, boolean active) {
        int col = active ? 0xFF1B8A7A : 0xFF22332B;
        // Outer corner brackets (14x14)
        gui.fill(x + 3, y + 3, x + 6, y + 4, col);
        gui.fill(x + 3, y + 3, x + 4, y + 6, col);
        gui.fill(x + 8, y + 3, x + 11, y + 4, col);
        gui.fill(x + 10, y + 3, x + 11, y + 6, col);
        gui.fill(x + 3, y + 10, x + 6, y + 11, col);
        gui.fill(x + 3, y + 8, x + 4, y + 11, col);
        gui.fill(x + 8, y + 10, x + 11, y + 11, col);
        gui.fill(x + 10, y + 8, x + 11, y + 11, col);
        // Inner square
        gui.fill(x + 5, y + 5, x + 9, y + 6, col);
        gui.fill(x + 5, y + 8, x + 9, y + 9, col);
        gui.fill(x + 5, y + 5, x + 6, y + 9, col);
        gui.fill(x + 8, y + 5, x + 9, y + 9, col);
    }

    private void drawInvSlot(GuiGraphicsExtractor gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        gui.fill(x, y, x + 17, y + 1, 0xFF373737);
        gui.fill(x, y, x + 1, y + 17, 0xFF373737);
        gui.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        gui.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
    }
}
