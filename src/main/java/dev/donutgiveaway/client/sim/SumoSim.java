package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Everyone jostles on a ring that keeps shrinking. The outermost player gets shoved off. */
public final class SumoSim extends EliminationSim {
    public SumoSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double r = Math.sqrt(rnd.nextDouble()) * 0.8;
            a.x = Math.cos(ang) * r;
            a.y = Math.sin(ang) * r;
        }
    }

    private double platform() {
        return 0.95 - 0.5 * progress();
    }

    @Override
    protected double sepRadius() {
        return 0.07;
    }

    @Override
    protected void move() {
        double lim = platform() * 0.9;
        // charge at the nearest rival now and then
        for (Actor a : alive) {
            if (rnd.nextDouble() < 0.04) {
                Actor t = nearest(a, alive);
                if (t != null) impulse(a, (t.x - a.x) * 0.15, (t.y - a.y) * 0.15);
            }
        }
        for (Actor a : alive) {
            a.x += (rnd.nextDouble() - 0.5) * 0.05;
            a.y += (rnd.nextDouble() - 0.5) * 0.05;
            double d = Math.hypot(a.x, a.y);
            if (d > lim) {
                a.x *= lim / d;
                a.y *= lim / d;
            }
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = null;
        double best = -1;
        for (Actor a : alive) {
            double d = Math.hypot(a.x, a.y) + rnd.nextDouble() * 0.3;
            if (d > best) {
                best = d;
                v = a;
            }
        }
        double d = Math.hypot(v.x, v.y);
        double ux = d > 0.001 ? v.x / d : 1;
        double uy = d > 0.001 ? v.y / d : 0;
        v.x = ux * platform();
        v.y = uy * platform();
        boom(v, 0xFFFFD54A);
        return v;
    }

    @Override
    protected int ghostKind() {
        return FLING;
    }

    @Override
    protected String verb() {
        return "was shoved out";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.water(g, x, y, w, h, a, tick);
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        int r = (int) (platform() * radius);
        Draw.disc(g, cx, cy + 3, r + 2, 0x66000000);
        Draw.disc(g, cx, cy, r + 2, 0xFFB5543A);
        Draw.disc(g, cx, cy, r, 0xFF8A8F98);
        Draw.disc(g, cx, cy, Math.max(2, r - 4), 0xFF9EA4AE);
    }
}
