package dev.slashshop.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.slashshop.SlashShop;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.fabricmc.loader.api.FabricLoader;

/** Persists module state to config/slashshop.json. Chat patterns live here too so they can be tuned without rebuilding. */
public final class Config {
    private Config() {}

    public static final class Data {
        public Map<String, Object> values = new LinkedHashMap<>();
        public boolean debugChat = false;
        // Group 1 must capture the amount. These are best-guess defaults: tune them with /ss debug.
        public String winPattern = "(?i)you (?:won|win)\\D{0,20}\\$?([\\d.,]+\\s?[kmbt]?)";
        public String lossPattern = "(?i)you lost\\D{0,20}\\$?([\\d.,]+\\s?[kmbt]?)";
        public String balancePattern = "(?i)(?:balance|bal)\\s*(?:is|:)?\\s*\\$?([\\d.,]+\\s?[kmbt]?)";
    }

    public static Data data = new Data();
    public static Pattern win, loss, balance;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("slashshop.json"); }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                Data d = GSON.fromJson(Files.readString(f, StandardCharsets.UTF_8), Data.class);
                if (d != null) data = d;
                if (data.values == null) data.values = new LinkedHashMap<>();
            }
        } catch (Exception e) {
            SlashShop.LOG.warn("Could not read config, using defaults", e);
        }
        for (Module m : dev.slashshop.Modules.ALL) {
            Object en = data.values.get(m.key() + ".enabled");
            if (en instanceof Boolean b) m.enabled = b;
            m.anim = m.enabled ? 1f : 0f;
            for (Setting s : m.settings) s.load(data.values.get(m.key() + "." + s.name.toLowerCase()));
        }
        compile();
        save(); // writes defaults on first run so patterns are discoverable
    }

    public static void compile() {
        win = safe(data.winPattern, new Data().winPattern);
        loss = safe(data.lossPattern, new Data().lossPattern);
        balance = safe(data.balancePattern, new Data().balancePattern);
    }

    private static Pattern safe(String p, String fallback) {
        try { return Pattern.compile(p); }
        catch (PatternSyntaxException e) {
            SlashShop.LOG.warn("Bad regex in slashshop.json: {}", p);
            return Pattern.compile(fallback);
        }
    }

    public static void save() {
        try {
            for (Module m : dev.slashshop.Modules.ALL) {
                data.values.put(m.key() + ".enabled", m.enabled);
                for (Setting s : m.settings) data.values.put(m.key() + "." + s.name.toLowerCase(), s.save());
            }
            Files.writeString(file(), GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            SlashShop.LOG.warn("Could not save config", e);
        }
    }
}
