package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.GuiGraphics;

/** The background of each game. All methods draw into the rectangle (x, y, w, h); a = fade-in opacity. */
public final class Floors {
    private Floors() {}

    public static int hash(int x, int y) {
        int n = x * 73856093 ^ y * 19349663;
        n ^= n >>> 13;
        n *= 0x5bd1e995;
        n ^= n >>> 15;
        return n & 0xFF;
    }

    public static void checker(GuiGraphics g, int x, int y, int w, int h, int size, int c1, int c2, double a) {
        for (int ty = 0; ty < h; ty += size) {
            for (int tx = 0; tx < w; tx += size) {
                boolean even = ((tx / size) + (ty / size)) % 2 == 0;
                g.fill(x + tx, y + ty, x + tx + size, y + ty + size, Gfx.alpha(even ? c1 : c2, a));
            }
        }
    }

    /** Wooden floor boards. */
    public static void planks(GuiGraphics g, int x, int y, int w, int h, double a) {
        int row = 0;
        for (int ty = 0; ty < h; ty += 14, row++) {
            g.fill(x, y + ty, x + w, y + ty + 14, Gfx.alpha(row % 2 == 0 ? 0xFF5A3A1F : 0xFF52341B, a));
            g.fill(x, y + ty + 13, x + w, y + ty + 14, Gfx.alpha(0xFF2E1C0C, a));
            for (int tx = (row * 23) % 60; tx < w; tx += 60) {
                g.fill(x + tx, y + ty, x + tx + 1, y + ty + 13, Gfx.alpha(0xFF2E1C0C, a));
            }
        }
    }

    /** Mown grass with light and dark stripes. */
    public static void grass(GuiGraphics g, int x, int y, int w, int h, double a) {
        for (int tx = 0; tx < w; tx += 36) {
            g.fill(x + tx, y, x + tx + 36, y + h, Gfx.alpha((tx / 36) % 2 == 0 ? 0xFF2F7D32 : 0xFF286B2B, a));
        }
        for (int i = 0; i < 70; i++) {
            int gx = x + hash(i, 3) * w / 255;
            int gy = y + hash(i, 5) * h / 255;
            g.fill(gx, gy, gx + 1, gy + 3, Gfx.alpha(0xFF1F5A22, a));
        }
    }

    public static void water(GuiGraphics g, int x, int y, int w, int h, double a, int t) {
        g.fillGradient(x, y, x + w, y + h, Gfx.alpha(0xFF1F78C2, a), Gfx.alpha(0xFF0C3A6E, a));
        int row = 0;
        for (int ty = 6; ty < h; ty += 14, row++) {
            int off = (t * (1 + row % 3) / 2) % 24;
            for (int tx = -24 + off + (row % 2) * 12; tx < w; tx += 24) {
                if (tx < 0 || tx + 6 > w) continue;
                g.fill(x + tx, y + ty, x + tx + 6, y + ty + 1, Gfx.alpha(0x44FFFFFF, a));
            }
        }
    }

    public static void sky(GuiGraphics g, int x, int y, int w, int h, double a, int t) {
        g.fillGradient(x, y, x + w, y + h, Gfx.alpha(0xFF4FA8F0, a), Gfx.alpha(0xFFBFE6FF, a));
        for (int i = 0; i < 7; i++) {
            int span = w + 120;
            int cx = (i * 130 + span - (t * (1 + i % 2)) % span) % span - 60;
            int cy = 16 + hash(i, 11) * (h - 40) / 255;
            int col = Gfx.alpha(0xFFFFFFFF, a * 0.85);
            g.fill(x + cx, y + cy + 4, x + cx + 40, y + cy + 12, col);
            g.fill(x + cx + 8, y + cy, x + cx + 30, y + cy + 6, col);
            g.fill(x + cx + 22, y + cy + 2, x + cx + 50, y + cy + 10, col);
        }
    }

