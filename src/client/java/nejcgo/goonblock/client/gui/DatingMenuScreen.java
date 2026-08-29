package nejcgo.goonblock.client.gui;

import nejcgo.goonblock.dating.DatingManager;
import nejcgo.goonblock.dating.RomanceableNpc;
import nejcgo.goonblock.util.GoonblockFunctions;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class DatingMenuScreen extends Screen {
    private static final Logger LOGGER = LoggerFactory.getLogger(DatingMenuScreen.class);
    private static final Identifier CHEST_BG =
            Identifier.fromNamespaceAndPath("minecraft", "textures/gui/container/generic_54.png");
    private static final int GUI_WIDTH = 176, GUI_HEIGHT = 222, SLOT_COUNT = 54;

    private final RomanceableNpc npc;
    private final ItemStack[] slots = new ItemStack[SLOT_COUNT];

    public DatingMenuScreen(RomanceableNpc npc) {
        super(Component.literal(npc != null && !npc.displayName.isBlank() ? npc.displayName : "Dating"));
        this.npc = npc;
        LOGGER.info("[GoonBlock] DatingMenu for {} ({})", npc != null ? npc.displayName : "null", npc != null ? npc.id : "-");
    }

    private int left() { return (width - GUI_WIDTH) / 2; }
    private int top()  { return (height - GUI_HEIGHT) / 2; }

    private static ItemStack stack(ItemStack s, String name, String... lore) {
        GoonblockFunctions.setDisplayName(s, name, List.of(lore));
        return s;
    }

    @Override
    protected void init() {
        super.init();
        if (npc == null) { onClose(); return; }

        Arrays.fill(slots, stack(new ItemStack(Blocks.STAINED_GLASS_PANE.gray()), ""));
        int hearts = Math.min(10, DatingManager.getHearts(npc.id));

        slots[4] = stack(new ItemStack(Items.PLAYER_HEAD), "§c" + npc.displayName,
                "§7Romanceable NPC",
                "§7Affection: §d" + hearts + "§7/§d10 §c❤",
                "§7Heart events every §d2 §7hearts.");

        // slots 10-16: 7 visible hearts, scaled from 0-10
        int filled = Math.round(hearts * 7f / 10f);   // or Math.min(hearts, 7) if you prefer 1:1 up to 7
        for (int i = 0; i < 7; i++) {
            boolean full = i < filled;
            slots[10 + i] = stack(
                    new ItemStack(full ? Blocks.STAINED_GLASS_PANE.red() : Blocks.STAINED_GLASS_PANE.white()),
                    (full ? "§c❤" : "§7♡") + " Heart " + (i + 1),
                    full ? "§7Earned" : "§7Not yet earned");
        }

        slots[28] = stack(new ItemStack(Items.OAK_SIGN), "§eTalk",
                "§7Talk to " + npc.displayName, "§7Grants §a+10 §7friendship",
                "§7Cooldown: §e10-30m", "§7Correct: §a+30 §7/ wrong: §c-30");
        slots[30] = stack(new ItemStack(Items.BOOK), "§bHeart Events",
                "§7View story events", "§7Every §d2 §7hearts");
        slots[32] = stack(new ItemStack(Items.CHEST), "§aGift",
                "§7Give a gift", "§76h cooldown");
        slots[34] = stack(new ItemStack(Blocks.ROSE_BUSH), "§dDate / Romance",
                "§7Choose your relationship");
        slots[49] = stack(new ItemStack(Items.BARRIER), "§cClose", "§7Close menu");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        Inventory inventory = null;
        if (minecraft.player != null) inventory = minecraft.player.getInventory();

        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, CHEST_BG,
                left(), top(), 0, 0, GUI_WIDTH, GUI_HEIGHT, 256, 256);
        graphics.text(this.font, this.title, left() + 8, top() + 6, 0xFF404040, false);

        for (int i = 0; i < SLOT_COUNT; i++) {
            if (slots[i] != null)
                GoonblockFunctions.renderItemIntoChestGuiSlot(graphics, slots[i], this.width, this.height, i, 6);
        }

        if (inventory != null) {
            for (int i = 9; i < 36; i++) {
                GoonblockFunctions.renderItemIntoInventoryGuiSlot(graphics, inventory.getItem(i), this.width, this.height, i, 6);
            }

            for (int i = 0; i < 9; i++) {
                GoonblockFunctions.renderItemIntoHotbarGuiSlot(graphics, inventory.getItem(i), this.width, this.height, i, 6);
            }
        }

        Integer hovered = GoonblockFunctions.getSlotFromMousePosition(mouseX, mouseY, this.width, this.height, 6);
        if (hovered != null && hovered >= 0 && hovered < SLOT_COUNT && slots[hovered] != null) {
            List<Component> tip = new ArrayList<>();
            tip.add(slots[hovered].getHoverName());
            var lore = slots[hovered].get(DataComponents.LORE);
            if (lore != null) tip.addAll(lore.lines());
            graphics.setTooltipForNextFrame(this.font, tip, Optional.empty(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        Integer hovered = GoonblockFunctions.getSlotFromMousePosition(event.x(), event.y(), this.width, this.height, 6);
        if (hovered != null && hovered >= 0 && hovered < SLOT_COUNT && event.button() == 0) {
            switch (hovered) {
                case 49 -> { onClose(); return true; }
                case 28 -> { msg("§e[" + npc.displayName + "] §7Talking... (+10 affection)"); return true; }
                case 30 -> { msg("§bNo heart events unlocked for " + npc.displayName + " yet."); return true; }
                case 32 -> { msg("§aGift menu coming soon (6h cooldown)."); return true; }
                case 34 -> { msg("§dReach §c10§d hearts to confess to " + npc.displayName + "!"); return true; }
                default -> {
                    if ((hovered >= 10 && hovered <= 14) || (hovered >= 19 && hovered <= 23)) {
                        msg("§d" + npc.displayName + " §7hearts: §c" + DatingManager.getHearts(npc.id) + "§7/§c10");
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    private void msg(String text) {
        if (minecraft != null && minecraft.player != null)
            minecraft.player.sendSystemMessage(Component.literal(text));
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreenAndShow(null);
    }
}