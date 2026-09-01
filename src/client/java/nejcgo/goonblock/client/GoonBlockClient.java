package nejcgo.goonblock.client;

import nejcgo.goonblock.GoonBlock;
import nejcgo.goonblock.classes.GoonBlockConfig;
import nejcgo.goonblock.client.gui.ConfigScreen;
import nejcgo.goonblock.client.gui.CustomSongSelect;
import nejcgo.goonblock.client.gui.DatingMenuScreen;
import nejcgo.goonblock.client.gui.DeltaruneFightRenderer;
import nejcgo.goonblock.dating.RomanceableNpc;
import nejcgo.goonblock.util.BloodRushManager;
import nejcgo.goonblock.util.CustomSongManager;
import nejcgo.goonblock.util.DialogueManager;
import nejcgo.goonblock.util.VisualNovelManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

public class GoonBlockClient implements ClientModInitializer {
	public static BloodRushManager bloodRushManager;
	public static VisualNovelManager visualNovelManager;
	private static RomanceableNpc pendingDatingNpc = null;
	private static int pendingDatingTicks = 0;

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
			if (pendingDatingNpc != null) {
				if (pendingDatingTicks > 0) pendingDatingTicks--;
				if (pendingDatingTicks == 0) {
					System.out.println("[GoonBlock] Auto-closing vanilla mayor menu -> opening dating for " + pendingDatingNpc.displayName);
					client.setScreenAndShow(new DatingMenuScreen(pendingDatingNpc));
					pendingDatingNpc = null;
				}
			}
		});

		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (!player.isShiftKeyDown()) return InteractionResult.PASS;

			String directName = null;
			String custom = null;
			String display = null;
			String base = null;
			try {
				if (entity.getCustomName() != null) custom = entity.getCustomName().getString();
				if (entity.getDisplayName() != null) display = entity.getDisplayName().getString();
				base = entity.getName().getString();
				directName = custom != null && !custom.isBlank() ? custom : (display != null ? display : base);
			} catch (Exception ignored) { return InteractionResult.PASS; }
			System.out.println("[GoonBlock] Clicked entity=" + entity.getClass().getSimpleName() + " base='" + base + "' custom='" + custom + "' display='" + display + "' chosen='" + directName + "' pos=" + entity.position());

			RomanceableNpc npc = RomanceableNpc.findForEntityName(directName);

			// NPC names are dumb. We have to read the armor stand that carries the NPC's nametag instead.
			if (npc == null) {
				try {
					net.minecraft.world.phys.AABB box = entity.getBoundingBox().inflate(0.5, 3.0, 0.5);
					var nearby = world.getEntities(entity, box);
					System.out.println("[GoonBlock] Scanning " + nearby.size() + " nearby entities for NPC names");
					for (var e : nearby) {
						String n = null;
						if (e.getCustomName() != null) n = e.getCustomName().getString();
						else if (e.getDisplayName() != null) n = e.getDisplayName().getString();
						if (n != null && !n.isBlank()) {
							System.out.println("  nearby " + e.getClass().getSimpleName() + " name='" + n + "'");
							var cand = RomanceableNpc.findForEntityName(n);
							if (cand != null) { npc = cand; System.out.println("[GoonBlock] Matched nearby ArmorStand: " + n + " -> " + cand.displayName); break; }
						}
					}
					if (npc == null && entity.getVehicle() != null && entity.getVehicle().getCustomName() != null) {
						String vn = entity.getVehicle().getCustomName().getString();
						npc = RomanceableNpc.findForEntityName(vn);
						if (npc != null) System.out.println("[GoonBlock] Matched vehicle name: " + vn);
					}
				} catch (Exception e) {
					System.err.println("[GoonBlock] Nearby scan failed: " + e.getMessage());
				}
			}

			if (npc != null) {
				net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
				final RomanceableNpc fNpc = npc;
			// override vanilla menu
				pendingDatingNpc = fNpc;
				pendingDatingTicks = 5;
				mc.execute(() -> mc.setScreenAndShow(new DatingMenuScreen(fNpc)));
				mc.execute(() -> { if (mc.player != null) mc.player.sendSystemMessage(Component.literal("§d[GoonBlock] §7Opening dating menu for §c" + fNpc.displayName)); });
				return InteractionResult.SUCCESS;
			}
			if (directName != null) System.out.println("[GoonBlock] No romanceable match for '" + directName + "'");
			return InteractionResult.PASS;
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommands.literal("goonblock")
				.executes(ctx -> {
					ctx.getSource().sendFeedback(Component.literal("§dGoonBlock §7- /goonblock <harp|vn|journal|config|dating|deltarune>"));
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
				.then(ClientCommands.literal("dating").executes(ctx -> {
					var mc = ctx.getSource().getClient();
					mc.execute(() -> mc.setScreenAndShow(new DatingMenuScreen(RomanceableNpc.findForEntityName("Elle"))));
					return 1;
				}))
				.then(ClientCommands.literal("config").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new ConfigScreen(null)));
					return 1;
				}))
				.then(ClientCommands.literal("deltarune").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new DeltaruneFightRenderer()));
					return 1;
				}))
				.then(ClientCommands.literal("deltaruneFight").executes(ctx -> {
					ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new DeltaruneFightRenderer()));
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
			dispatcher.register(ClientCommands.literal("deltarune").executes(ctx -> {
				ctx.getSource().getClient().execute(() -> ctx.getSource().getClient().setScreenAndShow(new DeltaruneFightRenderer()));
				return 1;
			}));
		});

		GoonBlock.LOGGER.info("GoonBlock core managers initialized: BloodRush, CustomSong, Dialogue, VisualNovel + harp (/goonblock harp, /harp)");
	}
}
