package nejcgo.goonblock.client.gui;

import nejcgo.goonblock.classes.Script;
import nejcgo.goonblock.classes.ScriptPage;
import nejcgo.goonblock.util.VisualNovelManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

import java.util.Random;

public class ScriptRenderer extends Screen {
    private final Script script;
    private int currentPageIndex = 0;
    private Identifier sprite;
    private long startTime;
    private int phase = 0; // 0 slide-in, 1 script

    private final double transitionLength = 800;
    private final Identifier textBox = Identifier.fromNamespaceAndPath("goonblock", "textures/gui/visual/textBox.png");
    private final int textBoxWidth = 358;
    private final int textBoxHeight = 96;

    private String fullTextForPage;
    private String visibleText = "";
    private int characterIndex = 0;
    private int tickCounter = 0;
    private int charCounter = 0;
    private final int TICKS_PER_CHARACTER = 1;
    private final int CHARS_PER_SOUND = 2;
    private boolean isPageFinished = false;

    private final Random random = new Random();
    private final String soundEffect = "random.orb"; // 1.8.9 name; mapped to minecraft:entity.experience_orb.pickup in modern, keep fallback

    public ScriptRenderer(Script script) {
        super(Component.literal("Visual Novel"));
        this.script = script;
        this.startTime = System.currentTimeMillis();
        ScriptPage currentPage = script.getPages().get(currentPageIndex);
        this.fullTextForPage = currentPage.getText();
        try {
            this.sprite = Identifier.fromNamespaceAndPath("goonblock", "textures/gui/visual/" + currentPage.getSprite());
        } catch (Exception e) {
            this.sprite = Identifier.fromNamespaceAndPath("goonblock", "textures/gui/visual/troll.png");
        }
    }

