package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Everybody is desperate. One by one they can't hold it any longer. The last one still holding wins. */
public final class LastPoopSim extends EliminationSim {
    private final List<double[]> piles = new ArrayList<>();

    public LastPoopSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            a.x = rnd.nextDouble() * 1.8 - 0.9;
            a.y = rnd.nextDouble() * 1.1 - 0.9;
            a.tx = rnd.nextDouble() * 6.28;
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    @Override
    protected void move() {
        double desperate = progress();
        for (Actor a : alive) {
            a.tx += 0.4 + desperate;
            double jig = 0.004 + 0.02 * desperate;
            a.x += Math.sin(a.tx) * jig + (rnd.nextDouble() - 0.5) * 0.01;
            a.y += Math.cos(a.tx * 0.7) * jig * 0.5 + (rnd.nextDouble() - 0.5) * 0.01;
            a.x = Math.max(-0.95, Math.min(0.95, a.x));
            a.y = Math.max(-0.95, Math.min(0.55, a.y));
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(rnd.nextInt(alive.size()));
        boom(v, 0xFF8B5A2B);
        return v;
    }

    @Override
    protected void onOut(Actor a) {
        if (piles.size() < 60) piles.add(new double[]{a.x, a.y});
    }

    @Override
    protected String verb() {
        return "couldn't hold it";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.checker(g, x, y, w, h, 14, 0xFF8FA3AF, 0xFF9FB2BD, a);
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        // a row of stalls and toilets along the bottom
        int n = 7;
        int y1 = Y(0.78);
        for (int i = 0; i < n; i++) {
            int x1 = X(-0.95 + 1.9 * i / n) + 3;
            int x2 = X(-0.95 + 1.9 * (i + 1) / n) - 3;
            int mid = (x1 + x2) / 2;
            g.fill(x1, y1 - 14, x2, oy + oh, 0xFF5E7381);
            g.fill(x1, y1 - 14, x2, y1 - 12, 0xFF7E95A4);
            g.fill(mid - 5, y1 + 4, mid + 5, y1 + 11, 0xFFF4F7FA);
            g.fill(mid - 4, y1 - 2, mid + 4, y1 + 4, 0xFFE3E9EE);
            g.fill(mid - 3, y1 + 5, mid + 3, y1 + 8, 0xFF3B6EA8);
        }
        for (double[] p : piles) {
            int px = X(p[0]);
            int py = Y(p[1]);
            g.fill(px - 3, py - 1, px + 4, py + 1, 0xFF5A3A1A);
            g.fill(px - 2, py - 3, px + 3, py - 1, 0xFF6B4423);
            g.fill(px - 1, py - 5, px + 2, py - 3, 0xFF7B5230);
        }
    }

    @Override
    public String status() {
        return alive.size() + " still holding it";
    }
}
