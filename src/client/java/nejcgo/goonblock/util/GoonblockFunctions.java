package nejcgo.goonblock.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

public class GoonblockFunctions {

        public static Identifier getPlayerSkin(Minecraft mc) {
            if (mc.player != null) {
                return mc.player.getSkin().body().id();
            }
            return null;
        }


    public static Component sendChatMessage(Minecraft mc, String messageString) {
        if (mc.player == null) return null;
        Component comp = Component.literal(messageString);
        mc.player.sendSystemMessage(comp);
        return comp;
    }

    public static ItemStack setDisplayName(ItemStack stack, String name, List<String> loreList) {
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        if (loreList != null && !loreList.isEmpty()) {
            List<Component> loreComponents = new ArrayList<>();
            for (String s : loreList) loreComponents.add(Component.literal(s));
            stack.set(DataComponents.LORE, new ItemLore(loreComponents));
        }
        return stack;
    }

    public static void renderItemIntoChestGuiSlot(GuiGraphicsExtractor graphics, ItemStack item, int guiWidth, int guiHeight, int slot, int numRows) {
        int slotX = slot % 9;
        int slotY = slot / 9;
        int itemX = (guiWidth - 176) / 2 + 8 + slotX * 18;
        int itemY = (guiHeight - 17 - 96 - numRows * 18) / 2 + 18 + slotY * 18;
        graphics.item(item, itemX, itemY);
    }

    public static void renderItemIntoInventoryGuiSlot(GuiGraphicsExtractor graphics, ItemStack item, int guiWidth, int guiHeight, int slot, int numRows) {
        int slotX = slot % 9;
        int slotY = (slot - 9) / 9;
        int itemX = (guiWidth - 176) / 2 + 8 + slotX * 18;
        int itemY = (guiHeight - 17 - 96 - numRows * 18) / 2 + 140 + slotY * 18;
        graphics.item(item, itemX, itemY);
    }

    public static void renderItemIntoHotbarGuiSlot(GuiGraphicsExtractor graphics, ItemStack item, int guiWidth, int guiHeight, int slot, int numRows) {
        int slotX = slot % 9;
        int slotY = slot / 9;
        int itemX = (guiWidth - 176) / 2 + 8 + slotX * 18;
        int itemY = (guiHeight - 17 - 96 - numRows * 18) / 2 + 198 + slotY * 18;
        graphics.item(item, itemX, itemY);
    }

    public static Integer getSlotFromMousePosition(double mouseX, double mouseY, int guiWidth, int guiHeight, int numRows) {
        double left = (guiWidth - 176) / 2.0 + 6;
        double top = (guiHeight - 17 - 96 - numRows * 18) / 2.0 + 17;
        if (mouseX > left && mouseY > top) {
            int slotX = (int) ((mouseX - left) / 18);
            int slotY = (int) ((mouseY - top) / 18);
            if (slotX < 0 || slotX >= 9) return null;
            if (slotY < 0 || slotY >= 54) return null;
            return slotY * 9 + slotX;
        }
        return null;
    }
}
