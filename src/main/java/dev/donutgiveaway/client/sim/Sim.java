package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
import dev.donutgiveaway.client.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A game that plays out on screen. update() runs 20 times per second, render() draws it into
 * the given rectangle. When done, ranking() lists everyone best-first.
 */
public abstract class Sim {
    protected final List<Entry> entries;
    protected final int total;
    protected final int winners;
    protected final Random rnd = new Random();
    protected int tick;
    protected boolean done;
    protected final List<Entry> ranking = new ArrayList<>();

    /** A line in the kill feed ("xNovaa fell"). */
    public static final class Feed {
        public final String text;
        public final int tick;

        Feed(String text, int tick) {
            this.text = text;
            this.tick = tick;
        }
    }

    /** Newest first. */
    public final List<Feed> feedList = new ArrayList<>();

    protected void feed(String text) {
        feedList.add(0, new Feed(text, tick));
        while (feedList.size() > 6) feedList.remove(feedList.size() - 1);
    }

    public int ticks() {
        return tick;
    }

    /** Draws this game's own background. Called inside a clip rectangle; a is the fade-in opacity. */
    public void floor(GuiGraphics g, int x, int y, int w, int h, double a) {
        Floors.checker(g, x, y, w, h, 16, 0xFF0F1A2A, 0xFF121F31, a);
    }

    protected Sim(List<Entry> entries, int seconds, int winners) {
        this.entries = entries;
        this.total = Math.max(100, seconds * 20);
        this.winners = Math.max(1, Math.min(winners, entries.size()));
    }

    public abstract void update();

    public abstract void render(GuiGraphics g, Font f, int x, int y, int w, int h);

    /** Short text for the header, e.g. "37 alive". */
    public abstract String status();

    public boolean isDone() {
        return done;
    }

    public List<Entry> ranking() {
        return ranking;
    }

    public int winnerCount() {
        return winners;
    }

    public double progress() {
        return Math.min(1.0, tick / (double) total);
    }

    public int secondsLeft() {
        return Math.max(0, (total - tick + 19) / 20);
    }
}