    public static void sand(GuiGraphics g, int x, int y, int w, int h, double a) {
        g.fill(x, y, x + w, y + h, Gfx.alpha(0xFFC9A66B, a));
        for (int ty = 0; ty < h; ty += 6) {
            for (int tx = 0; tx < w; tx += 6) {
                int v = hash(tx, ty);
                if (v < 40) g.fill(x + tx, y + ty, x + tx + 2, y + ty + 2, Gfx.alpha(0xFFB08F55, a));
                else if (v > 245) g.fill(x + tx, y + ty, x + tx + 2, y + ty + 1, Gfx.alpha(0xFFE3C98E, a));
            }
        }
    }

    /** A dark void with twinkling stars. */
    public static void voidBg(GuiGraphics g, int x, int y, int w, int h, double a, int t) {
        g.fillGradient(x, y, x + w, y + h, Gfx.alpha(0xFF1A0E36, a), Gfx.alpha(0xFF05030F, a));
        for (int i = 0; i < 70; i++) {
            if ((t / 6 + i) % 5 == 0) continue;
            int sx = x + hash(i, 7) * w / 255;
            int sy = y + hash(i, 9) * h / 255;
            g.fill(sx, sy, sx + 1, sy + 1, Gfx.alpha(0xFFCFD6FF, a * 0.8));
        }
    }

    public static void carpet(GuiGraphics g, int x, int y, int w, int h, double a) {
        checker(g, x, y, w, h, 24, 0xFF5E1520, 0xFF6A1A27, a);
        for (int ty = 0; ty < h; ty += 24) {
            for (int tx = 0; tx < w; tx += 24) {
                g.fill(x + tx, y + ty, x + tx + 2, y + ty + 2, Gfx.alpha(0xFFB8902E, a * 0.7));
            }
        }
    }

    /** Yellow Backrooms wallpaper with fluorescent light panels. */
    public static void wallpaper(GuiGraphics g, int x, int y, int w, int h, double a) {
        g.fill(x, y, x + w, y + h, Gfx.alpha(0xFFB59B3A, a));
        for (int tx = 0; tx < w; tx += 20) g.fill(x + tx, y, x + tx + 10, y + h, Gfx.alpha(0xFFA98F30, a));
        for (int ty = 20; ty < h; ty += 70) {
            for (int tx = 30; tx < w; tx += 90) {
                g.fill(x + tx, y + ty, x + tx + 28, y + ty + 14, Gfx.alpha(0x30FFFFFF, a));
                g.fill(x + tx + 2, y + ty + 2, x + tx + 26, y + ty + 12, Gfx.alpha(0x30FFFFE0, a));
            }
        }
    }

    public static void stone(GuiGraphics g, int x, int y, int w, int h, double a) {
        for (int ty = 0; ty < h; ty += 24) {
            for (int tx = 0; tx < w; tx += 24) {
                int v = 0x38 + hash(tx, ty) % 14;
                int col = 0xFF000000 | (v << 16) | (v << 8) | (v + 6);
                g.fill(x + tx, y + ty, x + tx + 24, y + ty + 24, Gfx.alpha(col, a));
                g.fill(x + tx, y + ty + 23, x + tx + 24, y + ty + 24, Gfx.alpha(0xFF1A1D22, a));
                g.fill(x + tx + 23, y + ty, x + tx + 24, y + ty + 24, Gfx.alpha(0xFF1A1D22, a));
            }
        }
    }

    /** Industrial grating with hazard stripes along the top and bottom. */
    public static void metal(GuiGraphics g, int x, int y, int w, int h, double a) {
        checker(g, x, y, w, h, 20, 0xFF1E232B, 0xFF232932, a);
        for (int tx = 0; tx < w; tx += 16) {
            int c = (tx / 16) % 2 == 0 ? 0xFFE0B020 : 0xFF14161A;
            g.fill(x + tx, y, x + tx + 16, y + 6, Gfx.alpha(c, a));
            g.fill(x + tx, y + h - 6, x + tx + 16, y + h, Gfx.alpha(c, a));
        }
    }