    private static double easeOutBack(double x) {
        if (x > 1) return 1;
        double c1 = 1.70158;
        double c3 = c1 + 1;
        return 1 + c3 * Math.pow(x - 1, 3) + c1 * Math.pow(x - 1, 2);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        // smoother fading overlay: alpha eases with transition
        double elapsed = System.currentTimeMillis() - startTime;
        double prog = Math.min(1.0, elapsed / transitionLength);
        double eased = easeOutBack(prog);
        int overlayAlpha = (int) (eased * 0x80);
        graphics.fill(0, 0, this.width, this.height, (overlayAlpha << 24));

        if (phase == 0) {
            int y = (this.height / 2) + 280 - (int) (eased * 200);
            // fade textBox in with same eased alpha - use blit then overlay with transparent fill to fake fade (since blit has no alpha param)
            graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textBox, (this.width - textBoxWidth) / 2, y, 0, 0, textBoxWidth, textBoxHeight, textBoxWidth, textBoxHeight);
            // subtle white fade overlay that fades out as eased approaches 1
            int fadeAlpha = (int) ((1.0 - eased) * 120);
            if (fadeAlpha > 0) graphics.fill((this.width - textBoxWidth) / 2, y, (this.width + textBoxWidth) / 2, y + textBoxHeight, (fadeAlpha << 24) | 0xFFFFFF);
        } else if (phase == 1) {
            graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, sprite, this.width / 2 - 63, this.height / 2 - 40, 0, 0, 126, 221, 126, 221);
            graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textBox, (this.width - textBoxWidth) / 2, this.height / 2 + 80, 0, 0, textBoxWidth, textBoxHeight, textBoxWidth, textBoxHeight);

            if (fullTextForPage != null) {
                float tx = (float) (this.width - textBoxWidth) / 2 + 48;
                float ty = (float) this.height / 2 + 100;
                String toRender = visibleText != null && !visibleText.isEmpty() ? visibleText : (phase == 1 && tickCounter == 0 ? "" : fullTextForPage);
                // Fallback: if still empty due to early tick, show at least first chars or full text for debugging
                if (toRender.isEmpty() && fullTextForPage != null && !fullTextForPage.isEmpty() && isPageFinished) toRender = fullTextForPage;
                if (!toRender.isEmpty()) {
                    long pageTime = System.currentTimeMillis() - startTime - (long) transitionLength;
                    float textAlpha = Math.min(1.0f, pageTime / 300f);
                    if (textAlpha < 0) textAlpha = 1.0f;
                    int alpha = (int) (textAlpha * 255);
                    int color = (alpha << 24) | 0xFFFFFF;
                    // Use String variant so § codes are parsed by Font directly (more reliable than Component.literal)
                    // Manual word wrap using font.split on Component but then render each line as string
                    // Split via font: use Component.literal and then render each FormattedCharSequence - keep § handling via raw string fallback
                    var lines = this.font.split(Component.literal(toRender), 264);
                    if (lines.isEmpty()) {
                        // fallback: render raw string without split (ensures text appears at least as single line)
                        graphics.text(this.font, toRender, (int) tx, (int) ty, color, true);
                    } else {
                        for (var line : lines) {
                            graphics.text(this.font, line, (int) tx, (int) ty, color, true);
                            ty += this.font.lineHeight;
                        }
                    }
                }
                if (isPageFinished) {
                    int hintAlpha = 150 + (int) (50 * Math.sin(System.currentTimeMillis() / 300.0));
                    int hintColor = (hintAlpha << 24) | 0xAAAAAA;
                    graphics.text(this.font, Component.literal("§7[Click to continue]"), (this.width - textBoxWidth) / 2 + 250, this.height / 2 + 160, hintColor, false);
                }
                // Debug: if fullTextForPage is null, show error
                if (fullTextForPage == null) {
                    graphics.text(this.font, Component.literal("§c[No text: null]"), (this.width - textBoxWidth) / 2 + 48, this.height / 2 + 110, 0xFF5555, false);
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (phase == 0 && System.currentTimeMillis() - startTime > transitionLength) {
            phase = 1;
        }
        if (phase == 1) {
            if (isPageFinished) return;
            tickCounter++;
            if (tickCounter >= TICKS_PER_CHARACTER) {
                tickCounter = 0;
                // slight pauses
                if (characterIndex > 0 && characterIndex <= fullTextForPage.length()) {
                    String prefix = fullTextForPage.substring(0, characterIndex);
                    if (prefix.endsWith(" ")) { tickCounter = -1; charCounter++; }
                    if (prefix.endsWith(",")) { tickCounter = -2; charCounter++; }
                    if (prefix.endsWith(".") || prefix.endsWith("!") || prefix.endsWith("?")) { tickCounter = -3; charCounter += 2; }
                }
                characterIndex++;
                charCounter++;
                try {
                    while (fullTextForPage.substring(0, characterIndex).endsWith("§")) characterIndex += 2;
                } catch (Exception ignored) {}
                try {
                    visibleText = fullTextForPage.substring(0, characterIndex);
                } catch (Exception e) {
                    characterIndex--;
                    visibleText = fullTextForPage;
                }
                try {
                    if (characterIndex < fullTextForPage.length() && characterIndex > 0 && fullTextForPage.charAt(characterIndex - 1) != ' ' && charCounter >= CHARS_PER_SOUND) {
                        Minecraft mc = Minecraft.getInstance();
                        Identifier sid = Identifier.fromNamespaceAndPath("minecraft", "entity.experience_orb.pickup");
                        mc.getSoundManager().play(new SimpleSoundInstance(sid, SoundSource.MASTER, 0.5f, 1f + random.nextFloat() / 2, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
                        charCounter = 0;
                    }
                } catch (Exception e) { finish(); }
                if (characterIndex >= fullTextForPage.length()) isPageFinished = true;
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == 0) {
            if (phase == 0) return true;
            if (isPageFinished) advanceToNextPage();
            else finishCurrentPage();
            return true;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (isPageFinished) advanceToNextPage(); else finishCurrentPage();
        return true;
    }

    public void advanceToNextPage() {
        currentPageIndex++;
        if (currentPageIndex >= script.getPages().size()) { finish(); return; }
        ScriptPage currentPage = script.getPages().get(currentPageIndex);
        this.fullTextForPage = currentPage.getText();
        this.visibleText = "";
        this.characterIndex = 0;
        this.tickCounter = 0;
        this.charCounter = 0;
        this.isPageFinished = false;
        try {
            this.sprite = Identifier.fromNamespaceAndPath("goonblock", "textures/gui/visual/" + currentPage.getSprite());
        } catch (Exception e) {
            this.sprite = Identifier.fromNamespaceAndPath("goonblock", "textures/gui/visual/troll.png");
        }
    }

    private void finishCurrentPage() {
        this.isPageFinished = true;
        this.visibleText = this.fullTextForPage;
        this.characterIndex = this.fullTextForPage.length();
    }

    public void finish() {
        phase = 2;
        isPageFinished = true;
        if (VisualNovelManager.currentRenderer == this) VisualNovelManager.currentRenderer = null;
        Minecraft.getInstance().setScreenAndShow(null);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { finish(); }
}
