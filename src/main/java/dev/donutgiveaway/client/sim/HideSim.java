package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** One random entrant is the seeker and hunts the rest. The last hider found wins (the seeker can't win). */
public final class HideSim extends EliminationSim {
    private final Entry seeker;
    private final Actor seekerActor;
    private final List<double[]> walls = new ArrayList<>();
    private double seekX;
    private double seekY;
    private double aimX;
    private double aimY;

    public static HideSim create(List<Entry> entries, int seconds, int winners) {
        Entry seeker = entries.get(new Random().nextInt(entries.size()));
        List<Entry> hiders = new ArrayList<>(entries);
        hiders.remove(seeker);
        return new HideSim(entries, hiders, seeker, seconds, winners);
    }

    private HideSim(List<Entry> all, List<Entry> hiders, Entry seeker, int seconds, int winners) {
        super(all, hiders, seconds, winners);
        this.seeker = seeker;
        this.seekerActor = new Actor(seeker);
        for (int i = 0; i < 16; i++) {
            walls.add(new double[]{
                    rnd.nextDouble() * 1.7 - 0.9, rnd.nextDouble() * 1.5 - 0.8,
                    0.08 + rnd.nextDouble() * 0.14, 0.08 + rnd.nextDouble() * 0.12});
        }
        for (Actor a : actors) {
            double[] w = walls.get(rnd.nextInt(walls.size()));
            a.x = w[0] + rnd.nextDouble() * w[2];
            a.y = w[1] + w[3] + 0.04;
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    @Override
    protected void move() {
        seekX += (aimX - seekX) * 0.07;
        seekY += (aimY - seekY) * 0.07;
        for (Actor a : alive) {
            a.x += (rnd.nextDouble() - 0.5) * 0.003;
            a.y += (rnd.nextDouble() - 0.5) * 0.003;
        }
    }

    @Override
    protected Actor pickVictim() {
        seekerActor.x = seekX;
        seekerActor.y = seekY;
        Actor v = nearest(seekerActor, alive);
        if (v == null) v = alive.get(0);
        zap(seekerActor, v, 0xFFFF6B6B);
        boom(v, 0xFFFF6B6B);
        aimX = v.x;
        aimY = v.y;
        return v;
    }

    @Override
    protected void extraRanking() {
        ranking.add(seeker);
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        for (double[] w : walls) {
            int x1 = X(w[0]);
            int y1 = Y(w[1]);
            int x2 = X(w[0] + w[2]);
            int y2 = Y(w[1] + w[3]);
            g.fill(x1 + 2, y2, x2 + 2, y2 + 3, 0x55000000);
            Gfx.rbox(g, x1, y1, x2 - x1, y2 - y1, 0xFF2A3446);
            g.fill(x1 + 1, y1, x2 - 1, y1 + 2, 0xFF42526E);
            g.fill(x1 + 1, y2 - 2, x2 - 1, y2, 0xFF1F2736);
        }
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        int px = X(seekX);
        int py = Y(seekY);
        Draw.glowRing(g, px, py - 3, 10 + (tick % 10) / 3, 0xFFFF4D4D, 0.55);
        Draw.person(g, px, py, seeker, false);
        g.fill(px - 4, py - 9, px + 4, py - 8, 0xFFFF4D4D);
        Draw.tag(g, f, "SEEKER " + seeker.name, px, py - 20, 0xFFFF5C5C);
        if (tick < 60) Draw.tag(g, f, "Counting... " + (3 - tick / 20), px, py - 31, 0xFFFFD54A);
    }

    @Override
    public String status() {
        return alive.size() + " hiders left";
    }

    @Override
    protected String verb() {
        return "was found";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.planks(g, x, y, w, h, a);
    }

    @Override
    protected boolean separates() {
        return false;
    }
}
