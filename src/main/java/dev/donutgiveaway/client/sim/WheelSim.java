package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import dev.donutgiveaway.client.Giveaway;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Names roll past a pointer, slowing down until they stop on the first winner. */
public final class WheelSim extends Sim {
    private static final int[] ROW_COLORS = {0xFFFFFFFF, 0xFFB0B8C4, 0xFF7C8594, 0xFF535A66, 0xFF3A404A};

    private final List<Entry> ring;
    private final List<Entry> picked;
    private final double distance;

    public WheelSim(List<Entry> entries, int seconds, int winners) {
        super(entries, seconds, winners);
        ring = new ArrayList<>(entries);
        Collections.shuffle(ring, rnd);
        List<Entry> pool = new ArrayList<>(entries);
        Collections.shuffle(pool, rnd);
        picked = new ArrayList<>(pool.subList(0, this.winners));
        int n = ring.size();
        int idx = ring.indexOf(picked.get(0));
        distance = idx + n * Math.max(2, (int) Math.ceil(40.0 / n));
    }

    @Override
    public void update() {
        if (done) return;
        tick++;
        if (tick >= total + 30) {
            ranking.clear();
            ranking.addAll(picked);
            for (Entry e : ring) if (!picked.contains(e)) ranking.add(e);
            done = true;
        }
    }

    @Override
    public void render(GuiGraphics g, Font f, int x, int y, int w, int h) {
        int n = ring.size();
        double tt = Math.min((double) total, tick + (tick >= total ? 0 : Giveaway.get().partial()));
        double p = Math.min(1.0, tt / total);
        double eased = 1 - Math.pow(1 - p, 3);
        double pos = distance * eased;
        int base = (int) Math.floor(pos);
        double frac = pos - base;
        int cx = x + w / 2;
        int cy = y + h / 2;
        int rowH = 18;
        boolean stopped = tick >= total;
        double pulse = 0.5 + 0.5 * Math.sin(tick * 0.25);

        // highlight band behind the centre row
        int bw = Math.min(w - 20, 210);
        int bandCol = stopped ? Gfx.alpha(Gfx.GOLD, 0.15 + 0.12 * pulse) : 0x1CFFD54A;
        Gfx.rbox(g, cx - bw / 2, cy - 11, bw, 22, bandCol);

        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        for (int i = -4; i <= 4; i++) {
            Entry e = ring.get(Math.floorMod(base + i, n));
            double off = i - frac;
            int ry = cy + (int) Math.round(off * rowH) - 4;
            double d = Math.abs(off);
            double fade = Math.max(0.0, 1.0 - d / 4.2);
            int color = Gfx.mix(0xFF5A6270, 0xFFFFFFFF, Math.max(0, 1 - d));
            color = Gfx.alpha(color, 0.25 + 0.75 * fade);
            if (stopped && i == 0) color = Gfx.GOLD;
            int nameW = f.width(e.name);
            g.drawString(f, e.name, cx - nameW / 2 + 6, ry, color, d < 0.5);
            if (d < 2.6) Draw.person(g, cx - nameW / 2 - 4, ry + 8, e, d > 1.5);
        }
        g.disableScissor();

        // fade top/bottom
        g.fillGradient(x + 1, y + 1, x + w - 1, y + 28, 0xCC0B1220, 0x000B1220);
        g.fillGradient(x + 1, y + h - 29, x + w - 1, y + h - 1, 0x000B1220, 0xCC0B1220);

        // gold rails + arrow marks on both sides
        int gold = stopped ? Gfx.GOLD : Gfx.alpha(Gfx.GOLD, 0.7 + 0.3 * pulse);
        g.fill(cx - bw / 2, cy - 12, cx + bw / 2, cy - 11, gold);
        g.fill(cx - bw / 2, cy + 11, cx + bw / 2, cy + 12, gold);
        for (int k = 0; k < 4; k++) {
            g.fill(cx - bw / 2 - 8 + k, cy - 4 + k, cx - bw / 2 - 7 + k, cy + 5 - k, gold);
            g.fill(cx + bw / 2 + 7 - k, cy - 4 + k, cx + bw / 2 + 8 - k, cy + 5 - k, gold);
        }
    }

    @Override
    public String status() {
        return ring.size() + " names";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.casino(g, x, y, w, h, a, tick);
    }
}
