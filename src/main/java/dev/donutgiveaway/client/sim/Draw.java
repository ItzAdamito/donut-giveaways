package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Drawing helpers shared by the simulations. */
final class Draw {
    private Draw() {}

    /** Draws a person whose feet are at (fx, fy). */
    static void person(GuiGraphics g, int fx, int fy, Entry e, boolean dim) {
        Gfx.person(g, fx - 3, fy - 7, e, dim);
    }

    /** A rounded, translucent name label centred on cx; y is the top of the label. */
    static void tag(GuiGraphics g, Font f, String s, int cx, int y, int color) {
        int w = f.width(s);
        int x = cx - w / 2;
        Gfx.rbox(g, x - 3, y - 2, w + 6, 11, 0x99070B14);
        g.drawString(f, s, x, y, color, false);
    }

    static void line(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i++) {
            int x = x1 + dx * i / steps;
            int y = y1 + dy * i / steps;
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    /** A line with a soft glow around it. */
    static void glowLine(GuiGraphics g, int x1, int y1, int x2, int y2, int color, double a) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i++) {
            int x = x1 + dx * i / steps;
            int y = y1 + dy * i / steps;
            g.fill(x - 1, y - 1, x + 2, y + 2, Gfx.alpha(color, 0.25 * a));
            g.fill(x, y, x + 1, y + 1, Gfx.alpha(Gfx.mix(color, 0xFFFFFFFF, 0.5), a));
        }
    }

    static void ring(GuiGraphics g, int cx, int cy, int r, int color) {
        if (r < 1) return;
        int n = Math.max(24, (int) (r * 6.3));
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            int x = cx + (int) Math.round(Math.cos(a) * r);
            int y = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    /** A ring with a faint inner and outer halo. */
    static void glowRing(GuiGraphics g, int cx, int cy, int r, int color, double a) {
        ring(g, cx, cy, r - 1, Gfx.alpha(color, 0.18 * a));
        ring(g, cx, cy, r + 1, Gfx.alpha(color, 0.18 * a));
        ring(g, cx, cy, r, Gfx.alpha(color, a));
    }

    /** A filled circle. */
    static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
        if (r < 1) return;
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.round(Math.sqrt((double) r * r - (double) dy * dy));
            g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, color);
        }
    }

    static void drawFx(GuiGraphics g, Fx e, int x1, int y1, int x2, int y2) {
        double life = e.ttl / (double) Math.max(1, e.max);
        if (e.boom) {
            int r = (int) ((1 - life) * 18) + 3;
            glowRing(g, x1, y1, r, e.color, life);
            if (life > 0.5) g.fill(x1 - 2, y1 - 2, x1 + 2, y1 + 2, Gfx.alpha(0xFFFFFFFF, (life - 0.5) * 2));
        } else {
            glowLine(g, x1, y1, x2, y2, e.color, life);
        }
    }
}
