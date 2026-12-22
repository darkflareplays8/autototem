package dev.proflare.autototemplus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.concurrent.atomic.AtomicInteger;

public class AutoTotemConfig {

    public static final AtomicInteger CONFIG_SAVES = new AtomicInteger();

    public static boolean enabled = true;
    public static int tickDelay = 5;
    public static boolean pauseDuringInventory = true;
    public static boolean onDemandSwap = true;
    public static boolean telemetryEnabled = true;

    private static final File FILE = new File("config/autototem.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void load() {
        if (!FILE.exists()) {
            write();
            return;
        }
        boolean incomplete = false;
        try (FileReader reader = new FileReader(FILE)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("enabled")) {
                enabled = json.get("enabled").getAsBoolean();
            }
            if (json.has("tickDelay")) {
                tickDelay = Math.max(0, Math.min(100, json.get("tickDelay").getAsInt()));
            }
            if (json.has("pauseDuringInventory")) {
                pauseDuringInventory = json.get("pauseDuringInventory").getAsBoolean();
            }
            if (json.has("onDemandSwap")) {
                onDemandSwap = json.get("onDemandSwap").getAsBoolean();
            }
            if (json.has("telemetryEnabled")) {
                telemetryEnabled = json.get("telemetryEnabled").getAsBoolean();
            }
            incomplete = !json.keySet().containsAll(toJson().keySet());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (incomplete) {
            write();
        }
    }

    public static void save() {
        CONFIG_SAVES.incrementAndGet();
        write();
    }

    private static JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("tickDelay", tickDelay);
        json.addProperty("pauseDuringInventory", pauseDuringInventory);
        json.addProperty("onDemandSwap", onDemandSwap);
        json.addProperty("telemetryEnabled", telemetryEnabled);
        return json;
    }

    private static void write() {
        try {
            FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(FILE)) {
                GSON.toJson(toJson(), writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
