package dev.donutgiveaway.client;

import com.mojang.brigadier.CommandDispatcher;
import dev.donutgiveaway.client.screen.ControlScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class GiveawayClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("donutgiveaways", "hud"),
                (graphics, delta) -> Hud.render(graphics));

        if (Giveaway.get().cfg.twitch) TwitchChat.start(Giveaway.get().cfg.twitchChannel);

        ClientTickEvents.END_CLIENT_TICK.register(client -> Giveaway.get().tick());

        // DonutSMP chat can arrive as a player message or as a system message, so listen to both.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) Giveaway.get().onChat(message.getString());
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, received) ->
                Giveaway.get().onChat(message.getString()));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<FabricClientCommandSource> d) {
        for (String root : new String[]{"gw", "dgw"}) {
            d.register(ClientCommandManager.literal(root)
                    .executes(c -> {
                        openPanel();
                        return 1;
                    })
                    .then(ClientCommandManager.literal("start").executes(c -> {
                        Giveaway.get().start();
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("stop").executes(c -> {
                        Giveaway.get().stop();
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("hud").executes(c -> {
                        Config cfg = Giveaway.get().cfg;
                        cfg.hud = !cfg.hud;
                        cfg.save();
                        c.getSource().sendFeedback(Component.literal("[Giveaway] HUD " + (cfg.hud ? "on" : "off")));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("winner").executes(c -> {
                        Giveaway.get().showLastUntil = System.currentTimeMillis() + 8000;
                        return 1;
                    })));
        }
    }

    /** Opens the control panel one tick later so the chat screen closing doesn't swallow it. */
    public static void openPanel() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(new ControlScreen()));
    }
}