    /** A night graveyard with a moon and grass tufts. */
    public static void graveyard(GuiGraphics g, int x, int y, int w, int h, double a) {
        g.fillGradient(x, y, x + w, y + h, Gfx.alpha(0xFF0B1620, a), Gfx.alpha(0xFF173320, a));
        int mx = x + w - 70;
        int my = y + 42;
        Draw.disc(g, mx, my, 26, Gfx.alpha(0xFFE8E4C8, a * 0.10));
        Draw.disc(g, mx, my, 21, Gfx.alpha(0xFFE8E4C8, a * 0.15));
        Draw.disc(g, mx, my, 17, Gfx.alpha(0xFFEDE9CF, a));
        Draw.disc(g, mx - 5, my - 3, 3, Gfx.alpha(0xFFD3CFB2, a));
        for (int i = 0; i < 110; i++) {
            int gx = x + hash(i, 13) * w / 255;
            int gy = y + 30 + hash(i, 17) * (h - 30) / 255;
            g.fill(gx, gy, gx + 1, gy + 4, Gfx.alpha(0xFF0F2A14, a));
            g.fill(gx + 2, gy + 1, gx + 3, gy + 4, Gfx.alpha(0xFF0F2A14, a));
        }
    }

    /** A casino stage with colourful chaser lights and spotlight beams. */
    public static void casino(GuiGraphics g, int x, int y, int w, int h, double a, int t) {
        g.fillGradient(x, y, x + w, y + h, Gfx.alpha(0xFF24104A, a), Gfx.alpha(0xFF0A0F2E, a));
        for (int i = 0; i < 6; i++) {
            int bx = x + w * (2 * i + 1) / 12;
            g.fill(bx - 10, y, bx + 10, y + h, Gfx.alpha(0xFFFFD54A, a * 0.05));
            g.fill(bx - 4, y, bx + 4, y + h, Gfx.alpha(0xFFFFD54A, a * 0.05));
        }
        int[] cols = {0xFFFF5C5C, 0xFFFFD54A, 0xFF46E070, 0xFF2FE6E6, 0xFFE75CFF};
        for (int tx = 6, i = 0; tx < w; tx += 20, i++) {
            boolean on = (i + t / 5) % 3 == 0;
            int c = on ? cols[i % cols.length] : 0xFF3A3050;
            g.fill(x + tx, y + 4, x + tx + 4, y + 8, Gfx.alpha(c, a));
            g.fill(x + tx, y + h - 8, x + tx + 4, y + h - 4, Gfx.alpha(c, a));
        }
    }

    public static void cave(GuiGraphics g, int x, int y, int w, int h, double a) {
        g.fillGradient(x, y, x + w, y + h, Gfx.alpha(0xFF23232C, a), Gfx.alpha(0xFF0C0C11, a));
        for (int ty = 0; ty < h; ty += 8) {
            for (int tx = 0; tx < w; tx += 8) {
                if (hash(tx, ty) < 28) g.fill(x + tx, y + ty, x + tx + 3, y + ty + 3, Gfx.alpha(0xFF3A3A46, a));
            }
        }
    }

    /** A small preview of a game's background, picked by Mode ordinal. Clipped to its own rectangle. */
    public static void preview(GuiGraphics g, int mode, int x, int y, int w, int h, int t) {
        g.enableScissor(x, y, x + w, y + h);
        switch (mode) {
            case 0 -> casino(g, x, y, w, h, 1.0, t);
            case 1, 11 -> water(g, x, y, w, h, 1.0, t);
            case 2 -> stone(g, x, y, w, h, 1.0);
            case 3, 17 -> planks(g, x, y, w, h, 1.0);
            case 4 -> metal(g, x, y, w, h, 1.0);
            case 5, 13 -> grass(g, x, y, w, h, 1.0);
            case 6 -> wallpaper(g, x, y, w, h, 1.0);
            case 7 -> graveyard(g, x, y, w, h, 1.0);
            case 8 -> sand(g, x, y, w, h, 1.0);
            case 9 -> voidBg(g, x, y, w, h, 1.0, t);
            case 10 -> carpet(g, x, y, w, h, 1.0);
            case 12, 14 -> sky(g, x, y, w, h, 1.0, t);
            case 15, 18 -> cave(g, x, y, w, h, 1.0);
            case 16 -> checker(g, x, y, w, h, 14, 0xFF8FA3AF, 0xFF9FB2BD, 1.0);
            default -> checker(g, x, y, w, h, 16, 0xFF0F1A2A, 0xFF121F31, 1.0);
        }
        g.disableScissor();
    }
}
