package dev.slashshop;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.slashshop.config.Config;
import dev.slashshop.core.Money;
import dev.slashshop.core.TimerBook;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

/** /ss and /slashshop client commands. */
public final class Commands {
    private Commands() {}

    private static int say(CommandContext<FabricClientCommandSource> c, String msg) {
        c.getSource().sendFeedback(Component.literal("§6[SlashShop] §f" + msg));
        return 1;
    }

    private static int record(CommandContext<FabricClientCommandSource> c, boolean win) {
        var amt = Money.parse(StringArgumentType.getString(c, "amount"));
        if (amt.isEmpty()) return say(c, "§cCouldn't read that amount. Try 1500, 2.5k or 1m.");
        if (win) ChatTracker.won(amt.getAsLong()); else ChatTracker.lost(amt.getAsLong());
        return say(c, (win ? "Logged win " : "Logged loss ") + Money.format(amt.getAsLong())
            + " | Net " + Money.format(SlashShop.tracker.net));
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            var root = ClientCommandManager.literal("ss")
                .executes(c -> { SlashShop.openGuiRequested = true; return 1; })
                .then(ClientCommandManager.literal("gui").executes(c -> { SlashShop.openGuiRequested = true; return 1; }))
                .then(ClientCommandManager.literal("won").then(ClientCommandManager.argument("amount", StringArgumentType.word())
                    .executes(c -> record(c, true))))
                .then(ClientCommandManager.literal("lost").then(ClientCommandManager.argument("amount", StringArgumentType.word())
                    .executes(c -> record(c, false))))
                .then(ClientCommandManager.literal("timer")
                    .then(ClientCommandManager.argument("duration", StringArgumentType.word())
                        .then(ClientCommandManager.argument("name", StringArgumentType.greedyString()).executes(c -> {
                            var d = TimerBook.parseDuration(StringArgumentType.getString(c, "duration"));
                            if (d.isEmpty()) return say(c, "§cDuration like 30m, 1h30m, 45s or 2d.");
                            String name = StringArgumentType.getString(c, "name");
                            SlashShop.timers.add(name, d.getAsLong(), System.currentTimeMillis());
                            return say(c, "Timer \"" + name + "\" set for " + TimerBook.format(d.getAsLong()));
                        }))))
                .then(ClientCommandManager.literal("timers").then(ClientCommandManager.literal("clear").executes(c -> {
                    SlashShop.timers.clear(); return say(c, "Timers cleared.");
                })))
                .then(ClientCommandManager.literal("reset").executes(c -> {
                    SlashShop.tracker.reset(); SlashShop.startBalance = SlashShop.balance; ChatTracker.resetAlerts();
                    return say(c, "Session stats reset.");
                }))
                .then(ClientCommandManager.literal("debug").executes(c -> {
                    Config.data.debugChat = !Config.data.debugChat; Config.save();
                    return say(c, "Chat logging to latest.log: " + (Config.data.debugChat ? "ON" : "OFF"));
                }));
            var node = dispatcher.register(root);
            dispatcher.register(ClientCommandManager.literal("slashshop").redirect(node));
        });
    }
}
