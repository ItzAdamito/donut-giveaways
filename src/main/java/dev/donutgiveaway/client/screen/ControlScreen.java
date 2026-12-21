package dev.donutgiveaway.client.screen;

import dev.donutgiveaway.client.Config;
import dev.donutgiveaway.client.Gfx;
import dev.donutgiveaway.client.Giveaway;
import dev.donutgiveaway.client.Mode;
import dev.donutgiveaway.client.Hud;
import dev.donutgiveaway.client.TwitchChat;
import dev.donutgiveaway.client.sim.Floors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The giveaway control panel (open with /gw). Three tabs: Giveaway, Chats, HUD. Buttons are
 * drawn by hand in a vanilla-like beveled style and registered as click areas while drawing.
 */
public final class ControlScreen extends Screen {
    private static final int W = 360;
    private static final int H = 244;
    private static final int PAD = 12;
    private static final String[] TABS = {"Giveaway", "Chats", "HUD"};

    private record Hit(int x, int y, int w, int h, Runnable action) {}

    private final Giveaway gw = Giveaway.get();
    private final Config cfg = gw.cfg;
    private final List<Hit> hits = new ArrayList<>();
    private EditBox prize;
    private EditBox channel;
    private int left;
    private int top;
    private int drag = -1;
    private int tab;

