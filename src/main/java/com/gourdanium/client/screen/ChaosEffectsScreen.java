package com.gourdanium.client.screen;

import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ChaosSetEffect;
import com.gourdanium.network.ChaosTogglePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class ChaosEffectsScreen extends Screen {
    public enum Mode { ARMOR, TOOL, SWORD }

    private static final int PANEL_W = 348;
    private final Mode mode;
    private int armorMask, toolMask, swordMask;

    public ChaosEffectsScreen(Mode mode, int armorMask, int toolMask, int swordMask) {
        super(Component.literal("Chaos Effects"));
        this.mode = mode;
        this.armorMask = armorMask & ChaosSetEffect.ALL_MASK;
        this.toolMask = toolMask & ChaosGearEffect.ToolEffect.ALL_MASK;
        this.swordMask = swordMask & ChaosGearEffect.SwordEffect.ALL_MASK;
    }

    private int entryCount() {
        return switch (mode) {
            case ARMOR -> ChaosSetEffect.values().length;
            case TOOL -> ChaosGearEffect.ToolEffect.values().length;
            case SWORD -> ChaosGearEffect.SwordEffect.values().length;
        };
    }

    private int panelH() { return 36 + ((entryCount() + 1) / 2) * 24 + 34; }
    private int panelX() { return (this.width - PANEL_W) / 2; }
    private int panelY() { return (this.height - panelH()) / 2; }

    @Override
    protected void init() {
        this.clearWidgets();
        int btnW = 158, btnH = 20, gapX = 10, gapY = 4;
        int startX = this.panelX() + (PANEL_W - (2 * btnW + gapX)) / 2;
        int startY = this.panelY() + 36;
        int count = entryCount();

        for (int i = 0; i < count; i++) {
            final int idx = i;
            int x = startX + (i % 2) * (btnW + gapX);
            int y = startY + (i / 2) * (btnH + gapY);
            String name = mode == Mode.ARMOR ? ChaosSetEffect.values()[idx].getDisplayName()
                    : (mode == Mode.TOOL ? ChaosGearEffect.ToolEffect.values()[idx].getDisplayName()
                    : ChaosGearEffect.SwordEffect.values()[idx].getDisplayName());
            boolean on = mode == Mode.ARMOR ? ChaosSetEffect.isEnabled(this.armorMask, ChaosSetEffect.values()[idx])
                    : (mode == Mode.TOOL ? (this.toolMask & ChaosGearEffect.ToolEffect.values()[idx].bit()) != 0
                    : (this.swordMask & ChaosGearEffect.SwordEffect.values()[idx].bit()) != 0);

            Component label = Component.literal(name + ": ").withStyle(ChatFormatting.WHITE)
                    .append(Component.literal(on ? "ON" : "OFF").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED, ChatFormatting.BOLD));

            this.addRenderableWidget(Button.builder(label, b -> {
                if (mode == Mode.ARMOR) this.armorMask ^= ChaosSetEffect.values()[idx].bit();
                else if (mode == Mode.TOOL) this.toolMask ^= ChaosGearEffect.ToolEffect.values()[idx].bit();
                else this.swordMask ^= ChaosGearEffect.SwordEffect.values()[idx].bit();
                syncAll();
                this.init();
            }).bounds(x, y, btnW, btnH).build());
        }

        int bottomY = startY + ((count + 1) / 2) * (btnH + gapY) + 8;
        this.addRenderableWidget(Button.builder(Component.literal("Enable All").withStyle(ChatFormatting.GREEN), b -> {
            if (mode == Mode.ARMOR) this.armorMask = ChaosSetEffect.ALL_MASK;
            else if (mode == Mode.TOOL) this.toolMask = ChaosGearEffect.ToolEffect.ALL_MASK;
            else this.swordMask = ChaosGearEffect.SwordEffect.ALL_MASK;
            syncAll();
            this.init();
        }).bounds(startX, bottomY, 102, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Disable All").withStyle(ChatFormatting.RED), b -> {
            if (mode == Mode.ARMOR) this.armorMask = 0;
            else if (mode == Mode.TOOL) this.toolMask = 0;
            else this.swordMask = 0;
            syncAll();
            this.init();
        }).bounds(startX + 112, bottomY, 102, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
                .bounds(startX + 224, bottomY, 102, 20).build());
    }

    private void syncAll() {
        if (this.minecraft != null && this.minecraft.player != null) {
            ChaosSetEffect.setMask(this.minecraft.player, this.armorMask);
            ChaosGearEffect.setToolMask(this.minecraft.player, this.toolMask);
            ChaosGearEffect.setSwordMask(this.minecraft.player, this.swordMask);
        }
        ClientPacketDistributor.sendToServer(new ChaosTogglePayload(this.armorMask, this.toolMask, this.swordMask));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gui);
        GourdaniumGuiUtils.drawRoundedGuiWindow(gui, this.panelX(), this.panelY(), PANEL_W, panelH());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(gui, mouseX, mouseY, partialTick);
        int py = this.panelY();
        String title = switch (mode) {
            case ARMOR -> "Chaos Armor Set — Effect Controller";
            case TOOL -> "Chaos Tools — Effect Controller";
            case SWORD -> "Chaos Sword — Effect Controller";
        };
        String sub = switch (mode) {
            case ARMOR -> "Toggle individual Chaos Pumpkin Mask & Armor Set buffs";
            case TOOL -> "Toggle individual Chaos Pickaxe, Axe, Shovel & Hoe abilities";
            case SWORD -> "Toggle individual Chaos Sword elemental strike effects";
        };
        gui.centeredText(this.font, Component.literal(title).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), this.width / 2, py + 10, 0xFF3B135E);
        Component subComp = Component.literal(sub);
        gui.text(this.font, subComp, (this.width - this.font.width(subComp)) / 2, py + 22, 0xFF3F3F3F, false);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
