package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;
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
