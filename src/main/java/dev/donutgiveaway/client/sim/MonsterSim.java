package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Backrooms / Zombie Apocalypse: monsters hunt the crowd, who run away. Last survivor wins. */
public final class MonsterSim extends EliminationSim {
    private final boolean zombie;
    private final List<Actor> monsters = new ArrayList<>();
    private final List<double[]> walls = new ArrayList<>();

    public static MonsterSim backrooms(List<Entry> entries, int seconds, int winners) {
        return new MonsterSim(entries, seconds, winners, false);
    }

    public static MonsterSim zombies(List<Entry> entries, int seconds, int winners) {
        return new MonsterSim(entries, seconds, winners, true);
    }

    private MonsterSim(List<Entry> entries, int seconds, int winners, boolean zombie) {
        super(entries, entries, seconds, winners);
        this.zombie = zombie;
        int n = Math.max(2, Math.min(6, entries.size() / 12 + 2));
        for (int i = 0; i < n; i++) {
            Actor m = new Actor(new Entry("monster"));
            m.x = rnd.nextBoolean() ? -0.95 : 0.95;
            m.y = rnd.nextDouble() * 1.6 - 0.8;
            m.tx = m.x;
            m.ty = m.y;
            monsters.add(m);
        }
        for (Actor a : actors) {
            a.x = rnd.nextDouble() * 1.6 - 0.8;
            a.y = rnd.nextDouble() * 1.5 - 0.75;
        }
        for (int i = 0; i < 14; i++) {
            walls.add(new double[]{
                    rnd.nextDouble() * 1.7 - 0.9, rnd.nextDouble() * 1.5 - 0.8,
                    0.06 + rnd.nextDouble() * 0.14, 0.06 + rnd.nextDouble() * 0.12});
        }
    }

    @Override
    protected boolean rectMode() {
        return true;
    }

    @Override
    protected void move() {
        for (Actor m : monsters) {
            if (tick % 25 == 0 && !alive.isEmpty()) {
                Actor t = nearest(m, alive);
                if (t != null) {
                    m.tx = t.x;
                    m.ty = t.y;
                }
            }
            m.x += (m.tx - m.x) * 0.05;
            m.y += (m.ty - m.y) * 0.05;
        }
        for (Actor a : alive) {
            Actor m = nearest(a, monsters);
            double dx = 0;
            double dy = 0;
            if (m != null) {
                double ddx = a.x - m.x;
                double ddy = a.y - m.y;
                double d = Math.hypot(ddx, ddy);
                if (d < 0.3 && d > 0) {
                    dx = ddx / d * 0.014;
                    dy = ddy / d * 0.014;
                }
            }
            a.x += dx + (rnd.nextDouble() - 0.5) * 0.012;
            a.y += dy + (rnd.nextDouble() - 0.5) * 0.012;
            a.x = Math.max(-0.95, Math.min(0.95, a.x));
            a.y = Math.max(-0.9, Math.min(0.9, a.y));
        }
    }

    @Override
    protected Actor pickVictim() {
        Actor m = monsters.get(rnd.nextInt(monsters.size()));
        Actor v = nearest(m, alive);
        if (v == null) v = alive.get(0);
        zap(m, v, 0xFFFF4D4D);
        boom(v, 0xFFFF4D4D);
        m.x = m.x * 0.4 + v.x * 0.6;
        m.y = m.y * 0.4 + v.y * 0.6;
        m.tx = v.x;
        m.ty = v.y;
        return v;
    }

    @Override
    protected void backdrop(GuiGraphics g, Font f) {
        g.fill(ox, oy, ox + ow, oy + oh, zombie ? 0x1840A030 : 0x20FFE066);
        for (double[] w : walls) {
            int x1 = X(w[0]);
            int y1 = Y(w[1]);
            int x2 = X(w[0] + w[2]);
            int y2 = Y(w[1] + w[3]);
            g.fill(x1 + 2, y2, x2 + 2, y2 + 3, 0x55000000);
            g.fill(x1, y1, x2, y2, zombie ? 0xFF2A3A30 : 0xFF4A4226);
            g.fill(x1, y1, x2, y1 + 2, zombie ? 0xFF3F5A48 : 0xFF6B6038);
        }
    }

    @Override
    protected void overlay(GuiGraphics g, Font f) {
        for (Actor m : monsters) {
            int px = X(m.x);
            int py = Y(m.y);
            Draw.glowRing(g, px, py - 6, 11 + (tick % 12) / 3, 0xFFFF2020, 0.6);
            if (zombie) {
                g.fill(px - 3, py - 15, px + 3, py - 9, 0xFF6FA35A);
                g.fill(px - 2, py - 13, px - 1, py - 12, 0xFFFF3030);
                g.fill(px + 1, py - 13, px + 2, py - 12, 0xFFFF3030);
                g.fill(px - 4, py - 9, px + 4, py - 1, 0xFF2F5D8A);
                g.fill(px - 9, py - 8, px + 9, py - 6, 0xFF6FA35A);
                g.fill(px - 3, py - 1, px + 3, py + 2, 0xFF22384F);
            } else {
                g.fill(px - 3, py - 18, px + 3, py + 1, 0xFF050505);
                g.fill(px - 6, py - 12, px + 6, py - 10, 0xFF050505);
                g.fill(px - 2, py - 15, px - 1, py - 13, 0xFFFF2020);
                g.fill(px + 1, py - 15, px + 2, py - 13, 0xFFFF2020);
            }
        }
    }

    @Override
    public String status() {
        return alive.size() + (zombie ? " survivors" : " alive");
    }
}
