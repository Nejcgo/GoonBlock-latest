package nejcgo.goonblock.util;

public class RoastProfile {
    private final String text;
    private final String expressionKey;
    private final String soundEventKey;

    public RoastProfile(String text, String expressionKey, String soundEventKey) {
        this.text = text;
        this.expressionKey = expressionKey;
        this.soundEventKey = soundEventKey;
    }

    public String getText() { return text; }
    public String getExpressionKey() { return expressionKey; }
    public String getSoundEventKey() { return soundEventKey; }
}
