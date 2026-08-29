package nejcgo.goonblock.client;

import nejcgo.goonblock.GoonBlock;
import nejcgo.goonblock.classes.GoonBlockConfig;
import nejcgo.goonblock.client.gui.ConfigScreen;
import nejcgo.goonblock.client.gui.CustomSongSelect;
import nejcgo.goonblock.util.BloodRushManager;
import nejcgo.goonblock.util.CustomSongManager;
import nejcgo.goonblock.util.DialogueManager;
import nejcgo.goonblock.util.VisualNovelManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;

public class GoonBlockClient implements ClientModInitializer {
	public static BloodRushManager bloodRushManager;
	public static VisualNovelManager visualNovelManager;

	@Override
	public void onInitializeClient() {
		GoonBlock.LOGGER.info("GoonBlock Client Initializing! (Fabric 26.2 port)");

		GoonBlockConfig.load();

		CustomSongManager.initialize();
		DialogueManager.initialize();

		bloodRushManager = new BloodRushManager();
		visualNovelManager = new VisualNovelManager();
		visualNovelManager.register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (bloodRushManager != null) {
				bloodRushManager.updateLobotomyEffectFade();
			}
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommands.literal("goonblock")
				.executes(ctx -> {
					ctx.getSource().sendFeedback(Component.literal("§dGoonBlock §7- /goonblock <harp|vn|journal|config>"));
					ctx.getSource().sendFeedback(Component.literal("§7Config: " + (GoonBlockConfig.chatCategory.enableChatModification ? "§aON" : "§cOFF") + " §7Visual: " + (GoonBlockConfig.chatCategory.enableVisualNovel ? "§aON" : "§cOFF") + " §7Pronoun: " + switch(GoonBlockConfig.chatCategory.genderIndex){case 0->"Male";case 1->"Female";default->"Pet";}));
					return 1;
				})
				.then(ClientCommands.literal("harp").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new CustomSongSelect()));
					return 1;
				}))
				.then(ClientCommands.literal("song").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new CustomSongSelect()));
					return 1;
				}))
				.then(ClientCommands.literal("vn").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> visualNovelManager.showWelcomeScript());
					return 1;
				}))
				.then(ClientCommands.literal("visual").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> visualNovelManager.showWelcomeScript());
					return 1;
				}))
				.then(ClientCommands.literal("journal").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> visualNovelManager.showScript("/assets/goonblock/scripts/dungeonJournal.json"));
					return 1;
				}))
				.then(ClientCommands.literal("config").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new ConfigScreen(null)));
					return 1;
				})));
			dispatcher.register(ClientCommands.literal("harp").executes(ctx -> {
				ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new CustomSongSelect()));
				return 1;
			}));
			dispatcher.register(ClientCommands.literal("goonblockconfig").executes(ctx -> {
				ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new ConfigScreen(null)));
				return 1;
			}));
		});

		GoonBlock.LOGGER.info("GoonBlock core managers initialized: BloodRush, CustomSong, Dialogue, VisualNovel + harp (/goonblock harp, /harp)");
	}
}
