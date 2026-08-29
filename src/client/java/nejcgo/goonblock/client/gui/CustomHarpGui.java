package nejcgo.goonblock.client.gui;

import nejcgo.goonblock.classes.CustomSong;
import nejcgo.goonblock.classes.HarpNote;
import nejcgo.goonblock.util.GoonblockFunctions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class CustomHarpGui extends Screen {
    private final CustomSong song;
    private long songStartTime;

    private final int TRACK_COUNT = 7;
    private int trackWidth;
    private int tracksStartX;
    private final int waitTime = 2000;
    private long songLengthMs;
    private int stepTime;

    private final List<ItemStack> woolList = new ArrayList<>();
    private ItemStack quartzBlock;
    private final int backgroundColour = 0xFF909090;

    int xSize = 176;
    int ySize = 186;

    private final Identifier chestTexture = Identifier.fromNamespaceAndPath("goonblock", "textures/gui/harp/customHarpGUI.png");

    public CustomHarpGui(CustomSong songToPlay) {
        super(Component.literal("Custom Harp"));
        this.song = songToPlay;
    }

    @Override
    protected void init() {
        super.init();
        this.songStartTime = System.currentTimeMillis();
        this.trackWidth = 18;
        this.tracksStartX = this.width / 2 - (trackWidth * TRACK_COUNT) / 2 + 1;
        this.stepTime = Math.round((60f / (song.bpm * 2)) * 1000);

        woolList.add(new ItemStack(Blocks.WOOL.pink()));
        woolList.add(new ItemStack(Blocks.WOOL.yellow()));
        woolList.add(new ItemStack(Blocks.WOOL.lime()));
        woolList.add(new ItemStack(Blocks.WOOL.green()));
        woolList.add(new ItemStack(Blocks.WOOL.purple()));
        woolList.add(new ItemStack(Blocks.WOOL.blue()));
        woolList.add(new ItemStack(Blocks.WOOL.lightBlue()));
        woolList.add(new ItemStack(Blocks.WOOL.black()));

        quartzBlock = new ItemStack(Blocks.QUARTZ_BLOCK);

        songLengthMs = 0L;
        for (HarpNote note : song.notes) {
            note.hit = false;
            note.missed = false;
            if (songLengthMs < note.offset) songLengthMs = note.offset;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        long elapsedTime = System.currentTimeMillis() - songStartTime;
        drawTracks(graphics);
        drawFallingNotes(graphics, elapsedTime - waitTime);
        String title = song.name + " - by " + song.author;
        graphics.centeredText(this.font, Component.literal(title), this.width / 2, 10, 0xFFFFFF);
    }

    @Override
    public void tick() {
        super.tick();
        long elapsedTime = System.currentTimeMillis() - songStartTime;
        if (elapsedTime > songLengthMs + waitTime + 2000) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSoundManager() != null) {
                Identifier sid = Identifier.fromNamespaceAndPath("minecraft", "entity.player.levelup");
                mc.getSoundManager().play(new SimpleSoundInstance(sid, SoundSource.MASTER, 3f, 1f, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
            }
            GoonblockFunctions.sendChatMessage(Minecraft.getInstance(), "§d[Harp] §aSong completed!");
            GoonblockFunctions.sendChatMessage(Minecraft.getInstance(), "§d[Harp] §fYou suck §a§lass §fmy boy!");
            Minecraft.getInstance().setScreenAndShow(null);
        }
    }

    private void drawTracks(GuiGraphicsExtractor graphics) {
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, chestTexture, (this.width - xSize) / 2, (this.height - ySize) / 2, 0, 0, xSize, ySize, xSize, ySize);
    }

    private void drawFallingNotes(GuiGraphicsExtractor graphics, long elapsedTime) {
        double curStep = Math.floor((double) elapsedTime / stepTime);
        for (HarpNote note : song.notes) {
            if (note.hit) continue;
            long noteOffsetMs = note.offset;
            long timeUntilHit = noteOffsetMs - elapsedTime;
            double noteStep = Math.floor((double) noteOffsetMs / stepTime) - curStep;
            if (timeUntilHit <= song.noteDurationMs && timeUntilHit > -200 && noteStep < 8) {
                int y = (int) (((double) (this.height - this.xSize) / 2) + 147 - (noteStep * 18));
                int x = tracksStartX + (note.track * trackWidth);
                graphics.fill(x, y - 8, x + 16, y + 8, backgroundColour);
                int woolColour = note.track < 7 ? note.track : 0;
                if (noteStep != 0) {
                    graphics.item(woolList.get(woolColour), x, y - 9);
                } else {
                    graphics.item(quartzBlock, x, y - 9);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == 0) {
            long elapsedTime = System.currentTimeMillis() - songStartTime - waitTime;
            double mouseX = event.x();
            if (mouseX > tracksStartX && mouseX < tracksStartX + trackWidth * TRACK_COUNT) {
                HarpNote best = getHarpNote((int) mouseX, elapsedTime);
                if (best != null) {
                    best.hit = true;
                    playNoteSound(best.pitch, best.customSound);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    private HarpNote getHarpNote(int mouseX, long elapsedTime) {
        int clickedTrack = (mouseX - tracksStartX) / trackWidth;
        HarpNote best = null;
        long smallest = Long.MAX_VALUE;
        for (HarpNote note : song.notes) {
            if (note.track == clickedTrack && !note.hit && !note.missed) {
                long diff = Math.abs(elapsedTime - note.offset + 50);
                if (diff < 250 && diff < smallest) {
                    smallest = diff;
                    best = note;
                }
            }
        }
        return best;
    }

    private void playNoteSound(int noteIndex, String customSound) {
        float pitch = (float) Math.pow(2.0, (noteIndex - 12.0) / 12.0);
        Minecraft mc = Minecraft.getInstance();
        Identifier sid;
        if (customSound == null) {
            sid = Identifier.fromNamespaceAndPath("minecraft", "block.note_block.harp");
        } else {
            sid = customSound.contains(":") ? Identifier.parse(customSound) : Identifier.fromNamespaceAndPath("goonblock", customSound);
        }
        mc.getSoundManager().play(new SimpleSoundInstance(sid, SoundSource.RECORDS, 2f, pitch, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
