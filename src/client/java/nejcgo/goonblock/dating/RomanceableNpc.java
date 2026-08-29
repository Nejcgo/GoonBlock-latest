package nejcgo.goonblock.dating;

import java.util.Arrays;
import java.util.List;

public class RomanceableNpc {
    public final String id;
    public final String displayName;
    public final String matchSubstring;

    public RomanceableNpc(String id, String displayName, String matchSubstring) {
        this.id = id;
        this.displayName = displayName;
        this.matchSubstring = matchSubstring;
    }

    // For now only mayors + Elle
    public static final List<RomanceableNpc> ALL = Arrays.asList(
        new RomanceableNpc("aatrox", "Aatrox", "Aatrox"),
        new RomanceableNpc("cole", "Cole", "Cole"),
        new RomanceableNpc("diana", "Diana", "Diana"),
        new RomanceableNpc("diaz", "Diaz", "Diaz"),
        new RomanceableNpc("finnegan", "Finnegan", "Finnegan"),
        new RomanceableNpc("foxy", "Foxy", "Foxy"),
        new RomanceableNpc("marina", "Marina", "Marina"),
        new RomanceableNpc("paul", "Paul", "Paul"),
        new RomanceableNpc("elle", "Elle of the Nether", "Elle")
    );

    public static RomanceableNpc findForEntityName(String entityName) {
        if (entityName == null) return null;
        String lower = entityName.toLowerCase();
        for (RomanceableNpc npc : ALL) {
            if (lower.contains(npc.matchSubstring.toLowerCase())) return npc;
        }
        return null;
    }
}
