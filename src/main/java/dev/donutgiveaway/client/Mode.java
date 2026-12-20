package dev.donutgiveaway.client;

import dev.donutgiveaway.client.sim.BackroomsSim;
import dev.donutgiveaway.client.sim.BattleSim;
import dev.donutgiveaway.client.sim.BoatSim;
import dev.donutgiveaway.client.sim.BombSim;
import dev.donutgiveaway.client.sim.ChairsSim;
import dev.donutgiveaway.client.sim.GlassSim;
import dev.donutgiveaway.client.sim.HideSim;
import dev.donutgiveaway.client.sim.DodgeSim;
import dev.donutgiveaway.client.sim.KothSim;
import dev.donutgiveaway.client.sim.LastPoopSim;
import dev.donutgiveaway.client.sim.LavaSim;
import dev.donutgiveaway.client.sim.LightSim;
import dev.donutgiveaway.client.sim.Sim;
import dev.donutgiveaway.client.sim.SpleefSim;
import dev.donutgiveaway.client.sim.SumoSim;
import dev.donutgiveaway.client.sim.WheelSim;
import dev.donutgiveaway.client.sim.ZombieSim;

import java.util.List;

public enum Mode {
    WHEEL("Spin the Wheel", "Names roll past the pointer and slow down to one winner."),
    BOAT("Boat Race", "Race across the water. First boat over the line wins."),
    BATTLE("Battle Royale", "The zone closes in. Last one standing wins."),
    HIDE("Hide and Seek", "One seeker hunts the hiders. Last hider found wins."),
    BOMB("Pass the Bomb", "Whoever holds the bomb when it blows is out."),
    KOTH("King of the Hill", "Hold the hill the longest to win."),
    BACKROOMS("Backrooms", "Escape the monsters. Last one standing wins."),
    ZOMBIE("Zombie Apocalypse", "Survive the horde. Last one alive wins."),
    LIGHT("Red Light Green Light", "Freeze on red. The doll takes out anyone who moves."),
    GLASS("Glass Bridge", "Cross the bridge. Pick the wrong pane and you fall."),
    CHAIRS("Musical Chairs", "When the music stops, someone is out."),
    SUMO("Sumo", "Shove everyone off the shrinking ring. Last one on wins."),
    SPLEEF("Spleef", "The floor melts away tile by tile. Don't fall."),
    HORSE("Horse Race", "First horse over the line wins."),
    ELYTRA("Elytra Course", "Glide through the sky. First across wins."),
    CART("Cart Race", "Race the minecarts. First over the line wins."),
    POOP("Last to Poop", "Hold it as long as you can. The last one to go wins."),
    DODGE("Dodgeball", "Get hit and you're out. Last one standing wins."),
    LAVA("Rising Lava", "The floor is lava and it keeps rising. Climb or burn.");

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
            case BACKROOMS -> new BackroomsSim(entries, seconds, winners);
            case ZOMBIE -> new ZombieSim(entries, seconds, winners);
            case LIGHT -> new LightSim(entries, seconds, winners);
            case GLASS -> new GlassSim(entries, seconds, winners);
            case CHAIRS -> new ChairsSim(entries, seconds, winners);
            case SUMO -> new SumoSim(entries, seconds, winners);
            case SPLEEF -> new SpleefSim(entries, seconds, winners);
            case HORSE -> new BoatSim(entries, seconds, winners, BoatSim.Theme.HORSE);
            case ELYTRA -> new BoatSim(entries, seconds, winners, BoatSim.Theme.ELYTRA);
            case CART -> new BoatSim(entries, seconds, winners, BoatSim.Theme.CART);
            case POOP -> new LastPoopSim(entries, seconds, winners);
            case DODGE -> new DodgeSim(entries, seconds, winners);
            case LAVA -> new LavaSim(entries, seconds, winners);
        };
    }
}
