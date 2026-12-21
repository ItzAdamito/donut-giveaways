package dev.donutgiveaway.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Client-side sound effects. Everything is a normal Minecraft sound played locally, nothing is sent to the server. */
public final class Sounds {
    private static final Map<String, SoundEvent> CACHE = new HashMap<>();
    private static final Random RND = new Random();
    private static int lastOutTick = -10;

    private Sounds() {}

    public static void play(String id, float pitch, float volume) {
        if (!Config.get().sounds) return;
        try {
            Minecraft mc = Minecraft.getInstance();
            SoundEvent ev = CACHE.computeIfAbsent("minecraft:" + id,
                    k -> SoundEvent.createVariableRangeEvent(Identifier.parse(k)));
            mc.getSoundManager().play(SimpleSoundInstance.forUI(ev, pitch, volume));
        } catch (Throwable ignored) {
            // sounds are a bonus, never break the giveaway
        }
    }

    /** Someone joined. The pitch climbs with the number of entries. */
    public static void join(int count) {
        play("entity.experience_orb.pickup", 0.8f + Math.min(1.0f, count * 0.04f), 0.6f);
    }

    public static void started() {
        play("block.note_block.chime", 1.0f, 0.8f);
        play("block.note_block.chime", 1.5f, 0.6f);
    }

    /** Last seconds of the entry phase. */
    public static void countdown(int secondsLeft) {
        play("block.note_block.hat", 1.0f + (5 - secondsLeft) * 0.1f, 0.9f);
    }

    public static void gameStart() {
        play("entity.firework_rocket.launch", 1.0f, 0.7f);
        play("block.note_block.pling", 1.2f, 0.7f);
    }

    /** A line appeared in the kill feed. */
    public static void feed(String text, int tick) {
        String t = text.toLowerCase();
        if (t.contains("finished")) {
            play("entity.experience_orb.pickup", 1.5f, 0.8f);
        } else if (t.contains("lead") || t.contains("took the hill") || t.contains("boost")) {
            play("block.note_block.pling", 1.6f, 0.45f);
        } else if (tick - lastOutTick >= 2) {
            lastOutTick = tick;
            play("block.note_block.bass", 0.55f + RND.nextFloat() * 0.3f, 0.7f);
        }
    }

    public static void win() {
        play("entity.player.levelup", 1.0f, 0.9f);
        play("ui.toast.challenge_complete", 1.0f, 0.8f);
    }

    public static void click() {
        play("ui.button.click", 1.0f, 0.6f);
    }
}
