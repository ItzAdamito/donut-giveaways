package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Dodgeball on a gym floor. Balls fly in from the edges; whoever gets hit is out. */
public final class DodgeSim extends EliminationSim {
    public DodgeSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            a.x = rnd.nextDouble() * 1.7 - 0.85;
            a.y = rnd.nextDouble() * 1.6 - 0.8;
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    @Override
    protected void move() {
        for (Actor a : alive) {
            if (rnd.nextDouble() < 0.08) {
                a.tx = (rnd.nextDouble() - 0.5) * 0.06;
                a.ty = (rnd.nextDouble() - 0.5) * 0.05;
            }
            a.x = Math.max(-0.92, Math.min(0.92, a.x + a.tx));
            a.y = Math.max(-0.88, Math.min(0.88, a.y + a.ty));
        }
        // balls that miss
        if (tick % 12 == 0 && !alive.isEmpty()) {
            Actor t = alive.get(rnd.nextInt(alive.size()));
            Actor from = new Actor(t.e);
            from.x = rnd.nextBoolean() ? -1 : 1;
            from.y = rnd.nextDouble() * 1.6 - 0.8;
            Actor miss = new Actor(t.e);
            miss.x = t.x + (rnd.nextDouble() - 0.5) * 0.4;
            miss.y = t.y + 0.25;
            zap(from, miss, 0x88FF8A4C);
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(rnd.nextInt(alive.size()));
        Actor from = new Actor(v.e);
        from.x = v.x < 0 ? -1 : 1;
        from.y = v.y + (rnd.nextDouble() - 0.5) * 0.3;
        zap(from, v, 0xFFFF5C5C);
        boom(v, 0xFFFF8A4C);
        return v;
    }

    @Override
    protected int ghostKind() {
        return FLING;
    }

    @Override
    protected String verb() {
        return "got hit";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.planks(g, x, y, w, h, a);
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        g.fill(cx - 1, oy + 4, cx + 1, oy + oh - 4, 0x88FFFFFF);
        g.fill(ox + 4, oy + 4, ox + ow - 4, oy + 5, 0x66FFFFFF);
        g.fill(ox + 4, oy + oh - 5, ox + ow - 4, oy + oh - 4, 0x66FFFFFF);
        g.fill(ox + 4, oy + 4, ox + 5, oy + oh - 4, 0x66FFFFFF);
        g.fill(ox + ow - 5, oy + 4, ox + ow - 4, oy + oh - 4, 0x66FFFFFF);
        g.fill(cx - 6, cy - 6, cx + 6, cy + 6, 0x33FFFFFF);
    }
}
