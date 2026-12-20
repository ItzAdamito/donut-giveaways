package dev.donutgiveaway.client;

import dev.donutgiveaway.client.sim.BattleSim;
import dev.donutgiveaway.client.sim.BoatSim;
import dev.donutgiveaway.client.sim.BombSim;
import dev.donutgiveaway.client.sim.HideSim;
import dev.donutgiveaway.client.sim.KothSim;
import dev.donutgiveaway.client.sim.Sim;
import dev.donutgiveaway.client.sim.WheelSim;

import java.util.List;

public enum Mode {
    WHEEL("Spin the Wheel", "Names roll past the pointer and slow down to one winner."),
    BOAT("Boat Race", "Everyone races across the water. First over the line wins."),
    BATTLE("Battle Royale", "The zone closes in. Last one standing wins."),
    HIDE("Hide and Seek", "One seeker hunts the hiders. Last hider found wins."),
    BOMB("Pass the Bomb", "Whoever holds the bomb when it blows is out."),
    KOTH("King of the Hill", "Hold the hill the longest to win.");

    public final String display;
    public final String description;

    Mode(String display, String description) {
        this.display = display;
        this.description = description;
    }

    public Sim create(List<Entry> entries, int seconds, int winners) {
        return switch (this) {
            case WHEEL -> new WheelSim(entries, seconds, winners);
            case BOAT -> new BoatSim(entries, seconds, winners);
            case BATTLE -> new BattleSim(entries, seconds, winners);
            case HIDE -> HideSim.create(entries, seconds, winners);
            case BOMB -> new BombSim(entries, seconds, winners);
            case KOTH -> new KothSim(entries, seconds, winners);
        };
    }
}
