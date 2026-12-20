package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import dev.donutgiveaway.client.Giveaway;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Everyone races left to right; first across the finish line wins. */
public final class BoatSim extends Sim {
    private final List<Actor> racers = new ArrayList<>();
    private final List<Actor> finished = new ArrayList<>();
    private final List<Actor> leaders = new ArrayList<>();

    public BoatSim(List<Entry> entries, int seconds, int winners) {
        super(entries, seconds, winners);
        for (Entry e : entries) {
            Actor a = new Actor(e);
            a.x = 0;
            a.y = rnd.nextDouble();
            a.tx = (0.75 + 0.5 * e.skill) / (0.75 * total);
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
            }
        }
        if (tick % 4 == 0) leaders.sort((p, q) -> Double.compare(q.x, p.x));
        if (finished.size() == racers.size() || tick >= total + 60) {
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
    public void render(GuiGraphics g, Font f, int x, int y, int w, int h) {
        int x0 = x + 10;
        int tw = w - 40;
        int top = y + 8;
        int th = h - 24;

        // water bands + animated wave dashes
        for (int i = 0; i < 6; i++) {
            int y1 = top + i * th / 6;
            int y2 = top + (i + 1) * th / 6;
            g.fillGradient(x + 2, y1, x + w - 2, y2,
                    i % 2 == 0 ? 0x3038A8FF : 0x1838A8FF, i % 2 == 0 ? 0x1838A8FF : 0x3038A8FF);
        }
        for (int row = 0; row < 12; row++) {
            int wy = top + 4 + row * (th / 12);
            int off = (int) ((tick * (1 + row % 3)) / 2) % 24;
            for (int wx = -24 + off + (row % 2) * 12; wx < w - 4; wx += 24) {
                int px = x + 2 + wx;
                if (px < x + 2 || px + 6 > x + w - 2) continue;
                g.fill(px, wy, px + 6, wy + 1, 0x33FFFFFF);
            }
        }

        // finish line
        int fx = x0 + tw + 8;
        for (int yy = top; yy < top + th; yy += 4) {
            boolean a = ((yy - top) / 4) % 2 == 0;
            g.fill(fx, yy, fx + 3, yy + 4, a ? 0xFFFFFFFF : 0xFF111111);
            g.fill(fx + 3, yy, fx + 6, yy + 4, a ? 0xFF111111 : 0xFFFFFFFF);
        }

        float t = tick == 0 ? 1f : Giveaway.get().partial();
        for (Actor a : racers) {
            int px = x0 + (int) (a.x * tw);
            int py = top + (int) (a.y * (th - 10)) + 6;
            boolean moving = a.x < 1;
            // wake
            if (moving) {
                for (int k = 1; k <= 3; k++) {
                    g.fill(px - 4 - k * 4, py + 5 + (k % 2), px - 2 - k * 4, py + 6 + (k % 2),
                            Gfx.alpha(0xFFFFFFFF, 0.35 - k * 0.09));
                }
            }
            int bob = moving ? ((tick / 3 + a.e.name.length()) % 2) : 0;
            py += bob;
            int hull = Gfx.mix(a.e.body, 0xFF000000, 0.15);
            // hull
            g.fill(px, py + 3, px + 10, py + 6, hull);
            g.fill(px + 1, py + 6, px + 9, py + 7, Gfx.mix(hull, 0xFF000000, 0.35));
            g.fill(px + 10, py + 3, px + 11, py + 4, hull);
            g.fill(px, py + 3, px + 10, py + 4, Gfx.mix(hull, 0xFFFFFFFF, 0.25));
            // mast + sail
            g.fill(px + 4, py - 3, px + 5, py + 3, 0xFFDDE3EA);
            g.fill(px + 5, py - 3, px + 9, py + 2, Gfx.mix(a.e.legs, 0xFFFFFFFF, 0.55));
            // little rider head
            g.fill(px + 2, py + 1, px + 4, py + 3, a.e.skin);
        }
        for (int i = 0; i < Math.min(6, leaders.size()); i++) {
            Actor a = leaders.get(i);
            int px = x0 + (int) (a.x * tw);
            int py = top + (int) (a.y * (th - 10)) + 6;
            Draw.tag(g, f, (i + 1) + ". " + a.e.name, Math.min(px + 5, x + w - 44), py - 13,
                    i == 0 ? Gfx.GOLD : 0xFFFFFFFF);
        }
    }

    @Override
    public String status() {
        return finished.size() + "/" + racers.size() + " finished";
    }
}
