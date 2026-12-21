package dev.donutgiveaway.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

/** Drawing helpers: rounded boxes, shadows, gradients, pixel characters and a 3x5 pixel font. */
public final class Gfx {
    public static final int CYAN = 0xFF2FE6E6;
    public static final int CYAN_DARK = 0xFF0E8A94;
    public static final int TEAL = 0xFF16565C;
    public static final int NAVY = 0xEC0B1220;
    public static final int MAGENTA = 0xFFE75CFF;
    public static final int GOLD = 0xFFFFD54A;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFF9AA4B2;
    public static final int RED = 0xFFFF5C5C;
    public static final int BORDER = 0xFF1F5560;

    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static {
        put('0', "XXX", "X.X", "X.X", "X.X", "XXX");
        put('1', ".X.", "XX.", ".X.", ".X.", "XXX");
        put('2', "XXX", "..X", "XXX", "X..", "XXX");
        put('3', "XXX", "..X", "XXX", "..X", "XXX");
        put('4', "X.X", "X.X", "XXX", "..X", "..X");
        put('5', "XXX", "X..", "XXX", "..X", "XXX");
        put('6', "XXX", "X..", "XXX", "X.X", "XXX");
        put('7', "XXX", "..X", "..X", ".X.", ".X.");
        put('8', "XXX", "X.X", "XXX", "X.X", "XXX");
        put('9', "XXX", "X.X", "XXX", "..X", "XXX");
        put(':', ".", "X", ".", "X", ".");
        put('W', "X...X", "X...X", "X.X.X", "XX.XX", "X...X");
        put('I', "XXX", ".X.", ".X.", ".X.", "XXX");
        put('N', "X...X", "XX..X", "X.X.X", "X..XX", "X...X");
        put('E', "XXX", "X..", "XX.", "X..", "XXX");
        put('R', "XX.", "X.X", "XX.", "X.X", "X.X");
        put('S', "XXX", "X..", "XXX", "..X", "XXX");
        put('!', "X", "X", "X", ".", "X");
        put(' ', "..", "..", "..", "..", "..");
        put('-', "...", "...", "XXX", "...", "...");
        put('.', ".", ".", ".", ".", "X");
        put('\'', "X", "X", ".", ".", ".");
        put('A', ".X.", "X.X", "XXX", "X.X", "X.X");
        put('B', "XX.", "X.X", "XX.", "X.X", "XX.");
        put('C', ".XX", "X..", "X..", "X..", ".XX");
        put('D', "XX.", "X.X", "X.X", "X.X", "XX.");
        put('F', "XXX", "X..", "XX.", "X..", "X..");
        put('G', ".XX", "X..", "X.X", "X.X", ".XX");
        put('H', "X.X", "X.X", "XXX", "X.X", "X.X");
        put('J', "..X", "..X", "..X", "X.X", ".X.");
        put('K', "X.X", "X.X", "XX.", "X.X", "X.X");
        put('L', "X..", "X..", "X..", "X..", "XXX");
        put('M', "X...X", "XX.XX", "X.X.X", "X...X", "X...X");
        put('O', ".X.", "X.X", "X.X", "X.X", ".X.");
        put('P', "XX.", "X.X", "XX.", "X..", "X..");
        put('Q', ".X.", "X.X", "X.X", "XX.", ".XX");
        put('T', "XXX", ".X.", ".X.", ".X.", ".X.");
        put('U', "X.X", "X.X", "X.X", "X.X", "XXX");
        put('V', "X.X", "X.X", "X.X", "X.X", ".X.");
        put('X', "X.X", "X.X", ".X.", "X.X", "X.X");
        put('Y', "X.X", "X.X", ".X.", ".X.", ".X.");
        put('Z', "XXX", "..X", ".X.", "X..", "XXX");
    }

    private Gfx() {}

    private static void put(char c, String... rows) {
        GLYPHS.put(c, rows);
    }

    // ───────────── colour helpers ─────────────

