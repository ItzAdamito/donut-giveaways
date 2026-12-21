package dev.donutgiveaway.client;

import dev.donutgiveaway.client.sim.Sim;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The whole giveaway: entry phase -> game -> result. Ticked 20 times per second. */
public final class Giveaway {
    public enum Phase { IDLE, ENTRY, GAME, RESULT }

    private static final Giveaway INSTANCE = new Giveaway();
    private static final Pattern JOIN = Pattern.compile("(?i)!join\\s+[:<\\[]*([A-Za-z0-9_.]{3,17})");
    /** People copy the example text from the announcement, ignore those. */
    private static final Set<String> PLACEHOLDERS = Set.of("username", "yourign", "yourname", "theirign", "name", "ign");
    private static final int RESULT_TICKS = 20 * 14;

    public static Giveaway get() {
        return INSTANCE;
    }

    public final Config cfg = Config.get();
    public Phase phase = Phase.IDLE;
    public final LinkedHashMap<String, Entry> entries = new LinkedHashMap<>();
    /** Twitch accounts that already entered (one entry per account). */
    private final Set<String> twitchUsers = new java.util.HashSet<>();
    public int entryTicksLeft;
    public int entryTicksTotal;
    public Sim sim;
    public List<String> lastWinners = new ArrayList<>();
    public Mode lastMode = Mode.WHEEL;
    public int resultTicks;
    /** Frame counter for little UI animations. */
    public int uiTicks;
    /** Wall-clock time until which the last winner banner is shown while idle. */
    public long showLastUntil;
    /** Wall-clock time of the latest join (for HUD flashes). */
    public long lastJoinMs;
    private Sim.Feed lastFeed;

    private Giveaway() {}

    public boolean running() {
        return phase == Phase.ENTRY || phase == Phase.GAME;
    }

    public void start() {
        if (running()) return;
        cfg.save();
        entries.clear();
        twitchUsers.clear();
        sim = null;
        phase = Phase.ENTRY;
        entryTicksTotal = Math.max(20, cfg.entrySeconds * 20);
        entryTicksLeft = entryTicksTotal;
        Sounds.started();
        say("Giveaway started! Entries are open for " + cfg.entrySeconds + "s. Viewers type !join <username>.");
    }

    public void stop() {
        if (phase == Phase.IDLE) return;
        phase = Phase.IDLE;
        sim = null;
        say("Giveaway stopped.");
    }

    /** Called with the plain text of every Minecraft chat/system message the client receives. */
    public void onChat(String text) {
        if (!cfg.minecraftChat || phase != Phase.ENTRY || text == null) return;
        Matcher m = JOIN.matcher(text);
        if (m.find()) enter(m.group(1));
    }

    /** Called (on the client thread) for each Twitch chat message. "!join name" or just "!join". */
    public void onTwitch(String user, String text) {
        if (!cfg.twitch || phase != Phase.ENTRY || text == null) return;
        String account = user.toLowerCase(Locale.ROOT);
        if (twitchUsers.contains(account)) return;
        Matcher m = JOIN.matcher(text);
        String name = null;
        if (m.find()) name = m.group(1);
        else if (text.trim().equalsIgnoreCase("!join")) name = user;
        if (name != null && enter(name)) twitchUsers.add(account);
    }

    private boolean enter(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (PLACEHOLDERS.contains(key)) return false;
        if (cfg.maxEntries > 0 && entries.size() >= cfg.maxEntries) return false;
        if (entries.containsKey(key)) return false;
        entries.put(key, new Entry(name));
        lastJoinMs = System.currentTimeMillis();
        Sounds.join(entries.size());
        return true;
    }

    /** Ticks spent in the current phase (for animations). */
    public int phaseAge;
    private Phase lastPhase = Phase.IDLE;
    private long lastTickNanos = System.nanoTime();

    /** 0..1 progress between the previous and next game tick, for smooth movement. */
    public float partial() {
        return (float) Math.max(0.0, Math.min(1.0, (System.nanoTime() - lastTickNanos) / 50_000_000.0));
    }

    public void tick() {
        uiTicks++;
        lastTickNanos = System.nanoTime();
        if (phase != lastPhase) {
            lastPhase = phase;
            phaseAge = 0;
        } else {
            phaseAge++;
        }
        switch (phase) {
            case ENTRY -> {
                if (--entryTicksLeft <= 0) beginGame();
                else if (entryTicksLeft % 20 == 0 && entryTicksLeft / 20 <= 5) Sounds.countdown(entryTicksLeft / 20);
            }
            case GAME -> {
                if (sim == null) {
                    phase = Phase.IDLE;
                    return;
                }
                sim.update();
                Sim.Feed head = sim.feedList.isEmpty() ? null : sim.feedList.get(0);
                if (head != null && head != lastFeed) Sounds.feed(head.text, sim.ticks());
                lastFeed = head;
                if (sim.isDone()) finishGame();
            }
            case RESULT -> {
                if (--resultTicks <= 0) phase = Phase.IDLE;
            }
            default -> {
            }
        }
    }

    private void beginGame() {
        List<Entry> list = new ArrayList<>(entries.values());
        lastMode = Mode.values()[cfg.mode];
        if (list.isEmpty()) {
            phase = Phase.IDLE;
            say("Nobody joined, giveaway cancelled.");
            return;
        }
        if (list.size() == 1) {
            sim = null;
            lastWinners = new ArrayList<>(List.of(list.get(0).name));
            enterResult();
            return;
        }
        sim = lastMode.create(list, cfg.gameSeconds, cfg.winners);
        lastFeed = null;
        Sounds.gameStart();
        phase = Phase.GAME;
    }

    private void finishGame() {
        List<String> w = new ArrayList<>();
        int n = Math.min(sim.winnerCount(), sim.ranking().size());
        for (int i = 0; i < n; i++) w.add(sim.ranking().get(i).name);
        lastWinners = w;
        enterResult();
    }

    private void enterResult() {
        phase = Phase.RESULT;
        resultTicks = RESULT_TICKS;
        Sounds.win();
        String names = String.join(", ", lastWinners);
        say("Winner" + (lastWinners.size() > 1 ? "s" : "") + ": " + names
                + (cfg.prize.isBlank() ? "" : "  (" + cfg.prize + ")"));
        Minecraft mc = Minecraft.getInstance();
        if (cfg.announce && mc.player != null) {
            mc.player.connection.sendChat("Giveaway winner" + (lastWinners.size() > 1 ? "s" : "") + ": " + names
                    + " - congrats!");
        }
    }

    /** Local-only message (never sent to the server). */
    public static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("[Giveaway] " + text), false);
        }
    }

    public String lastModeName() {
        return (phase == Phase.IDLE || phase == Phase.ENTRY ? Mode.values()[cfg.mode] : lastMode).display;
    }

    public int secondsLeft() {
        return Math.max(0, (entryTicksLeft + 19) / 20);
    }
}
