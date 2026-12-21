package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Giveaway;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared logic for games where people get knocked out one by one. The number of survivors
 * follows N^(1 - progress), so the game always ends on time with exactly one person left.
 */
abstract class EliminationSim extends Sim {
    private static final int TAG_LIMIT = 30;
    private static final int GHOST_TICKS = 24;

    /** How a knocked-out player leaves the screen. */
    protected static final int POOF = 0;
    protected static final int FALL = 1;
    protected static final int FLING = 2;
    protected static final int NONE = 3;

    /** A player who was just knocked out, still animating off the screen. */
    private static final class Ghost {
        final Actor a;
        final double x;
        final double y;
        int ttl = GHOST_TICKS;

        Ghost(Actor a) {
            this.a = a;
            this.x = a.x;
            this.y = a.y;
        }
    }

    protected final List<Actor> actors = new ArrayList<>();
    protected final List<Actor> alive = new ArrayList<>();
    protected final List<Actor> out = new ArrayList<>();
    protected final List<Fx> effects = new ArrayList<>();
    private final List<Ghost> ghosts = new ArrayList<>();

    /** Render rectangle, set each frame. */
    protected int ox;
    protected int oy;
    protected int ow;
    protected int oh;
    protected int cx;
    protected int cy;
    protected int radius;

    EliminationSim(List<Entry> all, List<Entry> players, int seconds, int winners) {
        super(all, seconds, winners);
        for (Entry e : players) actors.add(new Actor(e));
        alive.addAll(actors);
    }

    protected abstract void move();

    /** Choose who goes out next (and add any effects). */
    protected abstract Actor pickVictim();

    protected void onOut(Actor a) {}

    /** Whether players push each other apart. Off for games with fixed formations. */
    protected boolean separates() {
        return true;
    }

    /** Minimum distance between two players in unit space. */
    protected double sepRadius() {
        return 0.05;
    }

    /** Shoves a player; the push fades out over a few ticks. */
    protected final void impulse(Actor a, double dx, double dy) {
        a.vx += dx;
        a.vy += dy;
    }

    private void physics() {
        for (Actor a : alive) {
            a.x += a.vx;
            a.y += a.vy;
            a.vx *= 0.82;
            a.vy *= 0.82;
        }
        if (separates() && alive.size() > 1) separate();
        double lim = 0.97;
        for (Actor a : alive) {
            if (rectMode()) {
                a.x = Math.max(-lim, Math.min(lim, a.x));
                a.y = Math.max(-lim, Math.min(lim, a.y));
            } else {
                double d = Math.hypot(a.x, a.y);
                if (d > lim) {
                    a.x *= lim / d;
                    a.y *= lim / d;
                }
            }
        }
    }

    /** Soft collisions: close players are pushed apart. Uses a grid so it stays cheap with hundreds of players. */
    private void separate() {
        double r = sepRadius();
        double cell = r * 1.5;
        java.util.Map<Long, List<Actor>> grid = new java.util.HashMap<>();
        for (Actor a : alive) {
            long key = ((long) Math.floor(a.x / cell) << 32) ^ (((long) Math.floor(a.y / cell)) & 0xffffffffL);
            grid.computeIfAbsent(key, k -> new ArrayList<>()).add(a);
        }
        for (Actor a : alive) {
            int cxg = (int) Math.floor(a.x / cell);
            int cyg = (int) Math.floor(a.y / cell);
            for (int gx = cxg - 1; gx <= cxg + 1; gx++) {
                for (int gy = cyg - 1; gy <= cyg + 1; gy++) {
                    List<Actor> bucket = grid.get(((long) gx << 32) ^ (gy & 0xffffffffL));
                    if (bucket == null) continue;
                    for (Actor b : bucket) {
                        if (b == a || System.identityHashCode(b) < System.identityHashCode(a)) continue;
                        double dx = b.x - a.x;
                        double dy = b.y - a.y;
                        double d2 = dx * dx + dy * dy;
                        if (d2 >= r * r) continue;
                        double d = Math.sqrt(d2);
                        if (d < 1e-6) {
                            dx = rnd.nextDouble() - 0.5;
                            dy = rnd.nextDouble() - 0.5;
                            d = Math.hypot(dx, dy);
                        }
                        double push = (r - d) * 0.35 / d;
                        a.x -= dx * push;
                        a.y -= dy * push;
                        b.x += dx * push;
                        b.y += dy * push;
                    }
                }
            }
        }
    }

    protected boolean rectMode() {
        return false;
    }

    /** POOF, FALL, FLING or NONE. */
    protected int ghostKind() {
        return POOF;
    }

    /** Text for the kill feed: "<name> <verb>". */
    protected String verb() {
        return "is out";
    }

    protected void backdrop(GuiGraphics g, Font f) {}

    protected void overlay(GuiGraphics g, Font f) {}

    protected void extraRanking() {}