    /** Multiplies the alpha of an ARGB colour. */
    public static int alpha(int argb, double mul) {
        int a = (int) Math.round(((argb >>> 24) & 0xFF) * Math.max(0, Math.min(1, mul)));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Blends two colours (t = 0 gives c1, t = 1 gives c2). */
    public static int mix(int c1, int c2, double t) {
        t = Math.max(0, Math.min(1, t));
        int a = (int) (((c1 >>> 24) & 0xFF) * (1 - t) + ((c2 >>> 24) & 0xFF) * t);
        int r = (int) (((c1 >> 16) & 0xFF) * (1 - t) + ((c2 >> 16) & 0xFF) * t);
        int gg = (int) (((c1 >> 8) & 0xFF) * (1 - t) + ((c2 >> 8) & 0xFF) * t);
        int b = (int) ((c1 & 0xFF) * (1 - t) + (c2 & 0xFF) * t);
        return (a << 24) | (r << 16) | (gg << 8) | b;
    }

    public static double ease(double t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - Math.pow(1 - t, 3);
    }

    public static double pulse(int ticks, double speed) {
        return 0.5 + 0.5 * Math.sin(ticks * speed);
    }

    // ───────────── shapes ─────────────

    public static void box(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    public static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** Filled rectangle with notched (rounded) corners. */
    public static void rbox(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w < 4 || h < 4) {
            box(g, x, y, w, h, color);
            return;
        }
        g.fill(x + 1, y, x + w - 1, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    public static void routline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 1, y, x + w - 1, y + 1, color);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    public static void vgrad(GuiGraphics g, int x, int y, int w, int h, int top, int bottom) {
        g.fillGradient(x, y, x + w, y + h, top, bottom);
    }

    /** Square beveled box: light top/left edge, dark bottom/right edge (like a vanilla button). */
    public static void bevel(GuiGraphics g, int x, int y, int w, int h, int face, int hi, int lo) {
        g.fill(x, y, x + w, y + h, lo);
        g.fill(x, y, x + w - 1, y + h - 1, hi);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, face);
    }

    /** Dark panel with a black outline, a cyan border, drop shadow and a top highlight. a = opacity. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h, double a) {
        panel(g, x, y, w, h, a, 1.0);
    }

    /** Same, but with a see-through body (opacity 0.35..1) so the game world shows behind the HUD. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h, double a, double opacity) {
        g.fill(x + 3, y + 3, x + w + 3, y + h + 3, alpha(0x55000000, a * (0.4 + 0.6 * opacity)));
        g.fill(x, y, x + w, y + h, alpha(0xFF000000, a * (0.5 + 0.5 * opacity)));
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, alpha(BORDER, a));
        g.fillGradient(x + 2, y + 2, x + w - 2, y + h - 2, alpha(0xFF101A2C, a * opacity), alpha(0xFF070D18, a * opacity));
        g.fill(x + 2, y + 2, x + w - 2, y + 3, alpha(0x22FFFFFF, a));
    }

    /** Teal title strip inside a panel (inset by the 2px frame). */
    public static void header(GuiGraphics g, int x, int y, int w, int h, double a) {
        vgrad(g, x + 2, y + 2, w - 4, h - 2, alpha(0xFF2A939B, a), alpha(0xFF145A62, a));
        g.fill(x + 2, y + h, x + w - 2, y + h + 1, alpha(CYAN, a * 0.6));
    }

    /** Vanilla-style beveled button; top/bottom set the face colour (mixed), hover brightens it. */
    public static void button(GuiGraphics g, int x, int y, int w, int h, boolean hover, int top, int bottom) {
        int face = mix(top, bottom, 0.5);
        if (hover) face = mix(face, WHITE, 0.18);
        g.fill(x, y, x + w, y + h, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, mix(face, 0xFF000000, 0.5));
        g.fill(x + 1, y + 1, x + w - 2, y + h - 2, mix(face, WHITE, 0.45));
        g.fillGradient(x + 2, y + 2, x + w - 2, y + h - 2, mix(face, WHITE, 0.14), mix(face, 0xFF000000, 0.16));
    }

    /** A 9x9 pixel donut with pink frosting and sprinkles. */
    public static void donut(GuiGraphics g, int x, int y, int s) {
        String[] m = {
                "..XXXXX..",
                ".XXXXXXX.",
                "XXXXXXXXX",
                "XXXX.XXXX",
                "XXX...XXX",
                "XXXX.XXXX",
                "XXXXXXXXX",
                ".XXXXXXX.",
                "..XXXXX.."};
        int[] sprinkle = {0xFFFFFFFF, 0xFF2FE6E6, 0xFFFFD54A, 0xFF7B61FF};
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (m[r].charAt(c) != 'X') continue;
                boolean inner = r > 0 && c > 0 && r < 8 && c < 8
                        && m[r - 1].charAt(c) == 'X' && m[r + 1].charAt(c) == 'X'
                        && m[r].charAt(c - 1) == 'X' && m[r].charAt(c + 1) == 'X';
                int col = inner ? 0xFFFF7EB6 : 0xFFD9A066;
                if (inner && (c * 7 + r * 3) % 5 == 0) col = sprinkle[(c + r) % 4];
                g.fill(x + c * s, y + r * s, x + (c + 1) * s, y + (r + 1) * s, col);
            }
        }
    }

    /** A cyan accent bar followed by an uppercase section label. */
    public static void section(GuiGraphics g, Font f, String label, int x, int y) {
        g.fill(x, y - 1, x + 2, y + 8, CYAN);
        g.fill(x + 2, y - 1, x + 3, y + 8, CYAN_DARK);
        g.drawString(f, label, x + 6, y, CYAN, true);
    }

    /** A soft darker card with a thin border, used to group controls. */
    public static void card(GuiGraphics g, int x, int y, int w, int h) {
        rbox(g, x, y, w, h, 0x40000000);
        routline(g, x, y, w, h, 0xFF16303A);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x0DFFFFFF);
    }

    // ───────────── text ─────────────

    public static void text(GuiGraphics g, Font f, String s, int x, int y, int color) {
        g.drawString(f, s, x, y, color, true);
    }

    public static void shadow(GuiGraphics g, Font f, String s, int x, int y, int color) {
        g.drawString(f, s, x, y, color, true);
    }

    public static void right(GuiGraphics g, Font f, String s, int rightX, int y, int color) {
        g.drawString(f, s, rightX - f.width(s), y, color, true);
    }

    public static void center(GuiGraphics g, Font f, String s, int cx, int y, int color) {
        g.drawString(f, s, cx - f.width(s) / 2, y, color, true);
    }

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ───────────── pixel font ─────────────

    public static int pixelWidth(String s, int scale) {
        int w = 0;
        for (char c : s.toCharArray()) {
            String[] rows = GLYPHS.get(c);
            if (rows != null) w += (rows[0].length() + 1) * scale;
        }
        return Math.max(0, w - scale);
    }

    public static int pixelText(GuiGraphics g, String s, int x, int y, int scale, int color) {
        int cx = x;
        for (char c : s.toCharArray()) {
            String[] rows = GLYPHS.get(c);
            if (rows == null) continue;
            for (int r = 0; r < rows.length; r++) {
                for (int col = 0; col < rows[r].length(); col++) {
                    if (rows[r].charAt(col) == 'X') {
                        g.fill(cx + col * scale, y + r * scale, cx + (col + 1) * scale, y + (r + 1) * scale, color);
                    }
                }
            }
            cx += (rows[0].length() + 1) * scale;
        }
        return cx - x - scale;
    }

    /** Pixel text with an outline and a chunky drop shadow, for titles. */
    public static void pixelTitle(GuiGraphics g, String s, int x, int y, int scale, int color, int dark) {
        pixelText(g, s, x, y + scale / 2 + 1, scale, dark);
        pixelText(g, s, x - 1, y, scale, dark);
        pixelText(g, s, x + 1, y, scale, dark);
        pixelText(g, s, x, y - 1, scale, dark);
        pixelText(g, s, x, y, scale, color);
    }

    /** The real Minecraft font drawn scaled up, with a hard drop shadow. */
    public static void big(GuiGraphics g, Font f, String s, int x, int y, float scale, int color, int shadow) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) x, (float) y);
        pose.scale(scale, scale);
        g.drawString(f, s, 1, 1, shadow, false);
        g.drawString(f, s, 0, 0, color, false);
        pose.popMatrix();
    }

    public static int bigWidth(Font f, String s, float scale) {
        return (int) Math.ceil(f.width(s) * scale);
    }

    public static String clock(int seconds) {
        seconds = Math.max(0, seconds);
        return (seconds / 60) + ":" + String.format("%02d", seconds % 60);
    }

    // ───────────── pixel character ─────────────

    /** A 6x9 pixel person with hair, eyes, shading, a ground shadow and a little walking bob. */
    public static void person(GuiGraphics g, int x, int y, Entry e, boolean dim) {
        int ground = y + 9;
        g.fill(x, ground, x + 6, ground + 1, 0x55000000);
        g.fill(x + 1, ground + 1, x + 5, ground + 2, 0x33000000);

        int bob = dim ? 0 : (((Giveaway.get().uiTicks / 5) + e.name.length()) % 2 == 0 ? 0 : -1);
        y += bob;

        int skin = dim ? 0xFF555B66 : e.skin;
        int body = dim ? 0xFF444A55 : e.body;
        int legs = dim ? 0xFF343944 : e.legs;
        int hair = mix(legs, 0xFF000000, 0.45);
        int light = mix(body, WHITE, 0.28);

        g.fill(x + 1, y, x + 5, y + 1, hair);
        g.fill(x + 1, y + 1, x + 5, y + 4, skin);
        g.fill(x + 2, y + 2, x + 3, y + 3, 0xFF1A1F2B);
        g.fill(x + 4, y + 2, x + 5, y + 3, 0xFF1A1F2B);
        g.fill(x, y + 4, x + 6, y + 7, body);
        g.fill(x + 1, y + 4, x + 2, y + 6, light);
        g.fill(x, y + 6, x + 6, y + 7, mix(body, 0xFF000000, 0.25));
        g.fill(x + 1, y + 7, x + 3, y + 9, legs);
        g.fill(x + 3, y + 7, x + 5, y + 9, legs);
    }
}
