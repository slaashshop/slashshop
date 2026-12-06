package dev.slashshop;

import dev.slashshop.config.Config;
import dev.slashshop.gui.ClickGui;
import dev.slashshop.hud.Cps;
import dev.slashshop.hud.Hud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class SlashShopClient implements ClientModInitializer {
    private static KeyMapping guiKey, ahKey, shopKey, balKey;

    private static KeyMapping key(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(id, code, KeyMapping.Category.MISC));
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        guiKey = key("key.slashshop.gui", GLFW.GLFW_KEY_RIGHT_SHIFT);
        ahKey = key("key.slashshop.ah", GLFW.GLFW_KEY_UNKNOWN);
        shopKey = key("key.slashshop.shop", GLFW.GLFW_KEY_UNKNOWN);
        balKey = key("key.slashshop.bal", GLFW.GLFW_KEY_UNKNOWN);

        Hud.register();
        Commands.register();
        ClientTickEvents.END_CLIENT_TICK.register(SlashShopClient::tick);
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> { if (!overlay) ChatTracker.handle(msg.getString()); });
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> Config.save());
        SlashShop.LOG.info("SlashShop {} loaded", SlashShop.VERSION);
    }

    private static void tick(Minecraft mc) {
        Cps.tick(mc);

        if (SlashShop.openGuiRequested) { SlashShop.openGuiRequested = false; mc.setScreen(new ClickGui()); }
        while (guiKey.consumeClick()) if (mc.screen == null) mc.setScreen(new ClickGui());

        boolean quick = Modules.QUICK.enabled && mc.player != null && mc.screen == null;
        while (ahKey.consumeClick()) if (quick) mc.player.connection.sendCommand("ah");
        while (shopKey.consumeClick()) if (quick) mc.player.connection.sendCommand("shop");
        while (balKey.consumeClick()) if (quick) mc.player.connection.sendCommand("bal");

        if (Modules.AUCTION.enabled && mc.player != null) {
            for (var e : SlashShop.timers.collectExpired(System.currentTimeMillis())) {
                if (Modules.A_CHAT.get()) Notifier.say("§a" + e.name + " §ftimer finished");
                if (Modules.A_SOUND.get()) Notifier.ping();
            }
        }
    }
}
