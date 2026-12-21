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
        boolean needsMigrationSave = false;
        try {
            if (!FILE.exists()) {
                save();
                return;
            }
            try (FileReader reader = new FileReader(FILE)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                AutoTotemConfig data = GSON.fromJson(json, AutoTotemConfig.class);
                if (data != null) {
                    enabled = data.enabled;
                    tickDelay = Math.max(0, Math.min(100, data.tickDelay));
                    if (json.has("pauseDuringInventory")) {
                        pauseDuringInventory = data.pauseDuringInventory;
                    }
                    if (json.has("onDemandSwap")) {
                        onDemandSwap = data.onDemandSwap;
                    } else {
                        onDemandSwap = false;
                        needsMigrationSave = true;
                    }
                    if (json.has("telemetryEnabled")) {
                        telemetryEnabled = data.telemetryEnabled;
                    } else {
                        telemetryEnabled = true;
                        needsMigrationSave = true;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (needsMigrationSave) {
            save();
        }
    }

    public static void save() {
        CONFIG_SAVES.incrementAndGet();
        try {
            FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(FILE)) {
                AutoTotemConfig snapshot = new AutoTotemConfig();
                snapshot.enabled = enabled;
                snapshot.tickDelay = tickDelay;
                snapshot.pauseDuringInventory = pauseDuringInventory;
                snapshot.onDemandSwap = onDemandSwap;
                snapshot.telemetryEnabled = telemetryEnabled;
                GSON.toJson(snapshot, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}