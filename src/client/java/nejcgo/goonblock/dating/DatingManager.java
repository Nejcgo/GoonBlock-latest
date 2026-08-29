package nejcgo.goonblock.dating;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal persistence for now — stores hearts (0-10) per npc.
 * Will be expanded with friendship points (2500 per heart), cooldowns etc. per design doc.
 */
public class DatingManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("goonblock-dating.json");
    private static final Map<String, Integer> hearts = new HashMap<>();

    static {
        load();
    }

    public static int getHearts(String npcId) {
        return hearts.getOrDefault(npcId.toLowerCase(), 0);
    }

    public static void setHearts(String npcId, int h) {
        hearts.put(npcId.toLowerCase(), Math.clamp(h, 0, 10));
        save();
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            String json = Files.readString(FILE);
            Type type = new TypeToken<Map<String, Integer>>(){}.getType();
            Map<String, Integer> loaded = GSON.fromJson(json, type);
            if (loaded != null) {
                hearts.clear();
                loaded.forEach((k,v) -> hearts.put(k.toLowerCase(), v));
            }
            System.out.println("[GoonBlock] Dating data loaded: " + hearts.size() + " entries");
        } catch (Exception e) {
            System.err.println("[GoonBlock] Failed to load dating data: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(hearts));
        } catch (IOException e) {
            System.err.println("[GoonBlock] Failed to save dating data: " + e.getMessage());
        }
    }
}
