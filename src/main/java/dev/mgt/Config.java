package dev.mgt;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static final int[] COLORS = {0xFF8B3DFF, 0xFFB026FF, 0xFF6C5CE7, 0xFFD946EF};
    public static int color = 0;
    public static final int[] SPEEDS = {2, 3, 5, 8, 12, 20};
    public static int speed = 0;

    public static double speedBonus() {
        return SPEEDS[speed] - 1;
    }
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mgtclient.json");

    public static int accent() {
        return COLORS[color];
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = new Gson().fromJson(Files.readString(FILE), JsonObject.class);
            color = Math.floorMod(root.get("color").getAsInt(), COLORS.length);
            if (root.has("speed")) speed = Math.floorMod(root.get("speed").getAsInt(), SPEEDS.length);
            for (Module m : Module.values()) {
                JsonObject o = root.getAsJsonObject(m.name());
                if (o == null) continue;
                m.enabled = o.get("enabled").getAsBoolean();
                m.key = o.get("key").getAsInt();
            }
        } catch (Exception e) {
            System.err.println("[MGT] Could not load config: " + e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("color", color);
        root.addProperty("speed", speed);
        for (Module m : Module.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            root.add(m.name(), o);
        }
        try {
            Files.writeString(FILE, root.toString());
        } catch (Exception e) {
            System.err.println("[MGT] Could not save config: " + e);
        }
    }
}
