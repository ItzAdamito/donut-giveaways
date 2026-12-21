package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** A snow floor that melts away tile by tile. Anyone standing on a missing tile falls. */
public final class SpleefSim extends EliminationSim {
    private static final int COLS = 16;
    private static final int ROWS = 9;

    private final boolean[][] gone = new boolean[ROWS][COLS];
    /** Ticks until a cracked tile breaks (0 = intact). */
    private final int[][] crack = new int[ROWS][COLS];
    private int missing;

    public SpleefSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            a.x = rnd.nextDouble() * 1.8 - 0.9;
            a.y = rnd.nextDouble() * 1.6 - 0.8;
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    private int col(double x) {
        return Math.max(0, Math.min(COLS - 1, (int) ((x + 1) / 2 * COLS)));
    }

    private int row(double y) {
        return Math.max(0, Math.min(ROWS - 1, (int) ((y + 1) / 2 * ROWS)));
    }

    @Override
    protected void move() {
        int target = (int) (COLS * ROWS * 0.8 * progress());
        int guard = 0;
        int pending = 0;
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) if (crack[r][c] > 0) pending++;
        while (missing + pending < target && guard++ < 200) {
            pending++;
            int r = rnd.nextInt(ROWS);
            int c = rnd.nextInt(COLS);
            if (!gone[r][c] && crack[r][c] == 0) crack[r][c] = 14;
        }
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (crack[r][c] > 0 && --crack[r][c] == 0 && !gone[r][c]) {
                    gone[r][c] = true;
                    missing++;
                }
            }
        }
        for (Actor a : alive) {
            a.x += (rnd.nextDouble() - 0.5) * 0.04;
            a.y += (rnd.nextDouble() - 0.5) * 0.04;
            a.x = Math.max(-0.95, Math.min(0.95, a.x));
            a.y = Math.max(-0.92, Math.min(0.92, a.y));
        }
    }

    @Override
    protected Actor pickVictim() {
        for (Actor a : alive) {
            if (gone[row(a.y)][col(a.x)]) return a;
        }
        Actor v = alive.get(rnd.nextInt(alive.size()));
        int r = row(v.y);
        int c = col(v.x);
        if (!gone[r][c]) {
            gone[r][c] = true;
            missing++;
        }
        return v;
    }

    @Override
    protected int ghostKind() {
        return FALL;
    }

    @Override
    protected String verb() {
        return "fell";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.sky(g, x, y, w, h, a, tick);
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (gone[r][c]) continue;
                int x1 = X(-1 + 2.0 * c / COLS);
                int x2 = X(-1 + 2.0 * (c + 1) / COLS);
                int y1 = Y(-1 + 2.0 * r / ROWS);
                int y2 = Y(-1 + 2.0 * (r + 1) / ROWS);
                boolean alt = (r + c) % 2 == 0;
                g.fill(x1, y1, x2, y2, alt ? 0xFFEAF4FA : 0xFFDCEAF3);
                g.fill(x1, y2 - 2, x2, y2, 0xFFA9C3D3);
                g.fill(x1, y1, x2, y1 + 1, 0xFFFFFFFF);
                if (crack[r][c] > 0) {
                    int mx = (x1 + x2) / 2;
                    int my = (y1 + y2) / 2;
                    int shake = crack[r][c] % 2;
                    g.fill(mx - 4, my - 1 + shake, mx + 1, my + 1 + shake, 0xFF5B7A8C);
                    g.fill(mx, my, mx + 4, my + 2, 0xFF5B7A8C);
                    g.fill(mx - 1, my - 4, mx + 1, my, 0xFF5B7A8C);
                }
            }
        }
    }

    @Override
    public String status() {
        return alive.size() + " standing";
    }
}
