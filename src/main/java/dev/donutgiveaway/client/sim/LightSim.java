package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Everyone runs to the finish line on green and freezes on red. The doll takes people out. */
public final class LightSim extends EliminationSim {
    private boolean green = true;
    private int phaseTicks = 50;
    private final Actor doll = new Actor(new Entry("doll"));

    public LightSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        doll.x = 1.0;
        doll.y = 0.0;
        for (Actor a : actors) {
            a.x = -0.95 + rnd.nextDouble() * 0.1;
            a.y = rnd.nextDouble() * 1.7 - 0.85;
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    @Override
    protected void move() {
        if (--phaseTicks <= 0) {
            green = !green;
            phaseTicks = green ? 40 + rnd.nextInt(40) : 30 + rnd.nextInt(25);
        }
        if (!green) return;
        double p = Math.min(1.0, progress() * 1.05);
        for (Actor a : alive) {
            double target = -0.9 + 1.75 * Math.min(1.0, p * (0.78 + 0.3 * a.e.skill));
            a.x += (target - a.x) * 0.12 + (rnd.nextDouble() - 0.3) * 0.004;
            a.y += (rnd.nextDouble() - 0.5) * 0.006;
            a.y = Math.max(-0.9, Math.min(0.9, a.y));
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(rnd.nextInt(alive.size()));
        zap(doll, v, 0xFFFF4D4D);
        boom(v, 0xFFFF4D4D);
        return v;
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        int fx = X(0.88);
        for (int yy = oy + 4; yy < oy + oh - 4; yy += 6) {
            boolean a = ((yy - oy) / 6) % 2 == 0;
            g.fill(fx, yy, fx + 3, yy + 6, a ? 0xFFFFFFFF : 0xFF111111);
            g.fill(fx + 3, yy, fx + 6, yy + 6, a ? 0xFF111111 : 0xFFFFFFFF);
        }
        int sx = X(-0.97);
        g.fill(sx, oy + 4, sx + 1, oy + oh - 4, 0x66FFFFFF);
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        int dx = X(1.0);
        int dy = Y(0.0);
        int eye = green ? 0xFF46E070 : 0xFFFF3030;
        g.fill(dx - 4, dy - 14, dx + 4, dy - 6, 0xFFE8C9A0);
        g.fill(dx - 3, dy - 11, dx - 1, dy - 9, eye);
        g.fill(dx + 1, dy - 11, dx + 3, dy - 9, eye);
        g.fill(dx - 5, dy - 6, dx + 5, dy + 6, 0xFFE0762E);

        String t = green ? "GREEN LIGHT" : "RED LIGHT";
        int w = f.width(t) + 16;
        Gfx.rbox(g, cx - w / 2, oy + 4, w, 13, green ? 0xFF2FBF5A : 0xFFD83A3A);
        Gfx.center(g, f, t, cx, oy + 7, 0xFFFFFFFF);
    }

    @Override
    public String status() {
        return alive.size() + (green ? " running" : " frozen");
    }

    @Override
    protected String verb() {
        return "moved on red";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.sand(g, x, y, w, h, a);
    }

    @Override
    protected boolean separates() {
        return false;
    }
}
