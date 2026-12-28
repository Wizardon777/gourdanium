package com.gourdanium.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GourdaniumGuiUtils {
    private GourdaniumGuiUtils() {}

    public static void drawRoundedGuiWindow(GuiGraphicsExtractor gui, int x, int y, int w, int h) {
        gui.fill(x + 3, y, x + w - 3, y + 1, 0xFF1A1A1A);
        gui.fill(x + 3, y + h - 1, x + w - 3, y + h, 0xFF1A1A1A);
        gui.fill(x, y + 3, x + 1, y + h - 3, 0xFF1A1A1A);
        gui.fill(x + w - 1, y + 3, x + w, y + h - 3, 0xFF1A1A1A);

        gui.fill(x + 1, y + 1, x + 3, y + 2, 0xFF1A1A1A);
        gui.fill(x + 1, y + 2, x + 2, y + 3, 0xFF1A1A1A);
        gui.fill(x + w - 3, y + 1, x + w - 1, y + 2, 0xFF1A1A1A);
        gui.fill(x + w - 2, y + 2, x + w - 1, y + 3, 0xFF1A1A1A);
        gui.fill(x + 1, y + h - 2, x + 3, y + h - 1, 0xFF1A1A1A);
        gui.fill(x + 1, y + h - 3, x + 2, y + h - 2, 0xFF1A1A1A);
        gui.fill(x + w - 3, y + h - 2, x + w - 1, y + h - 1, 0xFF1A1A1A);
        gui.fill(x + w - 2, y + h - 3, x + w - 1, y + h - 2, 0xFF1A1A1A);

        gui.fill(x + 3, y + 1, x + w - 3, y + h - 1, 0xFFC6C6C6);
        gui.fill(x + 1, y + 3, x + w - 1, y + h - 3, 0xFFC6C6C6);
        gui.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFC6C6C6);

        gui.fill(x + 3, y + 1, x + w - 3, y + 3, 0xFFFFFFFF);
        gui.fill(x + 1, y + 3, x + 3, y + h - 3, 0xFFFFFFFF);
        gui.fill(x + 2, y + 2, x + 4, y + 4, 0xFFFFFFFF);

        gui.fill(x + 3, y + h - 3, x + w - 3, y + h - 1, 0xFF555555);
        gui.fill(x + w - 3, y + 3, x + w - 1, y + h - 3, 0xFF555555);
        gui.fill(x + w - 4, y + h - 4, x + w - 2, y + h - 2, 0xFF555555);
    }

    public static void drawHeaderButton10(GuiGraphicsExtractor gui, int x, int y, boolean hovered) {
        int face = hovered ? 0xFFF4F4F4 : 0xFFE2E2E2;
        gui.fill(x + 1, y, x + 9, y + 10, 0xFF1A1A1A);
        gui.fill(x, y + 1, x + 10, y + 9, 0xFF1A1A1A);
        gui.fill(x + 1, y + 1, x + 9, y + 9, face);
        gui.fill(x + 1, y + 1, x + 9, y + 2, 0xFFFFFFFF);
        gui.fill(x + 1, y + 1, x + 2, y + 9, 0xFFFFFFFF);
        gui.fill(x + 1, y + 8, x + 9, y + 9, 0xFF707070);
        gui.fill(x + 8, y + 1, x + 9, y + 9, 0xFF707070);
    }

    public static void drawSpeakerIcon10(GuiGraphicsExtractor gui, int x, int y, boolean silenced) {
        gui.fill(x + 2, y + 4, x + 3, y + 6, 0xFF2B2B2B);
        gui.fill(x + 3, y + 3, x + 4, y + 7, 0xFF2B2B2B);
        gui.fill(x + 4, y + 2, x + 5, y + 8, 0xFF2B2B2B);
        if (silenced) {
            gui.fill(x + 6, y + 3, x + 7, y + 4, 0xFFD32F2F);
            gui.fill(x + 7, y + 4, x + 8, y + 6, 0xFFD32F2F);
            gui.fill(x + 6, y + 6, x + 7, y + 7, 0xFFD32F2F);
            gui.fill(x + 8, y + 3, x + 9, y + 4, 0xFFD32F2F);
            gui.fill(x + 8, y + 6, x + 9, y + 7, 0xFFD32F2F);
        } else {
            gui.fill(x + 6, y + 4, x + 7, y + 6, 0xFF1B8A7A);
            gui.fill(x + 8, y + 3, x + 9, y + 7, 0xFF1B8A7A);
        }
    }

    public static void drawAreaIcon10(GuiGraphicsExtractor gui, int x, int y, boolean active) {
        int col = active ? 0xFF1B8A7A : 0xFF7A7A7A;
        gui.fill(x + 2, y + 2, x + 4, y + 3, col);
        gui.fill(x + 2, y + 2, x + 3, y + 4, col);
        gui.fill(x + 6, y + 2, x + 8, y + 3, col);
        gui.fill(x + 7, y + 2, x + 8, y + 4, col);
        gui.fill(x + 2, y + 7, x + 4, y + 8, col);
        gui.fill(x + 2, y + 6, x + 3, y + 8, col);
        gui.fill(x + 6, y + 7, x + 8, y + 8, col);
        gui.fill(x + 7, y + 6, x + 8, y + 8, col);
        gui.fill(x + 4, y + 4, x + 6, y + 6, col);
    }
}
