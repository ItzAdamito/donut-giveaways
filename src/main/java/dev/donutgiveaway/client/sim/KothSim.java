package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** The crowd circles a hill; whoever holds it scores each second. Highest score at the end wins. */
public final class KothSim extends Sim {
    private final List<Actor> actors = new ArrayList<>();
    private final List<Actor> board = new ArrayList<>();
    private Actor king;
    private final java.util.Set<Actor> reigned = new java.util.HashSet<>();
    private int reignLeft;

    public KothSim(List<Entry> entries, int seconds, int winners) {
        super(entries, seconds, winners);
        for (Entry e : entries) {
            Actor a = new Actor(e);
            a.tx = rnd.nextDouble() * Math.PI * 2;
            a.ty = 0.3 + rnd.nextDouble() * 0.65;
            actors.add(a);
        }
        board.addAll(actors);
    }

    /** Picks someone who hasn't been king yet. When everyone has had a turn, the turns start over. */
    private Actor pickKing() {
        List<Actor> pool = new ArrayList<>();
        for (Actor a : actors) if (!reigned.contains(a)) pool.add(a);
        if (pool.isEmpty()) {
            reigned.clear();
            if (king != null) reigned.add(king);
            for (Actor a : actors) if (!reigned.contains(a)) pool.add(a);
            if (pool.isEmpty()) pool.addAll(actors);
        }
        Actor k = pool.get(rnd.nextInt(pool.size()));
        reigned.add(k);
        return k;
    }

    private void sortBoard() {
        board.sort((a, b) -> {
            int c = Double.compare(b.score, a.score);
            return c != 0 ? c : Double.compare(b.e.skill, a.e.skill);
        });
    }

    @Override
    public void update() {
        if (done) return;
        tick++;
        if (tick % 20 == 0) {
            if (king == null || --reignLeft <= 0) {
                Actor k = pickKing();
                if (k != king) feed(k.e.name + " took the hill");
                king = k;
                reignLeft = 2 + rnd.nextInt(3);
            }
            king.score++;
        }
        for (Actor a : actors) {
            a.tx += 0.004 + (a.e.skill - 0.5) * 0.01;
            a.ty += (rnd.nextDouble() - 0.5) * 0.01;
            a.ty = Math.max(0.28, Math.min(0.95, a.ty));
        }
        if (tick % 10 == 0) sortBoard();
        if (tick >= total) {
            sortBoard();
            ranking.clear();
            for (Actor a : board) ranking.add(a.e);
            done = true;
        }
    }

    @Override
    public void render(GuiGraphics g, Font f, int x, int y, int w, int h) {
        int boardW = Math.min(124, w / 3);
        int aw = w - boardW;
        int cx = x + aw / 2;
        int cy = y + h / 2;
        int R = Math.min(aw, h) / 2 - 8;
        double pulse = 0.5 + 0.5 * Math.sin(tick * 0.15);

        Draw.glowRing(g, cx, cy, R, 0xFFFFFFFF, 0.25);
        int hill = Math.max(8, (int) (R * 0.2));
        for (int r = hill + 6; r > hill; r--) Draw.ring(g, cx, cy, r, Gfx.alpha(Gfx.GOLD, 0.03 + 0.03 * pulse));
        Draw.glowRing(g, cx, cy, hill, Gfx.GOLD, 0.7 + 0.3 * pulse);
        Draw.glowRing(g, cx, cy, hill - 3, Gfx.GOLD, 0.25);

        for (Actor a : actors) {
            if (a == king) continue;
            int px = cx + (int) (Math.cos(a.tx) * a.ty * R);
            int py = cy + (int) (Math.sin(a.tx) * a.ty * R);
            Draw.person(g, px, py, a.e, false);
        }
        if (king != null) {
            Draw.person(g, cx, cy + 4, king.e, false);
            // three-spike crown
            int ky = cy - 8;
            g.fill(cx - 4, ky + 2, cx + 4, ky + 5, Gfx.GOLD);
            g.fill(cx - 4, ky, cx - 3, ky + 2, Gfx.GOLD);
            g.fill(cx - 1, ky - 1, cx, ky + 2, Gfx.GOLD);
            g.fill(cx + 3, ky, cx + 4, ky + 2, Gfx.GOLD);
            g.fill(cx - 1, ky + 3, cx, ky + 4, Gfx.RED);
            Draw.tag(g, f, king.e.name, cx, cy - 22, Gfx.GOLD);
        }

        // leaderboard
        int bx = x + aw + 6;
        int bw = boardW - 10;
        Gfx.rbox(g, bx - 2, y + 4, bw + 4, h - 8, 0x88070B14);
        Gfx.routline(g, bx - 2, y + 4, bw + 4, h - 8, 0xFF1F5560);
        g.drawString(f, "TOP PLAYERS", bx + 3, y + 8, Gfx.GOLD, false);
        int[] medal = {Gfx.GOLD, 0xFFC9D2DE, 0xFFD08A4A};
        for (int i = 0; i < Math.min(8, board.size()); i++) {
            Actor a = board.get(i);
            int ry = y + 22 + i * 12;
            if (ry + 10 > y + h - 6) break;
            if (i % 2 == 0) g.fill(bx, ry - 1, bx + bw, ry + 10, 0x14FFFFFF);
            int mc = i < 3 ? medal[i] : 0xFF5C6878;
            Gfx.rbox(g, bx + 2, ry, 8, 9, mc);
            g.drawString(f, String.valueOf(i + 1), bx + 4, ry + 1, 0xFF10141C, false);
            String name = a.e.name.length() > 8 ? a.e.name.substring(0, 8) : a.e.name;
            g.drawString(f, name, bx + 14, ry + 1, i == 0 ? 0xFFFFFFFF : 0xFFB0B8C4, false);
            String sc = String.valueOf((int) a.score);
            g.drawString(f, sc, bx + bw - 3 - f.width(sc), ry + 1, Gfx.GOLD, false);
        }
    }

    @Override
    public String status() {
        return king == null ? "taking the hill" : king.e.name + " holds the hill";
    }

    @Override
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.grass(g, x, y, w, h, a);
    }
}
