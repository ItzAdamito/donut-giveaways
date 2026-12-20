package dev.donutgiveaway.client;

import net.minecraft.client.Minecraft;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Read-only Twitch chat. Connects anonymously (a "justinfan" nick), which Twitch allows for reading,
 * so no login or token is needed and the mod can never post to your channel.
 */
public final class TwitchChat {
    private static final String HOST = "irc.chat.twitch.tv";
    private static final int PORT = 6697;

    private static Thread thread;
    private static volatile boolean run;
    private static volatile SSLSocket socket;
    private static volatile String status = "off";

    private TwitchChat() {}

    public static String status() {
        return status;
    }

    public static boolean active() {
        return run;
    }

    /** Cleans up what the user typed: "https://twitch.tv/Foo", "#foo", "Foo" -> "foo". */
    public static String cleanChannel(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase(Locale.ROOT);
        int slash = s.lastIndexOf('/');
        if (slash >= 0) s = s.substring(slash + 1);
        s = s.replace("#", "").replace("@", "");
        return s.matches("[a-z0-9_]{3,25}") ? s : "";
    }

    public static synchronized void start(String rawChannel) {
        stop();
        String channel = cleanChannel(rawChannel);
        if (channel.isEmpty()) {
            status = "enter your channel name";
            return;
        }
        run = true;
        status = "connecting...";
        thread = new Thread(() -> loop(channel), "donut-giveaways-twitch");
        thread.setDaemon(true);
        thread.start();
    }

    public static synchronized void stop() {
        run = false;
        status = "off";
        SSLSocket s = socket;
        if (s != null) {
            try {
                s.close();
            } catch (Exception ignored) {
                // closing anyway
            }
        }
        thread = null;
    }

    private static void loop(String channel) {
        int fails = 0;
        while (run) {
            try (SSLSocket s = (SSLSocket) SSLSocketFactory.getDefault().createSocket(HOST, PORT)) {
                socket = s;
                s.setSoTimeout(6 * 60 * 1000);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
                send(out, "PASS SCHMOOPIIE");
                send(out, "NICK justinfan" + (10000 + ThreadLocalRandom.current().nextInt(80000)));
                send(out, "JOIN #" + channel);
                String line;
                while (run && (line = in.readLine()) != null) {
                    if (line.startsWith("PING")) {
                        send(out, "PONG" + line.substring(4));
                    } else if (line.contains(" 366 ") || line.contains(" JOIN #")) {
                        status = "connected to #" + channel;
                        fails = 0;
                    } else if (line.contains(" PRIVMSG #")) {
                        handle(line);
                    } else if (line.contains("NOTICE") && line.contains("Login")) {
                        status = "twitch refused the connection";
                    }
                }
            } catch (Exception e) {
                if (!run) break;
                status = "reconnecting...";
            }
            socket = null;
            if (!run) break;
            fails++;
            try {
                Thread.sleep(Math.min(30_000, 2_000L * fails));
            } catch (InterruptedException ie) {
                break;
            }
        }
        socket = null;
    }

    private static void send(BufferedWriter out, String line) throws java.io.IOException {
        out.write(line + "\r\n");
        out.flush();
    }

    /** ":user!user@user.tmi.twitch.tv PRIVMSG #chan :message" */
    private static void handle(String line) {
        int bang = line.indexOf('!');
        int msg = line.indexOf(" :", line.indexOf("PRIVMSG"));
        if (!line.startsWith(":") || bang < 0 || msg < 0) return;
        String user = line.substring(1, bang);
        String text = line.substring(msg + 2);
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> Giveaway.get().onTwitch(user, text));
    }
}