    public ControlScreen() {
        super(Component.literal("Giveaway"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;

        prize = new EditBox(font, left + PAD, top + 158, W - PAD * 2, 16, Component.literal("Prize"));
        prize.setMaxLength(48);
        prize.setValue(cfg.prize);
        prize.setHint(Component.literal("Type a prize"));
        prize.setResponder(s -> cfg.prize = s);
        addRenderableWidget(prize);

        channel = new EditBox(font, left + PAD, top + 89, 196, 16, Component.literal("Twitch channel"));
        channel.setMaxLength(40);
        channel.setValue(cfg.twitchChannel);
        channel.setHint(Component.literal("your twitch channel"));
        channel.setResponder(s -> cfg.twitchChannel = s);
        addRenderableWidget(channel);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        cfg.save();
        super.onClose();
    }

    // ───────────── sliders ─────────────

    private int colW() {
        return (W - PAD * 2 - 20) / 3;
    }

    private int sliderX(int i) {
        return left + PAD + i * (colW() + 10);
    }

    private double sliderValue(int i) {
        return switch (i) {
            case 0 -> (cfg.entrySeconds - 10) / 590.0;
            case 1 -> (cfg.gameSeconds - 10) / 170.0;
            default -> cfg.maxEntries / 500.0;
        };
    }

    private void setSlider(int i, double mouseX) {
        double t = Math.max(0, Math.min(1, (mouseX - sliderX(i)) / (double) colW()));
        switch (i) {
            case 0 -> cfg.entrySeconds = 10 + (int) Math.round(t * 118) * 5;
            case 1 -> cfg.gameSeconds = 10 + (int) Math.round(t * 34) * 5;
            default -> cfg.maxEntries = (int) Math.round(t * 50) * 10;
        }
    }

    // ───────────── drawing ─────────────

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        Gfx.panel(g, left, top, W, H, 1.0);
        Gfx.header(g, left, top, W, 18, 1.0);
        g.fillGradient(left + 2, top + 19, left + W - 2, top + H - 2, 0x00000000, 0x33000000);
        Hud.corners(g, left + 4, top + 40, W - 8, H - 44, 0x552FE6E6);
        if (tab == 0) {
            int cw = W - PAD * 2 + 8;
            Gfx.card(g, left + PAD - 4, top + 41, cw, 32);
            Gfx.card(g, left + PAD - 4, top + 74, cw, 42);
            Gfx.card(g, left + PAD - 4, top + 117, cw, 30);
            Gfx.card(g, left + PAD - 4, top + 148, cw, 29);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        hits.clear();
        prize.visible = tab == 0;
        prize.active = tab == 0;
        channel.visible = tab == 1;
        channel.active = tab == 1;
        super.render(g, mx, my, delta);

        // title (pixel font) + close
        String title = "DONUT GIVEAWAYS";
        int tw = Gfx.bigWidth(font, title, 1.5f);
        Gfx.big(g, font, title, left + (W - tw) / 2, top + 5, 1.5f, 0xFFE2FCFF, 0xFF08323A);
        Gfx.donut(g, left + (W - tw) / 2 - 15, top + 4, 1);
        Gfx.donut(g, left + (W + tw) / 2 + 6, top + 4, 1);
        int sheen = (gw.uiTicks * 2) % (W + 80) - 40;
        g.enableScissor(left + 2, top + 2, left + W - 2, top + 18);
        g.fillGradient(left + sheen, top + 2, left + sheen + 14, top + 18, 0x00FFFFFF, 0x22FFFFFF);
        g.disableScissor();
        boolean closeHover = Gfx.in(mx, my, left + W - 46, top + 2, 44, 16);
        Gfx.shadow(g, font, "Close", left + W - 8 - font.width("Close"), top + 5, closeHover ? Gfx.WHITE : 0xFFBFD8DC);
        hits.add(new Hit(left + W - 46, top + 2, 44, 16, this::onClose));

        // tabs
        int tx = left + PAD;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            int w = font.width(TABS[i]) + 20;
            boolean active = tab == i;
            boolean hover = Gfx.in(mx, my, tx, top + 22, w, 14);
            Gfx.bevel(g, tx, top + 22, w, 14, active ? 0xFF1B3A4A : hover ? 0xFF16283A : 0xFF101A28,
                    active ? 0xFF2FE6E6 : 0xFF2A3E55, 0xFF05080F);
            Gfx.center(g, font, TABS[i], tx + w / 2, top + 25, active ? Gfx.WHITE : Gfx.GRAY);
            if (active) g.fill(tx + 3, top + 34, tx + w - 3, top + 36, Gfx.CYAN);
            hits.add(new Hit(tx, top + 22, w, 14, () -> {
                tab = idx;
                prize.setFocused(false);
                channel.setFocused(false);
            }));
            tx += w + 3;
        }
        g.fill(left + 2, top + 37, left + W - 2, top + 38, 0xFF1F5560);

        switch (tab) {
            case 0 -> giveawayTab(g, mx, my);
            case 1 -> chatsTab(g, mx, my);
            default -> hudTab(g, mx, my);
        }
    }

    private void giveawayTab(GuiGraphics g, int mx, int my) {
        int sw = W - PAD * 2;

        // live chats
        Gfx.section(g, font, "LIVE CHATS", left + PAD, top + 44);
        int x = left + PAD;
        x += pill(g, mx, my, x, top + 55, "Minecraft", cfg.minecraftChat, () -> cfg.minecraftChat = !cfg.minecraftChat) + 5;
        pill(g, mx, my, x, top + 55, "Twitch", cfg.twitch, this::toggleTwitch);
        String setup = "Set up chats >";
        boolean sh = Gfx.in(mx, my, left + W - PAD - font.width(setup) - 2, top + 55, font.width(setup) + 4, 14);
        Gfx.shadow(g, font, setup, left + W - PAD - font.width(setup), top + 58, sh ? Gfx.WHITE : 0xFFBFD8DC);
        hits.add(new Hit(left + W - PAD - font.width(setup) - 2, top + 55, font.width(setup) + 4, 14, () -> tab = 1));

        // game mode
        Gfx.section(g, font, "GAME MODE", left + PAD, top + 76);
        Mode mode = Mode.values()[cfg.mode];
        int n = Mode.values().length;
        int sy = top + 86;
        arrow(g, mx, my, left + PAD, sy, "<", () -> cfg.mode = Math.floorMod(cfg.mode - 1, n));
        arrow(g, mx, my, left + PAD + sw - 18, sy, ">", () -> cfg.mode = Math.floorMod(cfg.mode + 1, n));
        Gfx.bevel(g, left + PAD + 20, sy, sw - 40, 16, 0xFF0F1826, 0xFF05080F, 0xFF2A3E55);
        Floors.preview(g, cfg.mode, left + PAD + 21, sy + 1, sw - 42, 14, gw.uiTicks);
        g.fillGradient(left + PAD + 21, sy + 1, left + PAD + sw - 21, sy + 15, 0x88000000, 0xAA000000);
        Gfx.center(g, font, mode.display, left + W / 2, sy + 4, Gfx.WHITE);
        hits.add(new Hit(left + PAD + 20, sy, sw - 40, 16,
                () -> Minecraft.getInstance().setScreen(new GamePickerScreen(this))));
        Gfx.text(g, font, mode.description, left + PAD, top + 106, Gfx.GRAY);

        // sliders
        String[] labels = {"Entry time", "Game length", "Max entries"};
        String[] values = {
                Gfx.clock(cfg.entrySeconds),
                cfg.gameSeconds + "s",
                cfg.maxEntries == 0 ? "No limit" : String.valueOf(cfg.maxEntries)
        };
        for (int i = 0; i < 3; i++) {
            int sx = sliderX(i);
            Gfx.text(g, font, labels[i], sx, top + 120, Gfx.WHITE);
            Gfx.right(g, font, values[i], sx + colW(), top + 120, Gfx.CYAN);
            int ty = top + 135;
            g.fill(sx, ty, sx + colW(), ty + 3, 0xFF000000);
            g.fill(sx + 1, ty + 1, sx + colW() - 1, ty + 2, 0xFF2A3A4C);
            int fillW = (int) (sliderValue(i) * (colW() - 5));
            g.fillGradient(sx + 1, ty, sx + 1 + fillW, ty + 3, Gfx.CYAN, Gfx.CYAN_DARK);
            boolean hot = drag == i || Gfx.in(mx, my, sx, ty - 7, colW(), 16);
            Gfx.bevel(g, sx + fillW, ty - 5, 5, 12, hot ? 0xFFFFFFFF : Gfx.CYAN, 0xFFFFFFFF, 0xFF0E7C8A);
        }

        // prize (edit box sits at top+158)
        Gfx.section(g, font, "PRIZE", left + PAD, top + 148);

        // hint
        if (gw.running()) {
            Gfx.text(g, font, "Running... " + gw.entries.size() + " entered", left + PAD, top + 180, Gfx.CYAN);
        } else {
            int hx = left + PAD;
            String a = "Ready! Viewers type ";
            String b = "!join <username>";
            Gfx.text(g, font, a, hx, top + 180, Gfx.WHITE);
            Gfx.text(g, font, b, hx + font.width(a), top + 180, Gfx.MAGENTA);
            Gfx.text(g, font, " after you press start.", hx + font.width(a + b), top + 180, Gfx.WHITE);
        }

        // start / stop
        boolean running = gw.running();
        int by = top + 192;
        boolean hover = Gfx.in(mx, my, left + PAD, by, sw, 22);
        Gfx.button(g, left + PAD, by, sw, 22, hover,
                running ? 0xFFEE6666 : 0xFF4BEFF7, running ? 0xFFB63A3A : 0xFF17B7C8);
        int shine = (gw.uiTicks * 3) % (sw + 60) - 30;
        g.enableScissor(left + PAD + 2, by + 2, left + PAD + sw - 2, by + 20);
        g.fill(left + PAD + shine, by, left + PAD + shine + 12, by + 22, 0x2AFFFFFF);
        g.disableScissor();
        String label = running ? "STOP GIVEAWAY" : "START GIVEAWAY";
        float ls = 1.25f;
        int lw = Gfx.bigWidth(font, label, ls);
        Gfx.big(g, font, label, left + W / 2 - lw / 2, by + 6, ls, running ? 0xFFFFFFFF : 0xFF04161C,
                running ? 0x66000000 : 0x5590F4F8);
        Gfx.donut(g, left + W / 2 - lw / 2 - 14, by + 6, 1);
        Gfx.donut(g, left + W / 2 + lw / 2 + 5, by + 6, 1);
        hits.add(new Hit(left + PAD, by, sw, 22, () -> {
            if (gw.running()) {
                gw.stop();
            } else {
                cfg.prize = prize.getValue();
                gw.start();
            }
        }));

        // bottom row
        int bw = (sw - 8) / 3;
        small(g, mx, my, left + PAD, top + 219, bw, 16, "Show last winner", () -> {
            gw.showLastUntil = System.currentTimeMillis() + 8000;
            onClose();
        });
        small(g, mx, my, left + PAD + bw + 4, top + 219, bw, 16, "Winners: " + cfg.winners,
                () -> cfg.winners = cfg.winners % 10 + 1);
        small(g, mx, my, left + PAD + 2 * (bw + 4), top + 219, bw, 16, "Move HUD",
                () -> Minecraft.getInstance().setScreen(new HudEditScreen(this)));
    }

    private void chatsTab(GuiGraphics g, int mx, int my) {
        int sw = W - PAD * 2;
        Gfx.section(g, font, "MINECRAFT CHAT", left + PAD, top + 44);
        small(g, mx, my, left + PAD, top + 55, sw, 16,
                "Read !join from Minecraft chat: " + (cfg.minecraftChat ? "ON" : "off"),
                () -> cfg.minecraftChat = !cfg.minecraftChat);

        Gfx.section(g, font, "TWITCH CHAT", left + PAD, top + 78);
        small(g, mx, my, left + PAD + 202, top + 89, sw - 202, 16, "Twitch: " + (cfg.twitch ? "ON" : "off"),
                this::toggleTwitch);
        String st = cfg.twitch ? TwitchChat.status() : "off";
        Gfx.text(g, font, "Status:", left + PAD, top + 110, Gfx.GRAY);
        Gfx.text(g, font, st, left + PAD + font.width("Status: "), top + 110,
                st.startsWith("connected") ? 0xFF46C15E : Gfx.WHITE);
        Gfx.text(g, font, "Read-only and anonymous: no login, it can never post in your chat.", left + PAD, top + 124, Gfx.GRAY);
        Gfx.text(g, font, "Viewers type !join <their minecraft name> in your Twitch chat.", left + PAD, top + 135, Gfx.GRAY);

        Gfx.section(g, font, "ANNOUNCE", left + PAD, top + 156);
        small(g, mx, my, left + PAD, top + 167, sw, 16,
                "Announce winner in public Minecraft chat: " + (cfg.announce ? "ON" : "off"),
                () -> cfg.announce = !cfg.announce);
        Gfx.text(g, font, "Off by default so the mod never talks for you.", left + PAD, top + 187, Gfx.GRAY);
    }

    private void hudTab(GuiGraphics g, int mx, int my) {
        int sw = W - PAD * 2;
        Gfx.section(g, font, "OVERLAY", left + PAD, top + 44);
        small(g, mx, my, left + PAD, top + 55, sw, 16, "HUD overlay: " + (cfg.hud ? "ON" : "off"),
                () -> cfg.hud = !cfg.hud);
        Gfx.section(g, font, "SOUND", left + PAD, top + 78);
        small(g, mx, my, left + PAD, top + 89, sw, 16, "Sound effects (join, out, winner): " + (cfg.sounds ? "ON" : "off"),
                () -> {
                    cfg.sounds = !cfg.sounds;
                    if (cfg.sounds) dev.donutgiveaway.client.Sounds.win();
                });
        Gfx.section(g, font, "TRANSPARENCY", left + PAD, top + 112);
        small(g, mx, my, left + PAD, top + 123, sw, 16,
                "HUD opacity: " + (int) Math.round(cfg.hudOpacity * 100) + "%  (click to change)",
                this::cycleOpacity);
        Gfx.section(g, font, "WINNERS", left + PAD, top + 146);
        small(g, mx, my, left + PAD, top + 157, sw, 16, "Number of winners: " + cfg.winners + "  (click to change)",
                () -> cfg.winners = cfg.winners % 10 + 1);
        Gfx.text(g, font, "The HUD shows the entry list, the game arena and the winner screen.", left + PAD, top + 182, Gfx.GRAY);
        Gfx.text(g, font, "Open this panel any time with /gw.", left + PAD, top + 193, Gfx.GRAY);
    }

    // ───────────── widgets ─────────────

    private void cycleOpacity() {
        double[] steps = {1.0, 0.88, 0.72, 0.55, 0.4};
        int next = 0;
        for (int i = 0; i < steps.length; i++) {
            if (cfg.hudOpacity <= steps[i] + 0.01) next = (i + 1) % steps.length;
        }
        cfg.hudOpacity = steps[next];
    }

    private void toggleTwitch() {
        cfg.twitch = !cfg.twitch;
        if (cfg.twitch) TwitchChat.start(channel.getValue());
        else TwitchChat.stop();
    }

    private int pill(GuiGraphics g, int mx, int my, int x, int y, String name, boolean on, Runnable r) {
        String label = name + (on ? " on" : " off");
        int w = font.width(label) + 22;
        boolean hover = Gfx.in(mx, my, x, y, w, 14);
        Gfx.bevel(g, x, y, w, 14, hover ? 0xFF1B2B40 : 0xFF121C2B, on ? 0xFF3FCF6A : 0xFF3A4A5E, 0xFF05080F);
        g.fill(x + 6, y + 5, x + 10, y + 9, on ? 0xFF46E070 : 0xFF6F7C8C);
        Gfx.text(g, font, label, x + 14, y + 3, on ? 0xFFD8FFE4 : Gfx.GRAY);
        hits.add(new Hit(x, y, w, 14, r));
        return w;
    }

    private void arrow(GuiGraphics g, int mx, int my, int x, int y, String s, Runnable r) {
        boolean hover = Gfx.in(mx, my, x, y, 18, 16);
        Gfx.button(g, x, y, 18, 16, hover, 0xFF2A3E55, 0xFF1B2B40);
        Gfx.center(g, font, s, x + 9, y + 4, Gfx.CYAN);
        hits.add(new Hit(x, y, 18, 16, r));
    }

    private void small(GuiGraphics g, int mx, int my, int x, int y, int w, int h, String label, Runnable r) {
        boolean hover = Gfx.in(mx, my, x, y, w, h);
        Gfx.button(g, x, y, w, h, hover, 0xFF2A3E55, 0xFF1B2B40);
        Gfx.center(g, font, label, x + w / 2, y + (h - 8) / 2, Gfx.WHITE);
        hits.add(new Hit(x, y, w, h, r));
    }

    // ───────────── input ─────────────

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();

        if (tab == 0) {
            for (int i = 0; i < 3; i++) {
                if (Gfx.in(mx, my, sliderX(i), top + 128, colW(), 16)) {
                    drag = i;
                    setSlider(i, mx);
                    prize.setFocused(false);
                    return true;
                }
            }
        }
        for (Hit h : hits) {
            if (Gfx.in(mx, my, h.x(), h.y(), h.w(), h.h())) {
                h.action().run();
                prize.setFocused(false);
                channel.setFocused(false);
                cfg.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (drag >= 0) {
            setSlider(drag, event.x());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (drag >= 0) {
            drag = -1;
            cfg.save();
        }
        return super.mouseReleased(event);
    }
}
