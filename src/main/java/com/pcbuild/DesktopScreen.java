package com.pcbuild;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A small desktop: type in the notes window, draw in the paint window. */
public class DesktopScreen extends Screen {
    private static final int[] COLORS = {0xFF000000, 0xFFE53935, 0xFF43A047, 0xFF1E88E5, 0xFFFDD835, 0xFFFFFFFF};
    private static final StringBuilder NOTE = new StringBuilder();
    private static final int[][] CANVAS = new int[24][24];
    private int color = 0;

    private DesktopScreen() {
        super(Component.literal("Desktop"));
    }

    static void open() {
        Minecraft.getInstance().setScreen(new DesktopScreen());
    }

    private int left() { return width / 2 - 150; }
    private int top() { return height / 2 - 90; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = left(), y = top();
        g.fill(x - 4, y - 4, x + 304, y + 184, 0xFF111111);
        g.fill(x, y, x + 300, y + 180, 0xFF1B4F8A);
        g.fill(x + 8, y + 8, x + 150, y + 170, 0xFFEEEEEE);
        g.drawString(font, "Notes", x + 12, y + 12, 0xFF1B4F8A, false);
        g.drawWordWrap(font, Component.literal(NOTE + "_"), x + 12, y + 26, 134, 0xFF000000);
        g.drawString(font, "Paint", x + 172, y + 12, 0xFFFFFFFF, false);
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                int c = CANVAS[i][j] == 0 ? 0xFFFFFFFF : CANVAS[i][j];
                g.fill(x + 172 + i * 5, y + 24 + j * 5, x + 177 + i * 5, y + 29 + j * 5, c);
            }
        }
        for (int i = 0; i < COLORS.length; i++) {
            int sx = x + 172 + i * 20;
            if (i == color) g.fill(sx - 2, y + 150, sx + 18, y + 170, 0xFFFFFFFF);
            g.fill(sx, y + 152, sx + 16, y + 168, COLORS[i]);
        }
    }

    private void paint(double mx, double my) {
        int i = (int) Math.floor((mx - left() - 172) / 5);
        int j = (int) Math.floor((my - top() - 24) / 5);
        if (i >= 0 && i < 24 && j >= 0 && j < 24) CANVAS[i][j] = COLORS[color];
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < COLORS.length; i++) {
            int sx = left() + 172 + i * 20;
            if (mx >= sx && mx < sx + 16 && my >= top() + 152 && my < top() + 168) color = i;
        }
        paint(mx, my);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        paint(mx, my);
        return true;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        if (NOTE.length() < 250) NOTE.append(c);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 259 && NOTE.length() > 0) { // backspace
            NOTE.deleteCharAt(NOTE.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
