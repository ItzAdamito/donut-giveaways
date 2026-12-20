package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Everyone wanders a circular arena while the red zone closes in. Fights and the zone thin the crowd. */
public final class BattleSim extends EliminationSim {

    public BattleSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            double r = Math.sqrt(rnd.nextDouble()) * 0.92;
            double t = rnd.nextDouble() * Math.PI * 2;
            a.x = Math.cos(t) * r;
            a.y = Math.sin(t) * r;
        }
    }

    private double zone() {
        return 0.97 * (1 - 0.92 * progress());
    }

    @Override
    protected void move() {
        double zr = zone();
        for (Actor a : alive) {
            double d = Math.hypot(a.x, a.y);
            if (d > zr && d > 0) {
                a.x -= a.x / d * 0.014;
                a.y -= a.y / d * 0.014;
            } else {
                a.x += (rnd.nextDouble() - 0.5) * 0.016;
                a.y += (rnd.nextDouble() - 0.5) * 0.016;
            }
            double dd = Math.hypot(a.x, a.y);
            if (dd > 0.98) {
                a.x *= 0.98 / dd;
                a.y *= 0.98 / dd;
            }
        }
    }

    @Override
    protected Actor pickVictim() {
        double zr = zone();
        Actor far = null;
        double fd = zr + 0.03;
        for (Actor a : alive) {
            double d = Math.hypot(a.x, a.y);
            if (d > fd) {
                fd = d;
                far = a;
            }
        }
        if (far != null && rnd.nextInt(3) > 0) {
            boom(far, 0xFFFF4D4D);
            return far;
        }
        Actor a = alive.get(rnd.nextInt(alive.size()));
        Actor b = nearest(a, alive);
        if (b == null) return a;
        Actor loser = rnd.nextBoolean() ? a : b;
        Actor winner = loser == a ? b : a;
        zap(winner, loser, 0xFFFF8A4C);
        boom(loser, 0xFFFFD54A);
        return loser;
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        int zr = (int) (zone() * radius);
        double pulse = 0.5 + 0.5 * Math.sin(tick * 0.2);
        // danger tint outside the safe zone, drawn as rings
        for (int r = zr + 2; r <= radius; r += 3) Draw.ring(g, cx, cy, r, Gfx.alpha(0xFFFF4D4D, 0.07));
        Draw.glowRing(g, cx, cy, radius, 0xFFFFFFFF, 0.35);
        Draw.glowRing(g, cx, cy, zr, 0xFFFF4D4D, 0.65 + 0.35 * pulse);
    }

    @Override
    protected String verb() {
        return "was eliminated";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.stone(g, x, y, w, h, a);
    }
}
