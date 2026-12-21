package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Giveaway;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** A crowd passes a bomb to its nearest neighbour; when it blows, the holder is out. */
public final class BombSim extends EliminationSim {
    private Actor holder;
    private int passTimer;

    public BombSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        for (Actor a : actors) {
            double r = Math.sqrt(rnd.nextDouble()) * 0.78;
            double t = rnd.nextDouble() * Math.PI * 2;
            a.x = Math.cos(t) * r;
            a.y = Math.sin(t) * r;
        }
        holder = actors.get(rnd.nextInt(actors.size()));
    }

    @Override
    protected void move() {
        for (Actor a : alive) {
            a.x += (rnd.nextDouble() - 0.5) * 0.02;
            a.y += (rnd.nextDouble() - 0.5) * 0.02;
            double d = Math.hypot(a.x, a.y);
            if (d > 0.82) {
                a.x *= 0.82 / d;
                a.y *= 0.82 / d;
            }
        }
        if (++passTimer >= 26 && holder != null && alive.size() > 1) {
            passTimer = 0;
            Actor next = nearest(holder, alive);
            if (next != null) {
                zap(holder, next, 0xFFFFD54A);
                holder = next;
            }
        }
    }

    @Override
    protected Actor pickVictim() {
        if (holder == null || !holder.alive) holder = alive.get(rnd.nextInt(alive.size()));
        boom(holder, 0xFFFF7043);
        return holder;
    }

    @Override
    protected void onOut(Actor a) {
        if (a == holder) {
            holder = alive.isEmpty() ? null : alive.get(rnd.nextInt(alive.size()));
            passTimer = 0;
        }
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        Draw.glowRing(g, cx, cy, (int) (radius * 0.9), 0xFFFFFFFF, 0.2);
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        if (holder == null || !holder.alive) return;
        float t = tick == 0 ? 1f : Giveaway.get().partial();
        int px = X(holder.px + (holder.x - holder.px) * t);
        int py = Y(holder.py + (holder.y - holder.py) * t);
        boolean flash = (tick / 3) % 2 == 0;
        Draw.glowRing(g, px, py - 3, 9 + (tick % 8) / 2, 0xFFFF5C5C, 0.7);
        Draw.tag(g, f, holder.e.name, px, py - 17, 0xFFFF5C5C);
        // the bomb floating above the holder's head
        int by = py - 29;
        g.fill(px - 3, by, px + 3, by + 6, 0xFF14181F);
        g.fill(px - 2, by - 1, px + 2, by, 0xFF14181F);
        g.fill(px - 2, by + 1, px - 1, by + 2, 0xFF5A6578);
        g.fill(px, by - 4, px + 1, by - 1, 0xFF8A8F99);
        g.fill(px + 1, by - 5, px + 3, by - 3, flash ? 0xFFFFD54A : 0xFFFF7043);
    }

    @Override
    public String status() {
        return alive.size() + " alive";
    }

    @Override
    protected String verb() {
        return "blew up";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.metal(g, x, y, w, h, a);
    }

    @Override
    protected boolean separates() {
        return false;
    }
}
