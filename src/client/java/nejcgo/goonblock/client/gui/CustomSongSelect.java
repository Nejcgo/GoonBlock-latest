package nejcgo.goonblock.client.gui;

import nejcgo.goonblock.classes.CustomSong;
import nejcgo.goonblock.util.CustomSongManager;
import nejcgo.goonblock.util.GoonblockFunctions;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.*;

public class CustomSongSelect extends Screen {
    private final Map<ItemStack, CustomSong> songButtons = new HashMap<>();
    private final Map<Integer, ItemStack> buttonLocations = new HashMap<>();
    private final Identifier CHEST_GUI = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/container/generic_54.png");
    private final ItemStack GLASS_PANE = new ItemStack(Blocks.STAINED_GLASS_PANE.black());
    private final List<Integer> GLASS_PANE_SLOTS = Arrays.asList(0,1,2,3,4,5,6,7,8,9,17,18,26,27,35,36,44,45,46,47,48,49,50,51,52,53);

    public CustomSongSelect() {
        super(Component.literal("Select Song"));
    }

    @Override
    protected void init() {
        super.init();
        // Lazy reload: ResourceManager may not have been ready at startup, so ensure songs are loaded when GUI opens
        if (CustomSongManager.getAllSongs().isEmpty()) {
            CustomSongManager.loadAllSongs();
        }
        songButtons.clear();
        buttonLocations.clear();
        CustomSong[] allSongs = CustomSongManager.getAllSongs().toArray(new CustomSong[0]);
        int i = 10;
        for (CustomSong song : allSongs) {
            ItemStack item = new ItemStack(Items.BOOK);
            List<String> desc = Arrays.asList(
                    "§8" + song.difficulty, "",
                    "§7" + song.description, "",
                    "§7Rewards:", "§9+5 Carpal Tunnel", "", "§eClick to Play!"
            );
            GoonblockFunctions.setDisplayName(item, "§a" + song.name, desc);
            songButtons.put(item, song);
            buttonLocations.put(i, item);
            i++;
            if ((i + 2) % 9 == 0) i += 2;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, CHEST_GUI, (this.width - 176) / 2, (this.height - 221) / 2, 0, 0, 176, 221, 256, 256);

        for (int slot : GLASS_PANE_SLOTS) {
            GoonblockFunctions.renderItemIntoChestGuiSlot(graphics, GLASS_PANE, this.width, this.height, slot, 6);
        }
        for (int slot : buttonLocations.keySet()) {
            GoonblockFunctions.renderItemIntoChestGuiSlot(graphics, buttonLocations.get(slot), this.width, this.height, slot, 6);
        }

        Integer hoveredSlot = GoonblockFunctions.getSlotFromMousePosition(mouseX, mouseY, this.width, this.height, 6);
        if (hoveredSlot != null) {
            ItemStack hovered = buttonLocations.get(hoveredSlot);
            if (hovered != null) {
                List<Component> tooltip = new ArrayList<>();
                tooltip.add(hovered.getHoverName());
                var lore = hovered.get(net.minecraft.core.component.DataComponents.LORE);
                if (lore != null) {
                    for (var line : lore.lines()) tooltip.add(line);
                }
                graphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == 0) {
            Integer hoveredSlot = GoonblockFunctions.getSlotFromMousePosition(event.x(), event.y(), this.width, this.height, 6);
            if (hoveredSlot != null) {
                ItemStack hovered = buttonLocations.get(hoveredSlot);
                if (hovered != null) {
                    CustomSong songToPlay = songButtons.get(hovered);
                    if (songToPlay != null) {
                        this.minecraft.setScreenAndShow(new CustomHarpGui(songToPlay));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
