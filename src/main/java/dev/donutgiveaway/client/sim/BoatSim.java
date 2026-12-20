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
            a.tx = (0.9 + 0.3 * a.e.skill) / (0.95 * total);
            racers.add(a);
        }
        leaders.addAll(racers);
    }

    @Override
    public void update() {
        if (done) return;
        tick++;
        for (Actor a : racers) {
            if (a.x >= 1) continue;
            double speed = a.tx * (1 + (rnd.nextDouble() - 0.5) * 0.6);
            if (rnd.nextDouble() < 0.004) speed *= 2.2;
            a.x += speed;
            if (a.x >= 1) {
                a.x = 1;
                finished.add(a);
                feed(a.e.name + " finished #" + finished.size());
            }
        }
        if (tick % 4 == 0) leaders.sort((p, q) -> Double.compare(q.x, p.x));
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
