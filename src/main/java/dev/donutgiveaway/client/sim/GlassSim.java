package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** A bridge of glass pane pairs. The leader of the line steps on a wrong pane and falls; the line moves up. */
public final class GlassSim extends EliminationSim {
    private static final int COLS = 10;
    private static final double SPAN = 1.8 / COLS;

    private final boolean[] safeTop = new boolean[COLS];
    private final boolean[] broken = new boolean[COLS];

    public GlassSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (int i = 0; i < COLS; i++) safeTop[i] = rnd.nextBoolean();
        for (int i = 0; i < actors.size(); i++) {
            Actor a = actors.get(i);
            a.x = -0.95;
            a.y = ((i % 5) - 2) * 0.12;
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    private static int colAt(double x) {
        int c = (int) Math.floor((x + 0.9) / SPAN);
        return Math.max(0, Math.min(COLS - 1, c));
    }

    @Override
    protected void move() {
        double lead = -0.7 + 1.55 * progress();
        int i = 0;
        for (Actor a : alive) {
            double fx = Math.max(-0.97, lead - 0.026 * (i / 3));
            double fy;
            if (fx < -0.9) {
                fy = ((i % 5) - 2) * 0.12;
            } else {
                fy = (safeTop[colAt(fx)] ? -0.3 : 0.3) + ((i % 3) - 1) * 0.05;
            }
            a.x += (fx - a.x) * 0.1;
            a.y += (fy - a.y) * 0.1;
            i++;
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(0);
        broken[colAt(v.x)] = true;
        boom(v, 0xFFAEE8FF);
        return v;
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        g.fill(X(-1.0), oy + 6, X(-0.9), oy + oh - 6, 0xFF2A3446);
        g.fill(X(0.9), oy + 6, X(1.0), oy + oh - 6, 0xFF2A3446);
        for (int i = 0; i < COLS; i++) {
            int x1 = X(-0.9 + i * SPAN) + 2;
            int x2 = X(-0.9 + (i + 1) * SPAN) - 2;
            for (int lane = 0; lane < 2; lane++) {
                int yc = Y(lane == 0 ? -0.3 : 0.3);
                int y1 = yc - 20;
                int y2 = yc + 20;
                boolean safe = (lane == 0) == safeTop[i];
                if (broken[i] && !safe) {
                    g.fill(x1, y1, x1 + 3, y2, 0x55AEE8FF);
                    g.fill(x2 - 3, y1, x2, y2, 0x55AEE8FF);
                } else {
                    g.fill(x1, y1, x2, y2, 0x44AEE8FF);
                    Gfx.outline(g, x1, y1, x2 - x1, y2 - y1, 0x88FFFFFF);
                }
            }
        }
    }

    @Override
    public String status() {
        return alive.size() + " on the bridge";
    }

    @Override
    protected int ghostKind() {
        return FALL;
    }

    @Override
    protected String verb() {
        return "fell through";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.voidBg(g, x, y, w, h, a, tick);
    }

    @Override
    protected boolean separates() {
        return false;
    }
}
