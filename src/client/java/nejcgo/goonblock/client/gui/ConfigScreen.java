package nejcgo.goonblock.client.gui;

import nejcgo.goonblock.classes.GoonBlockConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("GoonBlock Config"));
        this.parent = parent;
    }

    private static String onOff(boolean v) { return v ? "§aON" : "§cOFF"; }
    private static String genderName(int i) { return switch (i) { case 0 -> "Male"; case 1 -> "Female"; default -> "Pet"; }; }
    private static String tipName(int i) { return switch (i) { case 0 -> "None"; case 1 -> "Rare"; default -> "Frequent"; }; }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 40;
        int w = 200;
        int h = 20;
        int gap = 24;

        addRenderableWidget(Button.builder(Component.literal("Chat Replacement: " + onOff(GoonBlockConfig.chatCategory.enableChatModification)), b -> {
            GoonBlockConfig.chatCategory.enableChatModification = !GoonBlockConfig.chatCategory.enableChatModification;
            GoonBlockConfig.save();
            this.rebuildWidgets();
        }).bounds(cx - w/2, y, w, h).build());
        y += gap;
        addRenderableWidget(Button.builder(Component.literal("Positive reinforcement: " + onOff(GoonBlockConfig.chatCategory.enableGoodBoy)), b -> {
            GoonBlockConfig.chatCategory.enableGoodBoy = !GoonBlockConfig.chatCategory.enableGoodBoy;
            GoonBlockConfig.save();
            this.rebuildWidgets();
        }).bounds(cx - w/2, y, w, h).build());
        y += gap;
        addRenderableWidget(Button.builder(Component.literal("Visual Novel: " + onOff(GoonBlockConfig.chatCategory.enableVisualNovel)), b -> {
            GoonBlockConfig.chatCategory.enableVisualNovel = !GoonBlockConfig.chatCategory.enableVisualNovel;
            GoonBlockConfig.save();
            this.rebuildWidgets();
        }).bounds(cx - w/2, y, w, h).build());
        y += gap;
        addRenderableWidget(Button.builder(Component.literal("Pronoun: " + genderName(GoonBlockConfig.chatCategory.genderIndex)), b -> {
            GoonBlockConfig.chatCategory.genderIndex = (GoonBlockConfig.chatCategory.genderIndex + 1) % 3;
            GoonBlockConfig.save();
            this.rebuildWidgets();
        }).bounds(cx - w/2, y, w, h).build());
        y += gap;
        addRenderableWidget(Button.builder(Component.literal("Tips: " + tipName(GoonBlockConfig.chatCategory.tipFrequencyIndex)), b -> {
            GoonBlockConfig.chatCategory.tipFrequencyIndex = (GoonBlockConfig.chatCategory.tipFrequencyIndex + 1) % 3;
            GoonBlockConfig.save();
            this.rebuildWidgets();
        }).bounds(cx - w/2, y, w, h).build());
        y += gap + 6;
        addRenderableWidget(Button.builder(Component.literal("Reset first-time welcome"), b -> {
            GoonBlockConfig.hasShownFirstTimeMessage = false;
            GoonBlockConfig.save();
            b.setMessage(Component.literal("§aReset!"));
        }).bounds(cx - w/2, y, w, h).build());
        y += gap + 6;
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(cx - 100, this.height - 30, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, Component.literal("GoonBlock Config"), this.width / 2, 15, 0xFFFFFF);
        graphics.centeredText(this.font, Component.literal("§7config/goonblock.json (Fabric)"), this.width / 2, 28, 0xAAAAAA);
    }

    @Override
    public void onClose() {
        GoonBlockConfig.save();
        if (this.minecraft != null) this.minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