    @Override
    public final void update() {
        if (done) return;
        tick++;
        for (Actor a : alive) {
            a.px = a.x;
            a.py = a.y;
        }
        move();
        physics();
        int target = (int) Math.max(1, Math.round(Math.pow(actors.size(), 1.0 - progress())));
        int guard = 0;
        while (alive.size() > target && alive.size() > 1 && guard++ < 60) {
            knockOut(pickVictim());
        }
        effects.removeIf(e -> --e.ttl <= 0);
        ghosts.removeIf(gh -> --gh.ttl <= 0);
        if (alive.size() <= 1 || tick >= total + 40) finishUp();
    }

    private void knockOut(Actor v) {
        v.alive = false;
        alive.remove(v);
        out.add(v);
        ghosts.add(new Ghost(v));
        // everyone close by gets shoved away from the spot
        for (Actor o : alive) {
            double dx = o.x - v.x;
            double dy = o.y - v.y;
            double d = Math.hypot(dx, dy);
            if (d < 0.22 && d > 1e-6) {
                double k = (0.22 - d) * 0.12 / d;
                o.vx += dx * k;
                o.vy += dy * k;
            }
        }
        feed(v.e.name + " " + verb());
        onOut(v);
    }

    private void finishUp() {
        while (alive.size() > 1) knockOut(pickVictim());
        ranking.clear();
        for (Actor a : alive) ranking.add(a.e);
        for (int i = out.size() - 1; i >= 0; i--) ranking.add(out.get(i).e);
        extraRanking();
        done = true;
    }

    protected final int X(double u) {
        return rectMode() ? cx + (int) (u * (ow / 2.0 - 8)) : cx + (int) (u * radius);
    }

    protected final int Y(double v) {
        return rectMode() ? cy + (int) (v * (oh / 2.0 - 10)) : cy + (int) (v * radius);
    }

    protected final void zap(Actor a, Actor b, int color) {
        Fx e = new Fx();
        e.x1 = a.x;
        e.y1 = a.y;
        e.x2 = b.x;
        e.y2 = b.y;
        e.ttl = 8;
        e.max = 8;
        e.color = color;
        effects.add(e);
    }

    protected final void boom(Actor a, int color) {
        Fx e = new Fx();
        e.x1 = a.x;
        e.y1 = a.y;
        e.ttl = 10;
        e.max = 10;
        e.color = color;
        e.boom = true;
        effects.add(e);
    }

    protected final Actor nearest(Actor from, List<Actor> among) {
        Actor best = null;
        double bd = Double.MAX_VALUE;
        for (Actor b : among) {
            if (b == from) continue;
            double dx = b.x - from.x;
            double dy = b.y - from.y;
            double d = dx * dx + dy * dy;
            if (d < bd) {
                bd = d;
                best = b;
            }
        }
        return best;
    }

    @Override
    public final void render(GuiGraphics g, Font f, int x, int y, int w, int h) {
        ox = x;
        oy = y;
        ow = w;
        oh = h;
        cx = x + w / 2;
        cy = y + h / 2;
        radius = Math.min(w, h) / 2 - 6;
        g.enableScissor(x, y, x + w, y + h);
        backdrop(g, f);
        float t = tick == 0 ? 1f : Giveaway.get().partial();
        int i = 0;
        boolean all = alive.size() <= TAG_LIMIT;
        for (Actor a : alive) {
            int px = X(a.px + (a.x - a.px) * t);
            int py = Y(a.py + (a.y - a.py) * t);
            Draw.person(g, px, py, a.e, false);
            if (all || i < TAG_LIMIT) Draw.tag(g, f, a.e.name, px, py - 17, 0xFFFFFFFF);
            i++;
        }
        int kind = ghostKind();
        if (kind != NONE) {
            for (Ghost gh : ghosts) {
                int age = GHOST_TICKS - gh.ttl;
                int px = X(gh.x);
                int py = Y(gh.y);
                if (kind == FALL) {
                    int drop = Math.min(120, age * age / 4);
                    Draw.person(g, px, py + drop, gh.a.e, age > 5);
                } else if (kind == FLING) {
                    double d = Math.hypot(gh.x, gh.y);
                    double dx = d > 0 ? gh.x / d : 1;
                    double dy = d > 0 ? gh.y / d : 0;
                    int fl = age * 5;
                    int arc = (int) (Math.sin(Math.min(age, 12) / 12.0 * Math.PI) * 14);
                    Draw.person(g, px + (int) (dx * fl), py + (int) (dy * fl) - arc, gh.a.e, age > 4);
                } else if (age < 14) {
                    Draw.person(g, px, py - age / 2, gh.a.e, true);
                }
            }
        }
        for (Fx e : effects) Draw.drawFx(g, e, X(e.x1), Y(e.y1), X(e.x2), Y(e.y2));
        overlay(g, f);
        g.disableScissor();
    }

    @Override
    public String status() {
        return alive.size() + " alive";
    }
}
