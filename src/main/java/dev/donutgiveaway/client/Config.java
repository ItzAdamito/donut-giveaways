package dev.donutgiveaway.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved settings (config/donut-giveaways.json). */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    public int mode = 0;
    public int entrySeconds = 60;
    public int gameSeconds = 40;
    /** 0 = no limit. */
    public int maxEntries = 0;
    public String prize = "";
    public int winners = 1;
    public boolean hud = true;
    /** Also send the winner to public chat (off by default so the mod never talks for you). */
    public boolean announce = false;
    /** Take entries from Twitch chat instead of the Minecraft chat. */
    public boolean twitch = false;
    /** Also read !join from the Minecraft chat (can be on together with Twitch). */
    public boolean minecraftChat = true;
    /** HUD positions (set with the Move HUD screen). */
    public int panelX = 6;
    public int panelY = 6;
    public int arenaDX = 0;
    public int arenaDY = 0;
    public String twitchChannel = "";
    /** Play sound effects for joins, eliminations and the winner. */
    public boolean sounds = true;
    /** How solid the HUD panels are (0.35 .. 1). */
    public double hudOpacity = 0.88;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("donut-giveaways.json");
    }

    public static Config get() {
        if (instance == null) {
            try {
                Path f = file();
                if (Files.exists(f)) instance = GSON.fromJson(Files.readString(f), Config.class);
            } catch (Exception ignored) {
                // fall back to defaults
            }
            if (instance == null) instance = new Config();
            if (instance.prize == null) instance.prize = "";
            if (instance.twitchChannel == null) instance.twitchChannel = "";
            instance.winners = Math.max(1, instance.winners);
            if (instance.hudOpacity < 0.35 || instance.hudOpacity > 1.0) instance.hudOpacity = 0.88;
            instance.mode = Math.floorMod(instance.mode, Mode.values().length);
        }
        return instance;
    }

    public void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException ignored) {
            // not critical
        }
    }
}
