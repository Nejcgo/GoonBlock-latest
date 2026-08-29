package nejcgo.goonblock.util;

import nejcgo.goonblock.classes.GoonBlockConfig;
import nejcgo.goonblock.classes.Script;
import nejcgo.goonblock.client.gui.ScriptRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class VisualNovelManager {
    public static ScriptRenderer currentRenderer = null;
    private boolean isAlreadyRunning = false;
    private boolean registered = false;
    private long worldJoinTime = 0;

    public void register() {
        if (registered) return;
        registered = true;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null) {
                isAlreadyRunning = false;
                worldJoinTime = 0;
                return;
            }
            if (worldJoinTime == 0) worldJoinTime = System.currentTimeMillis();
            if (isAlreadyRunning) return;
            if (!GoonBlockConfig.hasShownFirstTimeMessage) {
                // wait 3s like old mod for scoreboard to init
                if (System.currentTimeMillis() - worldJoinTime < 3000) return;
                // TODO: check Skyblock via scoreboard; for now show on any world join
                isAlreadyRunning = true;
                System.out.println("[GoonBlock] First-time welcome trigger");
                Minecraft.getInstance().execute(this::showWelcomeScript);
                GoonBlockConfig.hasShownFirstTimeMessage = true;
            }
        });
    }

    public void showWelcomeScript() {
        try {
            Script welcomeScript = Script.loadFromFile("/assets/goonblock/scripts/welcome.json");
            System.out.println("[GoonBlock] Welcome script loaded: " + welcomeScript.getPages().size() + " pages");
            displayScript(welcomeScript);
        } catch (Exception e) {
            System.err.println("Failed to load welcome script: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void showScript(String resourcePath) {
        try {
            Script s = Script.loadFromFile(resourcePath);
            displayScript(s);
        } catch (Exception e) {
            System.err.println("Failed to load script " + resourcePath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayScript(Script script) {
        if (currentRenderer != null) currentRenderer.finish();
        currentRenderer = new ScriptRenderer(script);
        Minecraft.getInstance().setScreenAndShow(currentRenderer);
        System.out.println("Creating Text box instance!");
    }
}
