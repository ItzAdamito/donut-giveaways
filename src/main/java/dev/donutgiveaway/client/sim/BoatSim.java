package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/**
 * A race from left to right. The race stops as soon as the winners have crossed the line.
 * The theme decides the look: boats, horses, elytra gliders or minecarts.
 */
public final class BoatSim extends Sim {
    public enum Theme { BOAT, HORSE, ELYTRA, CART }

    private final Theme theme;
    private final List<Actor> racers = new ArrayList<>();
    private final List<Actor> finished = new ArrayList<>();
    private final List<Actor> leaders = new ArrayList<>();
    private int stopTimer;

    public BoatSim(List<Entry> entries, int seconds, int winners) {
        this(entries, seconds, winners, Theme.BOAT);
    }

    public BoatSim(List<Entry> entries, int seconds, int winners, Theme theme) {
        super(entries, seconds, winners);
        this.theme = theme;
        int n = entries.size();
        for (int i = 0; i < n; i++) {
            Actor a = new Actor(entries.get(i));
            a.x = 0;
            a.y = n <= 10 ? (i + 0.5) / n : rnd.nextDouble();
            a.tx = (0.95 + 0.1 * a.e.skill) / (1.15 * total);
            racers.add(a);
        }
        leaders.addAll(racers);
    }

    @Override
    public void update() {
        if (done) return;
        tick++;
        double front = 0;
        for (Actor a : racers) front = Math.max(front, a.x);
        for (Actor a : racers) {
            if (a.x >= 1) continue;
            // random boosts (ty) and stumbles (score)
            if (a.ty > 0) a.ty--;
            else if (rnd.nextDouble() < (a.x < front - 0.1 ? 0.03 : 0.012)) {
                a.ty = 18 + rnd.nextInt(30);
                if (rnd.nextDouble() < 0.25) feed(a.e.name + " boosts!");
            }
            if (a.score > 0) a.score--;
            else if (a.x >= front - 0.02 && rnd.nextDouble() < 0.02) a.score = 15 + rnd.nextInt(20);
            double speed = a.tx * (0.7 + rnd.nextDouble() * 0.6);
            speed *= 1 + 1.2 * Math.max(0, front - a.x);
            if (a.ty > 0) speed *= 2.4;
            if (a.score > 0) speed *= 0.35;
            // slipstream: sitting right behind someone gives a free speed-up
            for (Actor o : racers) {
                double gap = o.x - a.x;
                if (o != a && gap > 0.005 && gap < 0.06 && Math.abs(o.y - a.y) < (racers.size() > 10 ? 0.05 : 0.2)) {
                    speed *= 1.18;
                    break;
                }
            }
            // acceleration: speed changes gradually, so boosts ramp up and fade out
            a.vx += (speed - a.vx) * 0.14;
            a.x += a.vx;
            if (a.x >= 1) {
                a.x = 1;
                finished.add(a);
                feed(a.e.name + " finished #" + finished.size());
            }
        }
        if (racers.size() > 10) spreadLanes();
        if (tick % 4 == 0) {
            Actor before = leaders.get(0);
            leaders.sort((p, q) -> Double.compare(q.x, p.x));
            if (leaders.get(0) != before && finished.isEmpty() && tick > 40) {
                feed(leaders.get(0).e.name + " takes the lead!");
            }
        }
        if (stopTimer == 0 && finished.size() >= winners) stopTimer = 36;
        boolean over = (stopTimer > 0 && --stopTimer == 0) || finished.size() == racers.size() || tick >= total + 60;
        if (over) {
            ranking.clear();
            for (Actor a : finished) ranking.add(a.e);
            List<Actor> rest = new ArrayList<>(racers);
            rest.removeAll(finished);
            rest.sort((p, q) -> Double.compare(q.x, p.x));
            for (Actor a : rest) ranking.add(a.e);
            done = true;
        }
    }

    /** With many racers, neighbours drift apart sideways so they don't stack on top of each other. */
    private void spreadLanes() {
        for (Actor a : racers) {
            if (a.x >= 1) continue;
            for (Actor b : racers) {
                if (b == a || b.x >= 1) continue;
                if (Math.abs(b.x - a.x) < 0.03 && Math.abs(b.y - a.y) < 0.05) {
                    a.y += a.y >= b.y ? 0.004 : -0.004;
                }
            }
            a.y = Math.max(0.02, Math.min(0.98, a.y));
        }
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        switch (theme) {
            case BOAT -> Floors.water(g, x, y, w, h, a, tick);
            case HORSE -> Floors.grass(g, x, y, w, h, a);
            case ELYTRA -> Floors.sky(g, x, y, w, h, a, tick);
            case CART -> Floors.cave(g, x, y, w, h, a);
        }
    }

    @Override
    public void render(GuiGraphics g, Font f, int x, int y, int w, int h) {
        int x0 = x + 10;
        int tw = w - 40;
        int top = y + 8;
        int th = h - 24;

        if (racers.size() <= 10) {
            for (int i = 1; i < racers.size(); i++) {
                int ly = top + (int) (th * (double) i / racers.size());
                g.fill(x + 2, ly, x + w - 2, ly + 1, 0x22FFFFFF);
            }
        }

        int fx = x0 + tw + 8;
        for (int yy = top; yy < top + th; yy += 4) {
            boolean a = ((yy - top) / 4) % 2 == 0;
            g.fill(fx, yy, fx + 3, yy + 4, a ? 0xFFFFFFFF : 0xFF111111);
            g.fill(fx + 3, yy, fx + 6, yy + 4, a ? 0xFF111111 : 0xFFFFFFFF);
        }

        for (Actor a : racers) {
            int px = x0 + (int) (a.x * tw);
            int py = top + (int) (a.y * (th - 10)) + 6;
            drawRacer(g, a, px, py, a.x < 1);
        }
        for (int i = 0; i < Math.min(6, leaders.size()); i++) {
            Actor a = leaders.get(i);
            int px = x0 + (int) (a.x * tw);
            int py = top + (int) (a.y * (th - 10)) + 6;
            Draw.tag(g, f, (i + 1) + ". " + a.e.name, Math.min(px + 5, x + w - 44), py - 14,
                    i == 0 ? Gfx.GOLD : 0xFFFFFFFF);
        }
    }

