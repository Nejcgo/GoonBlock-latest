package nejcgo.goonblock.util;

import com.google.gson.Gson;
import nejcgo.goonblock.classes.CustomSong;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class CustomSongManager {
    public static final Map<String, CustomSong> loadedSongs = new HashMap<>();
    private static final List<String> INTERNAL_SONG_IDS = Arrays.asList("mesmerizer", "campfireLimbo", "freedom");

    public static void initialize() { loadAllSongs(); }

    public static void loadAllSongs() {
        loadedSongs.clear();
        Gson gson = new Gson();
        for (String songId : INTERNAL_SONG_IDS) {
            Identifier loc = Identifier.fromNamespaceAndPath("goonblock", "custom_songs/" + songId + ".json");
            System.out.println("GoonBlock: Attempting to load internal song: " + loc);
            boolean loaded = false;
            // 1) Try ResourceManager (works after resources are loaded)
            try {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.getResourceManager() != null) {
                    ResourceManager rm = mc.getResourceManager();
                    Optional<Resource> opt = rm.getResource(loc);
                    if (opt.isPresent()) {
                        try (InputStream is = opt.get().open(); InputStreamReader r = new InputStreamReader(is)) {
                            CustomSong song = gson.fromJson(r, CustomSong.class);
                            if (song != null && song.id != null) {
                                if (song.difficulty == null) song.difficulty = "Unknown";
                                loadedSongs.put(song.id, song);
                                System.out.println("GoonBlock: Loaded custom song via ResourceManager: " + song.name);
                                loaded = true;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("GoonBlock: ResourceManager load failed for " + loc + ": " + e.getMessage());
            }
            // 2) Fallback to classpath (works even before resources are reloaded, e.g. in dev and early init)
            if (!loaded) {
                try (InputStream is = CustomSongManager.class.getResourceAsStream("/assets/goonblock/custom_songs/" + songId + ".json")) {
                    if (is != null) {
                        try (InputStreamReader r = new InputStreamReader(is)) {
                            CustomSong song = gson.fromJson(r, CustomSong.class);
                            if (song != null && song.id != null) {
                                if (song.difficulty == null) song.difficulty = "Unknown";
                                loadedSongs.put(song.id, song);
                                System.out.println("GoonBlock: Loaded custom song via classpath: " + song.name);
                                loaded = true;
                            }
                        }
                    } else {
                        System.err.println("GoonBlock: Classpath resource not found for " + songId);
                    }
                } catch (Exception e) {
                    System.err.println("GoonBlock: Classpath load failed for " + loc);
                    e.printStackTrace();
                }
            }
            if (!loaded) System.err.println("GoonBlock: Resource not found: " + loc);
        }
        System.out.println("GoonBlock: Total songs loaded: " + loadedSongs.size());
    }

    public static CustomSong getSongById(String id) { return loadedSongs.get(id); }
    public static Collection<CustomSong> getAllSongs() { return loadedSongs.values(); }
}
