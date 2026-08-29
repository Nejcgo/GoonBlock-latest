package nejcgo.goonblock.util;

import nejcgo.goonblock.classes.DialogueScript;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class DialogueManager {
    private static String activeDialogueId = null;

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (activeDialogueId != null) {
                // tick active dialogue if needed
            }
        });
    }

    public static void startDialogue(DialogueScript script) {
        if (script == null) return;
        activeDialogueId = script.id;
        System.out.println("[GoonBlock] Starting dialogue: " + script.id);
        // TODO: open DialogueRenderer screen
    }

    public static void stopDialogue() { activeDialogueId = null; }
}