    private void drawRacer(GuiGraphics g, Actor a, int px, int py, boolean moving) {
        if (moving && a.ty > 0) {
            int fl = tick % 2;
            g.fill(px - 8 - fl * 2, py + 2, px - 1, py + 5, 0xCCFFB02E);
            g.fill(px - 5 - fl * 2, py + 3, px - 1, py + 4, 0xFFFFF3B0);
        }
        switch (theme) {
            case BOAT -> {
                if (moving) {
                    for (int k = 1; k <= 3; k++) {
                        g.fill(px - 4 - k * 4, py + 5 + (k % 2), px - 2 - k * 4, py + 6 + (k % 2),
                                Gfx.alpha(0xFFFFFFFF, 0.35 - k * 0.09));
                    }
                }
                py += moving ? ((tick / 3 + a.e.name.length()) % 2) : 0;
                int hull = Gfx.mix(a.e.body, 0xFF000000, 0.15);
                g.fill(px, py + 3, px + 10, py + 6, hull);
                g.fill(px + 1, py + 6, px + 9, py + 7, Gfx.mix(hull, 0xFF000000, 0.35));
                g.fill(px + 10, py + 3, px + 11, py + 4, hull);
                g.fill(px, py + 3, px + 10, py + 4, Gfx.mix(hull, 0xFFFFFFFF, 0.25));
                g.fill(px + 4, py - 3, px + 5, py + 3, 0xFFDDE3EA);
                g.fill(px + 5, py - 3, px + 9, py + 2, Gfx.mix(a.e.legs, 0xFFFFFFFF, 0.55));
                g.fill(px + 2, py + 1, px + 4, py + 3, a.e.skin);
            }
            case HORSE -> {
                int leg = moving ? (tick / 3 + a.e.name.length()) % 2 : 0;
                g.fill(px - 2, py + 1, px, py + 4, 0xFF3A2410);
                g.fill(px, py + 1, px + 11, py + 6, 0xFF8B5A2B);
                g.fill(px, py + 1, px + 11, py + 2, 0xFFA8733A);
                g.fill(px + 10, py - 1, px + 14, py + 3, 0xFF8B5A2B);
                g.fill(px + 13, py, px + 14, py + 1, 0xFF111111);
                g.fill(px + 1, py + 6, px + 3, py + 9 - leg, 0xFF5A3A1A);
                g.fill(px + 4, py + 6, px + 6, py + 8 + leg, 0xFF5A3A1A);
                g.fill(px + 7, py + 6, px + 9, py + 9 - leg, 0xFF5A3A1A);
                g.fill(px + 9, py + 6, px + 11, py + 8 + leg, 0xFF5A3A1A);
                g.fill(px + 4, py - 4, px + 8, py + 1, a.e.body);
                g.fill(px + 4, py - 7, px + 8, py - 4, a.e.skin);
                g.fill(px + 4, py - 8, px + 8, py - 6, a.e.legs);
            }
            case ELYTRA -> {
                int fl = moving ? (tick / 4 + a.e.name.length()) % 2 : 0;
                int wing = Gfx.mix(a.e.body, 0xFF9AA4B2, 0.5);
                if (moving) {
                    for (int k = 1; k <= 3; k++) {
                        g.fill(px - 3 - k * 4, py + 1, px - 1 - k * 4, py + 2, Gfx.alpha(0xFFFFFFFF, 0.5 - k * 0.12));
                    }
                }
                g.fill(px - 2, py - 3 - fl, px + 5, py + 1, wing);
                g.fill(px - 2, py + 3, px + 5, py + 7 + fl, wing);
                g.fill(px, py, px + 9, py + 3, a.e.body);
                g.fill(px + 8, py - 1, px + 12, py + 3, a.e.skin);
                g.fill(px - 3, py + 1, px, py + 3, a.e.legs);
            }
            case CART -> {
                g.fill(px, py + 1, px + 12, py + 7, 0xFF6B7280);
                g.fill(px, py + 1, px + 12, py + 2, 0xFF9CA3AF);
                g.fill(px + 1, py + 2, px + 11, py + 4, 0xFF374151);
                g.fill(px + 2, py + 7, px + 4, py + 9, 0xFF111111);
                g.fill(px + 8, py + 7, px + 10, py + 9, 0xFF111111);
                g.fill(px + 4, py - 3, px + 8, py + 1, a.e.skin);
                g.fill(px + 4, py - 4, px + 8, py - 2, a.e.body);
                if (moving && tick % 2 == 0) g.fill(px - 2, py + 8, px, py + 9, 0xFFFFD54A);
            }
        }
    }

    @Override
    public String status() {
        if (!finished.isEmpty()) return "finish line!";
        return leaders.isEmpty() ? "go!" : leaders.get(0).e.name + " leads";
    }
}
