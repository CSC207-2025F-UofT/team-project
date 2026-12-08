package view;

import java.awt.Color;

import interface_adapter.hud.Mood;

/**
 * What one character looks like: their colours, their hair, whether
 * they wear glasses, and the expression they have when nothing special
 * is going on. A Portrait draws a face from one of these.
 */
public class PortraitLook {

    /** The hair shapes a Portrait knows how to draw. */
    public enum HairStyle {
        SHORT, LONG, BUN, MESSY
    }

    private final Color skin;
    private final Color hair;
    private final Color clothes;
    private final Color background;
    private final HairStyle hairStyle;
    private final boolean glasses;
    private final Mood usualMood;

    public PortraitLook(Color skin, Color hair, Color clothes, Color background,
                        HairStyle hairStyle, boolean glasses, Mood usualMood) {
        this.skin = skin;
        this.hair = hair;
        this.clothes = clothes;
        this.background = background;
        this.hairStyle = hairStyle;
        this.glasses = glasses;
        this.usualMood = usualMood;
    }

    public Color getSkin() {
        return skin;
    }

    public Color getHair() {
        return hair;
    }

    public Color getClothes() {
        return clothes;
    }

    /** The colour of the circle behind the character. */
    public Color getBackground() {
        return background;
    }

    public HairStyle getHairStyle() {
        return hairStyle;
    }

    public boolean hasGlasses() {
        return glasses;
    }

    /** The expression this character has until something changes it. */
    public Mood getUsualMood() {
        return usualMood;
    }
}
