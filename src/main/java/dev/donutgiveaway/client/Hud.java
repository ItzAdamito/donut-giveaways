package dev.donutgiveaway.client;

import dev.donutgiveaway.client.sim.Sim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** The on-screen overlay: entry panel (top left) and the arena + winner banner (centre). */
public final class Hud {
    public static final int PANEL_W = 204;
    private static final int ROWS = 8;
    private static final String[] CROWN = {
            "X...X...X",
            "XX.XXX.XX",
            "XXXXXXXXX",
            "XXXXXXXXX",
            ".XXXXXXX."
    };

    private Hud() {}

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Giveaway gw = Giveaway.get();
        if (!gw.cfg.hud || mc.options.hideGui) return;
        Font f = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        switch (gw.phase) {
            case ENTRY -> entryPanel(g, f, gw);
            case GAME, RESULT -> arena(g, f, gw, sw, sh);
            default -> {
                if (System.currentTimeMillis() < gw.showLastUntil) lastWinnerCard(g, f, gw, sw, sh);
            }
        }
    }

    // ───────────── entry panel ─────────────

    public static int entryHeight(int shown, boolean hasMore) {
        return 78 + shown * 13 + (hasMore ? 12 : 0) + 6;
    }

    private static void entryPanel(GuiGraphics g, Font f, Giveaway gw) {
        int sw = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int sh = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        double in = Gfx.ease((gw.phaseAge + gw.partial()) / 10.0);
        int px = Math.max(0, Math.min(gw.cfg.panelX, sw - PANEL_W));
        int py = Math.max(0, Math.min(gw.cfg.panelY, sh - 60));
        int x = px - (int) ((1 - in) * (PANEL_W + px + 10));
        drawEntry(g, f, gw, x, py, new ArrayList<>(gw.entries.values()), gw.secondsLeft(),
                gw.entryTicksLeft / (double) Math.max(1, gw.entryTicksTotal));
    }

    /** Draws the entry panel at (x, y). Also used for the preview in the Move HUD screen. */
    public static void drawEntry(GuiGraphics g, Font f, Giveaway gw, int x, int y, List<Entry> all,
                                 int secs, double frac) {
        int w = PANEL_W;
        List<Entry> latest = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0 && latest.size() < ROWS; i--) latest.add(all.get(i));
        int more = all.size() - latest.size();
        int h = entryHeight(latest.size(), more > 0);

        Gfx.panel(g, x, y, w, h, 1.0, gw.cfg.hudOpacity);

        // header
        Gfx.header(g, x, y, w, 15, 1.0);
        boolean blink = Gfx.pulse(gw.uiTicks, 0.35) > 0.35;
        Gfx.donut(g, x + 5, y + 4, 1);
        Gfx.shadow(g, f, "GIVEAWAY", x + 17, y + 4, 0xFFE2FCFF);
        int lx = x + 17 + f.width("GIVEAWAY") + 6;
        Gfx.rbox(g, lx, y + 3, f.width("LIVE") + 10, 10, blink ? 0xFFB23030 : 0xFF6E2222);
        Gfx.box(g, lx + 3, y + 6, 3, 3, blink ? 0xFFFFD0D0 : 0xFF9A5A5A);
        g.drawString(f, "LIVE", lx + 8, y + 4, 0xFFFFFFFF, true);
        String count = String.valueOf(all.size());
        int cw = Math.max(26, f.width(count) + 12);
        long sinceJoin = System.currentTimeMillis() - gw.lastJoinMs;
        int pillCol = sinceJoin < 500 ? Gfx.mix(0xFF0B2F36, Gfx.CYAN, 1 - sinceJoin / 500.0) : 0xFF0B2F36;
        Gfx.rbox(g, x + w - cw - 5, y + 3, cw, 10, pillCol);
        Gfx.routline(g, x + w - cw - 5, y + 3, cw, 10, Gfx.CYAN);
        Gfx.center(g, f, count, x + w - cw / 2 - 5, y + 4, Gfx.WHITE);

        // timer
        boolean urgent = secs <= 10;
        int tcol = urgent ? Gfx.mix(Gfx.WHITE, Gfx.RED, Gfx.pulse(gw.uiTicks, 0.5)) : Gfx.WHITE;
        String clock = Gfx.clock(secs);
        Gfx.rbox(g, x + 5, y + 19, 80, 24, 0xFF0A121C);
        Gfx.routline(g, x + 5, y + 19, 80, 24, urgent ? Gfx.alpha(Gfx.RED, 0.5 + 0.5 * Gfx.pulse(gw.uiTicks, 0.5)) : 0xFF1F5560);
        Gfx.big(g, f, clock, x + 5 + (80 - Gfx.bigWidth(f, clock, 2.5f)) / 2, y + 23, 2.5f, tcol, 0xAA000000);

        // join hint
        int hx = x + 92;
        Gfx.text(g, f, "Type in chat:", hx, y + 22, Gfx.GRAY);
        String joinHint = "!join <username>";
        Gfx.rbox(g, hx - 4, y + 31, f.width(joinHint) + 8, 12, 0xFF1E1230);
        Gfx.routline(g, hx - 4, y + 31, f.width(joinHint) + 8, 12, Gfx.alpha(Gfx.MAGENTA, 0.7));
        Gfx.shadow(g, f, joinHint, hx, y + 33, Gfx.MAGENTA);

        // prize pill
        String prize = gw.cfg.prize.isBlank() ? "mystery prize" : gw.cfg.prize;
        Gfx.text(g, f, "Prize", x + 8, y + 47, Gfx.GRAY);
        int pw = Math.min(w - 52, f.width(prize) + 10);
        Gfx.rbox(g, x + 38, y + 44, pw, 12, 0xFF0B2F36);
        Gfx.routline(g, x + 38, y + 44, pw, 12, Gfx.alpha(Gfx.CYAN, 0.6));
        Gfx.text(g, f, prize, x + 43, y + 46, Gfx.GOLD);
        Gfx.box(g, x + 2, y + 49, 3, 3, Gfx.GOLD);
        Gfx.box(g, x + 3, y + 47, 1, 7, Gfx.GOLD);
        Gfx.box(g, x + 1, y + 50, 5, 1, Gfx.GOLD);

        // progress bar
        int bx = x + 8;
        int bw = w - 16;
        int by = y + 62;
        Gfx.rbox(g, bx, by, bw, 5, 0xFF121C28);
        int fill = (int) (bw * frac);
        if (fill > 2) {
            int barTop = urgent ? Gfx.RED : Gfx.CYAN;
            int barBot = urgent ? 0xFF8A2A2A : Gfx.CYAN_DARK;
            Gfx.rbox(g, bx, by, fill, 5, barBot);
            Gfx.vgrad(g, bx + 1, by + 1, fill - 2, 3, barTop, barBot);
            int shine = (int) ((gw.uiTicks * 2) % (fill + 20)) - 10;
            if (shine > 0 && shine < fill - 4) g.fill(bx + shine, by + 1, bx + shine + 4, by + 3, 0x66FFFFFF);
            Gfx.box(g, bx + fill - 2, by + 1, 2, 3, Gfx.WHITE);
        }

        corners(g, x + 2, y + 17, w - 4, h - 19, Gfx.alpha(Gfx.CYAN, 0.35));

        // entrants
        long now = System.currentTimeMillis();
        int ry = y + 74;
        g.enableScissor(x + 2, y + 72, x + w - 2, y + h - 2);
        int stripe = 0;
        for (Entry e : latest) {
            long age = now - e.joinedAt;
            if (stripe++ % 2 == 0) g.fill(x + 4, ry - 1, x + w - 4, ry + 12, 0x14FFFFFF);
            if (age < 1200) g.fill(x + 4, ry - 1, x + w - 4, ry + 12, Gfx.alpha(Gfx.CYAN, 0.28 * (1 - age / 1200.0)));
            g.fill(x + 4, ry - 1, x + 6, ry + 12, e.body);
            Gfx.rbox(g, x + 8, ry, 9, 10, mixDark(e.body));
            Gfx.rbox(g, x + 9, ry + 1, 7, 8, e.body);
            g.fill(x + 11, ry + 3, x + 12, ry + 4, 0xFF10141C);
            g.fill(x + 13, ry + 3, x + 14, ry + 4, 0xFF10141C);
            Gfx.text(g, f, e.name, x + 22 - slide(age), ry + 1, age < 1200 ? Gfx.WHITE : 0xFFD8E0EA);
            long s = age / 1000;
            String ago = s < 3 ? "now" : s < 60 ? s + "s" : (s / 60) + "m";
            Gfx.right(g, f, ago, x + w - 8, ry + 1, s < 3 ? Gfx.CYAN : 0xFF6F7C8C);
            ry += 13;
        }
        if (more > 0) Gfx.right(g, f, "+" + more + " more", x + w - 8, ry + 1, 0xFF6F7C8C);
        g.disableScissor();
    }

    /** Little glowing corner brackets. */
    public static void corners(GuiGraphics g, int x, int y, int w, int h, int color) {
        int l = 6;
        g.fill(x, y, x + l, y + 1, color);
        g.fill(x, y, x + 1, y + l, color);
        g.fill(x + w - l, y, x + w, y + 1, color);
        g.fill(x + w - 1, y, x + w, y + l, color);
        g.fill(x, y + h - 1, x + l, y + h, color);
        g.fill(x, y + h - l, x + 1, y + h, color);
        g.fill(x + w - l, y + h - 1, x + w, y + h, color);
        g.fill(x + w - 1, y + h - l, x + w, y + h, color);
    }

    private static void sparkles(GuiGraphics g, int cx, int cy, int rw, int rh, int ticks, double a) {
        for (int i = 0; i < 14; i++) {
            double ph = (ticks * 0.07 + i * 0.9) % 6.283;
            double tw = Math.sin(ph);
            if (tw < 0.3) continue;
            int px = cx + (int) (Math.cos(i * 2.399) * rw);
            int py = cy + (int) (Math.sin(i * 2.399) * rh);
            int c = Gfx.alpha(i % 2 == 0 ? Gfx.GOLD : 0xFFFFFFFF, a * tw);
            g.fill(px - 1, py, px + 2, py + 1, c);
            g.fill(px, py - 1, px + 1, py + 2, c);
        }
    }

    /** New names slide in from the left for the first 350 ms. */
    private static int slide(long ageMs) {
        if (ageMs >= 350) return 0;
        return (int) ((1 - Gfx.ease(ageMs / 350.0)) * 60);
    }

    private static int mixDark(int c) {
        return Gfx.mix(c, 0xFF000000, 0.45);
    }

    // ───────────── arena (game + result) ─────────────

    /** {x, y, w, h} of the game arena including the user's offset, or null if the screen is too small. */
    public static int[] arenaRect(int sw, int sh, Config c) {
        int aw = Math.min(sw - 40, 620);
        int ah = Math.min(sh - 70, aw * 5 / 8);
        if (aw < 120 || ah < 90) return null;
        int ax = Math.max(0, Math.min((sw - aw) / 2 + c.arenaDX, sw - aw));
        int ay = Math.max(0, Math.min((sh - ah) / 2 + 6 + c.arenaDY, sh - ah));
        return new int[]{ax, ay, aw, ah};
    }

    private static void drawFeed(GuiGraphics g, Font f, Giveaway gw, int right, int y, double a) {
        int now = gw.sim.ticks();
        for (Sim.Feed fd : gw.sim.feedList) {
            int age = now - fd.tick;
            if (age > 110) continue;
            double fade = age < 80 ? 1.0 : Math.max(0, 1 - (age - 80) / 30.0);
            int w = f.width(fd.text) + 8;
            Gfx.rbox(g, right - w, y, w, 11, Gfx.alpha(0xCC070B14, a * fade));
            g.drawString(f, fd.text, right - w + 4, y + 2, Gfx.alpha(0xFFFFFFFF, a * fade), false);
            y += 12;
        }
    }

    private static void arena(GuiGraphics g, Font f, Giveaway gw, int sw, int sh) {
        int[] r = arenaRect(sw, sh, gw.cfg);
        if (r == null) return;
        int ax = r[0];
        int ay = r[1];
        int aw = r[2];
        int ah = r[3];
        double a = Gfx.ease((gw.phaseAge + gw.partial()) / 8.0);
        if (gw.phase == Giveaway.Phase.RESULT) a = 1;

        Gfx.panel(g, ax, ay, aw, ah, a, gw.cfg.hudOpacity);
        int top = ay + 17;
        int ih = ah - 18;

        // floor
        g.enableScissor(ax + 1, top, ax + aw - 1, ay + ah - 1);
        if (gw.sim != null) {
            gw.sim.floor(g, ax + 1, top, aw - 2, ih, a * (0.5 + 0.5 * gw.cfg.hudOpacity));
        } else {
            for (int ty = 0; ty < ih; ty += 16) {
                for (int tx = 0; tx < aw; tx += 16) {
                    boolean dark = ((tx / 16) + (ty / 16)) % 2 == 0;
                    g.fill(ax + tx, top + ty, ax + tx + 16, top + ty + 16,
                            Gfx.alpha(dark ? 0xFF0F1A2A : 0xFF121F31, a));
                }
            }
        }
        g.fillGradient(ax + 1, top, ax + aw - 1, top + 22, Gfx.alpha(0xAA000000, a), 0x00000000);
        g.fillGradient(ax + 1, ay + ah - 23, ax + aw - 1, ay + ah - 1, 0x00000000, Gfx.alpha(0xAA000000, a));
        int band = (int) ((gw.uiTicks * 3) % (aw + 120)) - 60;
        g.fill(ax + band, top, ax + band + 18, top + ih, Gfx.alpha(0x0AFFFFFF, a));
        g.disableScissor();

        // header
        Gfx.header(g, ax, ay, aw, 15, a);
        Gfx.shadow(g, f, "GIVEAWAY", ax + 8, ay + 4, Gfx.alpha(0xFFE2FCFF, a));
        Gfx.text(g, f, gw.lastModeName(), ax + 8 + f.width("GIVEAWAY") + 10, ay + 4, Gfx.alpha(Gfx.CYAN, a));
        if (gw.sim != null) {
            boolean game = gw.phase == Giveaway.Phase.GAME;
            String right = game ? gw.sim.status() : "finished";
            int rw = f.width(right) + 12;
            int clockW = game ? f.width(Gfx.clock(gw.sim.secondsLeft())) + 12 : 0;
            Gfx.rbox(g, ax + aw - rw - clockW - 6, ay + 3, rw, 10, 0xFF0B2F36);
            Gfx.text(g, f, right, ax + aw - rw - clockW, ay + 4, Gfx.WHITE);
            if (game) {
                Gfx.rbox(g, ax + aw - clockW - 4, ay + 3, clockW, 10, 0xFF0B2F36);
                Gfx.routline(g, ax + aw - clockW - 4, ay + 3, clockW, 10, Gfx.CYAN);
                Gfx.center(g, f, Gfx.clock(gw.sim.secondsLeft()), ax + aw - clockW / 2 - 4, ay + 4, Gfx.WHITE);
            }
        }

        if (gw.sim != null) gw.sim.render(g, f, ax + 1, top, aw - 2, ih);
        corners(g, ax + 3, top + 2, aw - 6, ih - 5, Gfx.alpha(Gfx.CYAN, 0.4 * a));
        if (gw.sim != null && gw.phase == Giveaway.Phase.GAME) {
            int pw = (int) ((aw - 2) * gw.sim.progress());
            g.fill(ax + 1, ay + ah - 3, ax + aw - 1, ay + ah - 1, Gfx.alpha(0xAA000000, a));
            if (pw > 0) {
                g.fill(ax + 1, ay + ah - 3, ax + 1 + pw, ay + ah - 1, Gfx.alpha(Gfx.CYAN, a));
                g.fill(ax + pw - 1, ay + ah - 3, ax + 1 + pw, ay + ah - 1, Gfx.alpha(Gfx.WHITE, a));
            }
        }
        if (gw.sim != null && gw.phase == Giveaway.Phase.GAME) drawFeed(g, f, gw, ax + aw - 5, top + 3, a);

        if (gw.phase == Giveaway.Phase.RESULT) {
            double fade = Gfx.ease(gw.phaseAge / 10.0);
            g.fill(ax + 1, top, ax + aw - 1, ay + ah - 1, Gfx.alpha(0xCC050810, fade));
            confetti(g, gw, ax, top, aw, ih);
            banner(g, f, gw, ax + aw / 2, top + ih / 2, ih, fade);
        }
    }

    private static void confetti(GuiGraphics g, Giveaway gw, int ax, int ay, int aw, int ah) {
        if (aw < 8 || ah < 8) return;
        for (int i = 0; i < 90; i++) {
            int speed = 1 + i % 3;
            int sway = (int) (Math.sin((gw.uiTicks + i * 17) * 0.12) * 5);
            int hx = (i * 7919) % Math.max(1, aw - 8) + sway;
            int hy = (gw.uiTicks * speed + i * 131) % Math.max(1, ah - 4);
            int cw = 2 + i % 2;
            int ch = 3 + i % 3;
            int col = Entry.paletteColor(i);
            g.fill(ax + 3 + Math.max(0, hx), ay + hy, ax + 3 + Math.max(0, hx) + cw, ay + hy + ch, col);
        }
    }

    private static void crown(GuiGraphics g, int cx, int y, int s, double a) {
        int w = 9 * s;
        int x = cx - w / 2;
        for (int r = 0; r < CROWN.length; r++) {
            for (int c = 0; c < 9; c++) {
                if (CROWN[r].charAt(c) != 'X') continue;
                int col = r < 2 ? Gfx.GOLD : Gfx.mix(Gfx.GOLD, 0xFFB57A00, (r - 1) / 3.0);
                g.fill(x + c * s, y + r * s, x + (c + 1) * s, y + (r + 1) * s, Gfx.alpha(col, a));
            }
        }
        // jewels
        g.fill(x + 4 * s, y + 3 * s, x + 5 * s, y + 4 * s, Gfx.alpha(Gfx.RED, a));
        g.fill(x + 2 * s, y + 3 * s, x + 3 * s, y + 4 * s, Gfx.alpha(Gfx.CYAN, a));
        g.fill(x + 6 * s, y + 3 * s, x + 7 * s, y + 4 * s, Gfx.alpha(Gfx.CYAN, a));
    }

    private static void banner(GuiGraphics g, Font f, Giveaway gw, int cx, int cy, int availH, double a) {
        boolean many = gw.lastWinners.size() > 1;
        String head = many ? "WINNERS" : "WINNER";
        float scale = availH > 170 ? 4f : 3f;
        int hw = Gfx.bigWidth(f, head, scale);
        int th = (int) (8 * scale);
        int lines = Math.min(gw.lastWinners.size(), 6);
        boolean prize = !gw.cfg.prize.isBlank();
        int crownS = scale > 3 ? 3 : 2;
        int crownH = CROWN.length * crownS;
        int total = crownH + 6 + th + 12 + lines * 15 + (prize ? 18 : 0);
        int top = cy - total / 2;

        // glow behind the title
        double glow = Gfx.pulse(gw.uiTicks, 0.15);
        int gh = th + 16;
        for (int i = 0; i < 4; i++) {
            Gfx.rbox(g, cx - hw / 2 - 14 - i * 3, top + crownH + 2 - i * 2, hw + 28 + i * 6, gh + i * 4,
                    Gfx.alpha(Gfx.GOLD, (0.05 + 0.05 * glow) * a));
        }

        sparkles(g, cx, top + crownH + th / 2, hw / 2 + 26, th / 2 + crownH / 2 + 8, gw.uiTicks, a);
        crown(g, cx, top, crownS, a);
        int ty = top + crownH + 6;
        Gfx.big(g, f, head, cx - hw / 2, ty, scale, Gfx.alpha(Gfx.GOLD, a), Gfx.alpha(0xFF6B4A00, a));

        int y = ty + th + 12;
        for (int i = 0; i < lines; i++) {
            String line = many ? (i + 1) + ". " + gw.lastWinners.get(i) : gw.lastWinners.get(i);
            int pw = f.width(line) + 18;
            int col = i == 0 ? Gfx.WHITE : 0xFFD0D6DE;
            Gfx.rbox(g, cx - pw / 2, y - 2, pw, 13, Gfx.alpha(i == 0 ? 0xFF2A3F52 : 0xFF1B2A38, a));
            Gfx.routline(g, cx - pw / 2, y - 2, pw, 13, Gfx.alpha(i == 0 ? Gfx.GOLD : Gfx.BORDER, a));
            g.drawString(f, line, cx - f.width(line) / 2, y + 1, Gfx.alpha(col, a), true);
            y += 15;
        }
        if (prize) {
            String p = "Prize: " + gw.cfg.prize;
            int pw = f.width(p) + 16;
            Gfx.rbox(g, cx - pw / 2, y + 2, pw, 13, Gfx.alpha(0xFF0B2F36, a));
            Gfx.routline(g, cx - pw / 2, y + 2, pw, 13, Gfx.alpha(Gfx.CYAN, a * 0.7));
            g.drawString(f, p, cx - f.width(p) / 2, y + 5, Gfx.alpha(Gfx.CYAN, a), false);
        }
    }

    private static void lastWinnerCard(GuiGraphics g, Font f, Giveaway gw, int sw, int sh) {
        int w = 240;
        int h = 130;
        int x = Math.max(0, Math.min((sw - w) / 2 + gw.cfg.arenaDX, sw - w));
        int y = Math.max(0, Math.min((sh - h) / 2 + gw.cfg.arenaDY, sh - h));
        Gfx.panel(g, x, y, w, h, 1.0);
        Gfx.header(g, x, y, w, 15, 1.0);
        Gfx.shadow(g, f, "LAST WINNER", x + 8, y + 4, 0xFFE2FCFF);
        if (gw.lastWinners.isEmpty()) {
            Gfx.center(g, f, "No winner yet", x + w / 2, y + h / 2, Gfx.GRAY);
            return;
        }
        g.enableScissor(x + 1, y + 17, x + w - 1, y + h - 1);
        confetti(g, gw, x, y + 17, w, h - 17);
        g.disableScissor();
        banner(g, f, gw, x + w / 2, y + 17 + (h - 17) / 2, h - 17, 1.0);
    }
}
