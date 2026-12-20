package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** The floor is lava and it keeps rising. Whoever it catches first is out. */
public final class LavaSim extends EliminationSim {
    public LavaSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            a.x = rnd.nextDouble() * 1.8 - 0.9;
            a.y = rnd.nextDouble() * 0.6 + 0.2;
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    /** Surface height in unit space: 1 = bottom, -1 = top. */
    private double lava() {
        return 1.0 - 1.75 * progress();
    }

    @Override
    protected void move() {
        double lv = lava();
        for (Actor a : alive) {
            a.x += (rnd.nextDouble() - 0.5) * 0.03;
            a.y += -0.004 + (rnd.nextDouble() - 0.5) * 0.02;
            if (a.y > lv - 0.05) a.y -= 0.01;
            a.x = Math.max(-0.95, Math.min(0.95, a.x));
            a.y = Math.max(-0.9, Math.min(0.95, a.y));
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(0);
        for (Actor a : alive) if (a.y > v.y) v = a;
        v.y = lava() + 0.03;
        boom(v, 0xFFFF7A1A);
        return v;
    }

    @Override
    protected String verb() {
        return "melted";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.cave(g, x, y, w, h, a);
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        int top = Y(lava());
        for (int x = ox; x < ox + ow; x += 3) {
            int wave = (int) Math.round(Math.sin((x + tick * 2) * 0.12) * 2);
            int y1 = top + wave;
            if (y1 >= oy + oh) continue;
            g.fill(x, Math.max(oy, y1), x + 3, oy + oh, 0xDDE8520F);
            g.fill(x, Math.max(oy, y1), x + 3, Math.max(oy, y1) + 2, 0xFFFFC04A);
        }
        for (int i = 0; i < 18; i++) {
            int bx = ox + (i * 53 + tick) % Math.max(1, ow);
            int by = Math.max(top + 6, oy) + (i * 29 + tick * 2) % Math.max(1, oy + oh - Math.max(top + 6, oy));
            if (by < oy + oh) g.fill(bx, by, bx + 2, by + 2, 0x99FFD27A);
        }
    }

    @Override
    public String status() {
        return alive.size() + " alive";
    }
}
