package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Everyone circles the chairs. When the music stops, someone is out. */
public final class ChairsSim extends EliminationSim {
    private int pause;

    public ChairsSim(List<Entry> entries, int seconds, int winners) {
        super(entries, entries, seconds, winners);
        int n = actors.size();
        for (int i = 0; i < n; i++) {
            Actor a = actors.get(i);
            a.tx = Math.PI * 2 * i / n;
            place(a);
        }
    }

    private static void place(Actor a) {
        a.x = Math.cos(a.tx) * 0.72;
        a.y = Math.sin(a.tx) * 0.72;
    }

    @Override
    protected void move() {
        if (pause > 0) {
            pause--;
            return;
        }
        for (Actor a : alive) {
            a.tx += 0.035;
            place(a);
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor v = alive.get(rnd.nextInt(alive.size()));
        boom(v, 0xFFFFD54A);
        pause = 16;
        return v;
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        Draw.glowRing(g, cx, cy, (int) (radius * 0.72), 0xFFFFFFFF, 0.12);
        int chairs = Math.min(48, Math.max(1, alive.size() - 1));
        for (int i = 0; i < chairs; i++) {
            double t = Math.PI * 2 * i / chairs + 0.3;
            int px = cx + (int) (Math.cos(t) * radius * 0.48);
            int py = cy + (int) (Math.sin(t) * radius * 0.48);
            g.fill(px - 3, py - 3, px + 3, py + 3, 0xFF8A5A2B);
            g.fill(px - 3, py - 3, px + 3, py - 1, 0xFFB5803F);
        }
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        boolean stopped = pause > 0;
        Gfx.center(g, f, stopped ? "MUSIC STOPPED!" : "Music playing", cx, cy - 4,
                stopped ? 0xFFFF5C5C : 0xFFE2FCFF);
    }

    @Override
    public String status() {
        return alive.size() + " in the game";
    }

    @Override
    protected String verb() {
        return "lost the chair";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.carpet(g, x, y, w, h, a);
    }

    @Override
    protected boolean separates() {
        return false;
    }
}
