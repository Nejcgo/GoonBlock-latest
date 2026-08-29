package nejcgo.goonblock.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BloodRushManager {
    private boolean inBloodRush = false;
    private long bloodRushStartTime = 0;
    private int deathsDuringRush = 0;

    private boolean showWaifu = false;
    private long waifuDisplayStartTime = 0;
    private final long WAIFU_DISPLAY_DURATION_MS = 7000;
    private RoastProfile currentRoastProfile = null;

    private boolean isLobotomy = false;
    private long lobotomyStartTime;
    private final long LOBOTOMY_DURATION_MS = 3000;
    float lobotomyOpacity = 0.0f;

    private Identifier currentLobotomyImage = null;
    private final Random random = new Random();

    private String currentWaifuName = "asuna";

    private final List<RoastProfile> goodRoasts = new ArrayList<>();
    private final List<RoastProfile> mediumRoasts = new ArrayList<>();
    private final List<RoastProfile> badRoasts = new ArrayList<>();
    private final List<RoastProfile> deathRoasts = new ArrayList<>();

    public BloodRushManager() {
        goodRoasts.add(new RoastProfile("Hmph. Acceptable for a change.", "happy", "good_1"));
        goodRoasts.add(new RoastProfile("Not entirely terrible. I've seen worse... from you.", "neutral", "good_2"));
        mediumRoasts.add(new RoastProfile("Took you long enough. Were you napping?", "annoyed", "medium_1"));
        mediumRoasts.add(new RoastProfile("That was... adequate. Barely.", "condescending", "medium_2"));
        badRoasts.add(new RoastProfile("sybau unc, you're washed...", "angry", "bad_1"));
        badRoasts.add(new RoastProfile("KYS", "condescending", "bad_2"));
        deathRoasts.add(new RoastProfile("Died again? Honestly, just stay down next time.", "angry", "death_1"));
        deathRoasts.add(new RoastProfile("Oh, look, a ghost. How very original of you.", "condescending", "death_2"));
    }

    public void startBloodRush() {
        if (!inBloodRush) {
            this.inBloodRush = true;
            this.bloodRushStartTime = System.currentTimeMillis();
            this.deathsDuringRush = 0;
            this.showWaifu = false;
            System.out.println("Blood Rush Started!");
        }
    }

    public void endBloodRush() {
        if (inBloodRush) {
            this.inBloodRush = false;
            long durationMs = System.currentTimeMillis() - bloodRushStartTime;
            System.out.println("Blood Rush Ended! Time: " + durationMs + "ms, Deaths: " + deathsDuringRush);
            judgePerformance(durationMs, deathsDuringRush);
            if (this.currentRoastProfile != null) {
                this.showWaifu = true;
                this.waifuDisplayStartTime = System.currentTimeMillis();
                String soundId = "goonblock:" + currentWaifuName + "." + currentRoastProfile.getSoundEventKey();
                try {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.getSoundManager() != null) {
                        Identifier sid = Identifier.parse(soundId);
                        SoundEvent event = SoundEvent.createVariableRangeEvent(sid);
                        mc.getSoundManager().play(new SimpleSoundInstance(sid, net.minecraft.sounds.SoundSource.MASTER, 1.0f, 1.0f, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
                        System.out.println("Playing sound: " + soundId);
                    }
                } catch (Exception e) {
                    System.err.println("Error playing sound " + soundId + ": " + e.getMessage());
                }
            }
        }
    }

    public void forceEndBloodRush() { this.inBloodRush = false; }

    public void incrementDeaths() { if (inBloodRush) this.deathsDuringRush++; }

    public void activateLobotomyImageEffect() {
        this.isLobotomy = true;
        this.lobotomyOpacity = 1.0f;
        this.lobotomyStartTime = System.currentTimeMillis();
        int imageNumber = random.nextInt(19) + 1;
        this.currentLobotomyImage = Identifier.fromNamespaceAndPath("goonblock", "textures/gui/lobotomy/lobotomy (" + imageNumber + ").png");
        System.out.println("[GoonBlock] Lobotomy image selected: " + this.currentLobotomyImage);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            try {
                Identifier sid = Identifier.fromNamespaceAndPath("goonblock", "effects.lobotomySfx");
                mc.getSoundManager().play(new SimpleSoundInstance(sid, net.minecraft.sounds.SoundSource.MASTER, 0.8f, 1.0f + random.nextFloat() * 0.1f, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
                System.out.println("[GoonBlock] Playing sound: goonblock:effects.lobotomySfx");
            } catch (Exception e) {
                System.err.println("[GoonBlock] Failed lobotomy sfx: " + e.getMessage());
            }
        }
    }

    public Identifier getCurrentLobotomyImage() { return this.currentLobotomyImage; }
    public boolean isLobotomyEffectActive() { return this.isLobotomy; }
    public float getLobotomyEffectAlpha() { return this.lobotomyOpacity; }

    public void updateLobotomyEffectFade() {
        if (this.isLobotomy) {
            long elapsedTime = System.currentTimeMillis() - this.lobotomyStartTime;
            if (elapsedTime >= LOBOTOMY_DURATION_MS) {
                this.lobotomyOpacity = 0.0f;
                this.isLobotomy = false;
                this.currentLobotomyImage = null;
            } else {
                long fadeStartTime = LOBOTOMY_DURATION_MS / 2;
                if (elapsedTime > fadeStartTime) {
                    this.lobotomyOpacity = 1.0f - ((float)(elapsedTime - fadeStartTime) / (LOBOTOMY_DURATION_MS - fadeStartTime));
                } else {
                    this.lobotomyOpacity = 1.0f;
                }
                if (this.lobotomyOpacity < 0.0f) this.lobotomyOpacity = 0.0f;
                if (this.lobotomyOpacity > 1.0f) this.lobotomyOpacity = 1.0f;
            }
        }
    }

    public boolean canShowLobotomy(){ return isLobotomy; }
    public long getLobotomyStartTime(){ return lobotomyStartTime; }

    private void judgePerformance(long durationMs, int deaths) {
        if (deaths > 0) currentRoastProfile = deathRoasts.get(random.nextInt(deathRoasts.size()));
        else if (durationMs > 45000) currentRoastProfile = badRoasts.get(random.nextInt(badRoasts.size()));
        else if (durationMs > 30000) currentRoastProfile = mediumRoasts.get(random.nextInt(mediumRoasts.size()));
        else currentRoastProfile = goodRoasts.get(random.nextInt(goodRoasts.size()));
    }

    public boolean shouldShowWaifu() {
        if (showWaifu) {
            if (System.currentTimeMillis() - waifuDisplayStartTime > WAIFU_DISPLAY_DURATION_MS) {
                showWaifu = false;
                currentRoastProfile = null;
                return false;
            }
            return true;
        }
        return false;
    }

    public RoastProfile getCurrentRoastProfile() { return currentRoastProfile; }
    public String getCurrentWaifuName() { return currentWaifuName; }
    public boolean isInBloodRush() { return inBloodRush; }
    public void setCurrentWaifuName(String waifuName) {
        this.currentWaifuName = waifuName;
        System.out.println("Current Waifu set to: " + waifuName);
    }
}
