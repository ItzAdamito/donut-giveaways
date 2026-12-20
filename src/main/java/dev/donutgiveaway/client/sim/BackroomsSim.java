package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Yellow corridors, buzzing lights and a few tall things that only show up when the lights flicker. */
public final class BackroomsSim extends EliminationSim {
    /** x, y, targetX, targetY */
    private final List<double[]> monsters = new ArrayList<>();
    private final List<double[]> walls = new ArrayList<>();
    private int flash;

    public BackroomsSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        // long corridor walls
        for (int i = 0; i < 7; i++) {
            double y = -0.75 + i * 0.25;
            double len = 0.5 + rnd.nextDouble() * 0.8;
            double x = rnd.nextDouble() * (1.8 - len) - 0.9;
            walls.add(new double[]{x, y, len, 0.035});
        }
        for (int i = 0; i < 5; i++) {
            walls.add(new double[]{rnd.nextDouble() * 1.7 - 0.85, rnd.nextDouble() * 1.4 - 0.7, 0.035, 0.25 + rnd.nextDouble() * 0.2});
        }
        for (Actor a : actors) {
            a.x = rnd.nextDouble() * 1.7 - 0.85;
            a.y = rnd.nextDouble() * 1.5 - 0.75;
            a.tx = a.x;
            a.ty = a.y;
        }
        int m = Math.min(4, 2 + actors.size() / 40);
        for (int i = 0; i < m; i++) {
            monsters.add(new double[]{rnd.nextBoolean() ? -1 : 1, rnd.nextDouble() * 1.4 - 0.7, 0, 0});
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    @Override
    protected void move() {
        if (flash > 0) flash--;
        if (rnd.nextDouble() < 0.02) flash = 5;
        for (Actor a : alive) {
            if (rnd.nextDouble() < 0.03 || Math.hypot(a.tx - a.x, a.ty - a.y) < 0.03) {
                a.tx = rnd.nextDouble() * 1.8 - 0.9;
                a.ty = rnd.nextDouble() * 1.6 - 0.8;
            }
            a.x += Math.signum(a.tx - a.x) * Math.min(0.012, Math.abs(a.tx - a.x));
            a.y += Math.signum(a.ty - a.y) * Math.min(0.012, Math.abs(a.ty - a.y));
        }
        for (double[] m : monsters) {
            Actor t = null;
            double bd = Double.MAX_VALUE;
            for (Actor a : alive) {
                double d = Math.hypot(a.x - m[0], a.y - m[1]);
                if (d < bd) {
                    bd = d;
                    t = a;
                }
            }
            if (t == null) continue;
            double d = Math.max(0.001, bd);
            m[0] += (t.x - m[0]) / d * 0.009;
            m[1] += (t.y - m[1]) / d * 0.009;
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(rnd.nextInt(alive.size()));
        if (!monsters.isEmpty()) {
            double[] m = monsters.get(rnd.nextInt(monsters.size()));
            double bd = Double.MAX_VALUE;
            for (Actor a : alive) {
                double d = Math.hypot(a.x - m[0], a.y - m[1]);
                if (d < bd) {
                    bd = d;
                    v = a;
                }
            }
            m[0] = v.x - 0.05;
            m[1] = v.y;
        }
        flash = 12;
        boom(v, 0xFFFF3B3B);
        return v;
    }

    @Override
    protected String verb() {
        return "was caught";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.wallpaper(g, x, y, w, h, a);
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        for (double[] wl : walls) {
            int x1 = X(wl[0]);
            int y1 = Y(wl[1]);
            int x2 = X(wl[0] + wl[2]);
            int y2 = Y(wl[1] + wl[3]);
            g.fill(x1, y1 + 3, x2, y2 + 3, 0x66000000);
            g.fill(x1, y1, x2, y2, 0xFF8C7A1E);
            g.fill(x1, y1, x2, y1 + 1, 0xFFC9B53A);
        }
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        boolean lit = flash > 0 || tick % 70 < 6;
        for (double[] m : monsters) {
            int px = X(m[0]);
            int py = Y(m[1]);
            double vis = lit ? 1.0 : 0.18;
            int body = Gfx.alpha(0xFF060606, vis);
            g.fill(px - 3, py - 26, px + 3, py - 4, body);
            g.fill(px - 6, py - 22, px - 3, py - 8, body);
            g.fill(px + 3, py - 22, px + 6, py - 8, body);
            g.fill(px - 3, py - 4, px - 1, py + 1, body);
            g.fill(px + 1, py - 4, px + 3, py + 1, body);
            g.fill(px - 2, py - 23, px - 1, py - 21, Gfx.alpha(0xFFFF2020, Math.max(vis, 0.5)));
            g.fill(px + 1, py - 23, px + 2, py - 21, Gfx.alpha(0xFFFF2020, Math.max(vis, 0.5)));
        }
        // darkness, strobing when the lights act up
        int dark = flash > 0 ? (flash % 2 == 0 ? 0x88000000 : 0x14000000) : 0x33000000;
        g.fill(ox, oy, ox + ow, oy + oh, dark);
    }

    @Override
    public String status() {
        return alive.size() + " alive";
    }
}
