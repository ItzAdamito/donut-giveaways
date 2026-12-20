package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** A zombie horde shambles across a graveyard. Everyone who gets caught turns into a zombie too. */
public final class ZombieSim extends EliminationSim {
    private static final int MAX_ZOMBIES = 160;

    /** x, y, wobble phase. */
    private final List<double[]> zombies = new ArrayList<>();
    private final double[][] graves = new double[14][3];

    public ZombieSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double r = Math.sqrt(rnd.nextDouble()) * 0.6;
            a.x = Math.cos(ang) * r;
            a.y = Math.sin(ang) * r;
        }
        int start = Math.min(MAX_ZOMBIES, 3 + actors.size() / 10);
        for (int i = 0; i < start; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            zombies.add(new double[]{Math.cos(ang) * 1.0, Math.sin(ang) * 1.0, rnd.nextDouble() * 6});
        }
        for (double[] gr : graves) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double r = 0.55 + rnd.nextDouble() * 0.4;
            gr[0] = Math.cos(ang) * r;
            gr[1] = Math.sin(ang) * r;
            gr[2] = rnd.nextDouble();
        }
    }

    @Override
    protected void move() {
        for (double[] z : zombies) {
            Actor t = null;
            double bd = Double.MAX_VALUE;
            for (Actor a : alive) {
                double dx = a.x - z[0];
                double dy = a.y - z[1];
                double d = dx * dx + dy * dy;
                if (d < bd) {
                    bd = d;
                    t = a;
                }
            }
            if (t == null) continue;
            double d = Math.sqrt(bd);
            if (d > 0.001) {
                z[0] += (t.x - z[0]) / d * 0.007;
                z[1] += (t.y - z[1]) / d * 0.007;
            }
            z[2] += 0.3;
        }
        for (Actor a : alive) {
            double fx = 0;
            double fy = 0;
            for (double[] z : zombies) {
                double dx = a.x - z[0];
                double dy = a.y - z[1];
                double d2 = dx * dx + dy * dy;
                if (d2 < 0.09 && d2 > 1e-6) {
                    double d = Math.sqrt(d2);
                    fx += dx / d * (0.3 - d);
                    fy += dy / d * (0.3 - d);
                }
            }
            a.x += fx * 0.05 + (rnd.nextDouble() - 0.5) * 0.02;
            a.y += fy * 0.05 + (rnd.nextDouble() - 0.5) * 0.02;
            double d = Math.hypot(a.x, a.y);
            if (d > 0.93) {
                a.x *= 0.93 / d;
                a.y *= 0.93 / d;
            }
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(rnd.nextInt(alive.size()));
        if (!zombies.isEmpty()) {
            double[] z = zombies.get(rnd.nextInt(zombies.size()));
            double bd = Double.MAX_VALUE;
            for (Actor a : alive) {
                double d = Math.hypot(a.x - z[0], a.y - z[1]);
                if (d < bd) {
                    bd = d;
                    v = a;
                }
            }
            z[0] = v.x + 0.04;
            z[1] = v.y;
        }
        boom(v, 0xFF6BCB4A);
        return v;
    }

    @Override
    protected void onOut(Actor a) {
        if (zombies.size() < MAX_ZOMBIES) zombies.add(new double[]{a.x, a.y, rnd.nextDouble() * 6});
    }

    @Override
    protected int ghostKind() {
        return NONE;
    }

    @Override
    protected String verb() {
        return "was infected";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.graveyard(g, x, y, w, h, a);
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        for (double[] gr : graves) {
            int px = X(gr[0]);
            int py = Y(gr[1]);
            g.fill(px - 4, py - 9, px + 4, py + 1, 0xFF6B7280);
            g.fill(px - 3, py - 11, px + 3, py - 9, 0xFF6B7280);
            g.fill(px - 4, py - 9, px - 3, py + 1, 0xFF8A93A3);
            g.fill(px - 1, py - 8, px + 1, py - 4, 0xFF4B5563);
            g.fill(px - 3, py - 6, px + 3, py - 5, 0xFF4B5563);
            g.fill(px - 5, py + 1, px + 5, py + 2, 0xFF1F2A14);
        }
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        for (double[] z : zombies) {
            int px = X(z[0]);
            int py = Y(z[1]);
            int sway = (int) Math.round(Math.sin(z[2]) * 1.2);
            int leg = ((int) z[2]) % 2;
            g.fill(px - 3 + sway, py - 7, px + 3 + sway, py - 2, 0xFF2E6B7A);
            g.fill(px - 3 + sway, py - 13, px + 3 + sway, py - 7, 0xFF5FA24A);
            g.fill(px - 2 + sway, py - 11, px - 1 + sway, py - 10, 0xFF1A1A1A);
            g.fill(px + 1 + sway, py - 11, px + 2 + sway, py - 10, 0xFF1A1A1A);
            g.fill(px + 3 + sway, py - 9, px + 8 + sway, py - 7, 0xFF5FA24A);
            g.fill(px - 2, py - 2, px, py + leg, 0xFF2A3A6B);
            g.fill(px + 1, py - 2, px + 3, py + 1 - leg, 0xFF2A3A6B);
        }
    }

    @Override
    public String status() {
        return alive.size() + " alive · " + zombies.size() + " zombies";
    }
}
