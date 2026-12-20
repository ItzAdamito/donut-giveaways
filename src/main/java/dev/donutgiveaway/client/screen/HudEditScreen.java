package dev.donutgiveaway.client.screen;

import dev.donutgiveaway.client.Config;
import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import dev.donutgiveaway.client.Giveaway;
import dev.donutgiveaway.client.Hud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Drag the entry panel and the game arena to where you want them on screen. */
public final class HudEditScreen extends Screen {
    private static List<Entry> demo;

    private final Screen parent;
    private final Config cfg = Giveaway.get().cfg;
    /** 0 = nothing, 1 = entry panel, 2 = arena. */
    private int drag;
    private int grabX;
    private int grabY;

    public HudEditScreen(Screen parent) {
        super(Component.literal("Move HUD"));
        this.parent = parent;
        if (demo == null) {
            demo = List.of(new Entry("xNovaa"), new Entry("Dr1ftKing"), new Entry("PixelPanda"),
                    new Entry("Zeph_yr"), new Entry("Nyxie"));
        }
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

    private int panelH() {
        return Hud.entryHeight(demo.size(), false);
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(v, Math.max(lo, hi)));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);

        int[] r = Hud.arenaRect(width, height, cfg);
        if (r != null) {
            Gfx.panel(g, r[0], r[1], r[2], r[3], drag == 2 ? 1.0 : 0.85);
            Gfx.header(g, r[0], r[1], r[2], 15, 0.95);
            Gfx.shadow(g, font, "GAME ARENA", r[0] + 8, r[1] + 4, 0xFFE2FCFF);
            Gfx.center(g, font, "drag me", r[0] + r[2] / 2, r[1] + r[3] / 2, Gfx.GRAY);
            if (drag == 2) Gfx.outline(g, r[0] - 2, r[1] - 2, r[2] + 4, r[3] + 4, Gfx.CYAN);
        }

        cfg.panelX = clamp(cfg.panelX, 0, width - Hud.PANEL_W);
        cfg.panelY = clamp(cfg.panelY, 0, height - panelH());
        Hud.drawEntry(g, font, Giveaway.get(), cfg.panelX, cfg.panelY, demo, 68, 0.58);
        if (drag == 1) Gfx.outline(g, cfg.panelX - 2, cfg.panelY - 2, Hud.PANEL_W + 4, panelH() + 4, Gfx.CYAN);

        Gfx.center(g, font, "Drag the boxes where you want them, then press Done", width / 2, height - 46, Gfx.WHITE);
        button(g, mx, my, width / 2 - 62, height - 30, "Done");
        button(g, mx, my, width / 2 + 2, height - 30, "Reset");
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, String label) {
        boolean hover = Gfx.in(mx, my, x, y, 60, 18);
        Gfx.button(g, x, y, 60, 18, hover, 0xFF2A3E55, 0xFF1B2B40);
        Gfx.center(g, font, label, x + 30, y + 5, Gfx.WHITE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (Gfx.in(mx, my, width / 2 - 62, height - 30, 60, 18)) {
            onClose();
            return true;
        }
        if (Gfx.in(mx, my, width / 2 + 2, height - 30, 60, 18)) {
            cfg.panelX = 6;
            cfg.panelY = 6;
            cfg.arenaDX = 0;
            cfg.arenaDY = 0;
            return true;
        }
        if (Gfx.in(mx, my, cfg.panelX, cfg.panelY, Hud.PANEL_W, panelH())) {
            drag = 1;
            grabX = (int) mx - cfg.panelX;
            grabY = (int) my - cfg.panelY;
            return true;
        }
        int[] r = Hud.arenaRect(width, height, cfg);
        if (r != null && Gfx.in(mx, my, r[0], r[1], r[2], r[3])) {
            drag = 2;
            grabX = (int) mx - r[0];
            grabY = (int) my - r[1];
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (drag == 1) {
            cfg.panelX = clamp((int) event.x() - grabX, 0, width - Hud.PANEL_W);
            cfg.panelY = clamp((int) event.y() - grabY, 0, height - panelH());
            return true;
        }
        if (drag == 2) {
            int[] r = Hud.arenaRect(width, height, cfg);
            if (r == null) return true;
            int ax = clamp((int) event.x() - grabX, 0, width - r[2]);
            int ay = clamp((int) event.y() - grabY, 0, height - r[3]);
            cfg.arenaDX = ax - (width - r[2]) / 2;
            cfg.arenaDY = ay - ((height - r[3]) / 2 + 6);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (drag != 0) {
            drag = 0;
            cfg.save();
            return true;
        }
        return super.mouseReleased(event);
    }
}
