package dev.donutgiveaway.client.screen;

import dev.donutgiveaway.client.Config;
import dev.donutgiveaway.client.Gfx;
import dev.donutgiveaway.client.Giveaway;
import dev.donutgiveaway.client.Mode;
import dev.donutgiveaway.client.sim.Floors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** A grid of all games; click one to pick it. */
public final class GamePickerScreen extends Screen {
    private static final int COLS = 3;
    private static final int CW = 112;
    private static final int CH = 16;
    private static final int GAP = 5;
    private static final int PAD = 14;

    private final Screen parent;
    private final Config cfg = Giveaway.get().cfg;
    private int left;
    private int top;
    private int w;
    private int h;

    public GamePickerScreen(Screen parent) {
        super(Component.literal("Pick a game"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int n = Mode.values().length;
        int rows = (n + COLS - 1) / COLS;
        w = PAD * 2 + COLS * CW + (COLS - 1) * GAP;
        h = 34 + rows * (CH + GAP) + 10;
        left = (width - w) / 2;
        top = (height - h) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        cfg.save();
        Minecraft.getInstance().setScreen(parent);
    }

    private int cellX(int i) {
        return left + PAD + (i % COLS) * (CW + GAP);
    }

    private int cellY(int i) {
        return top + 30 + (i / COLS) * (CH + GAP);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        Gfx.panel(g, left, top, w, h, 1.0);
        Gfx.header(g, left, top, w, 18, 1.0);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        String title = "PICK A GAME";
        int tw = Gfx.bigWidth(font, title, 1.5f);
        Gfx.big(g, font, title, left + (w - tw) / 2, top + 5, 1.5f, 0xFFE2FCFF, 0xFF08323A);

        Mode[] modes = Mode.values();
        for (int i = 0; i < modes.length; i++) {
            int x = cellX(i);
            int y = cellY(i);
            boolean sel = i == cfg.mode;
            boolean hover = Gfx.in(mx, my, x, y, CW, CH);
            Gfx.button(g, x, y, CW, CH, hover,
                    sel ? 0xFF4BEFF7 : 0xFF2A3E55, sel ? 0xFF17B7C8 : 0xFF1B2B40);
            Floors.preview(g, i, x + 2, y + 2, CW - 4, CH - 4, Giveaway.get().uiTicks);
            g.fillGradient(x + 2, y + 2, x + CW - 2, y + CH - 2, hover ? 0x55000000 : 0x99000000, hover ? 0x77000000 : 0xBB000000);
            if (sel) Gfx.outline(g, x, y, CW, CH, Gfx.CYAN);
            Gfx.center(g, font, (sel ? "> " : "") + modes[i].display, x + CW / 2, y + 4,
                    sel ? Gfx.CYAN : Gfx.WHITE);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int n = Mode.values().length;
        for (int i = 0; i < n; i++) {
            if (Gfx.in(event.x(), event.y(), cellX(i), cellY(i), CW, CH)) {
                cfg.mode = i;
                onClose();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
