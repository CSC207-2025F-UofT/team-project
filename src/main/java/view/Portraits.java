package view;

import java.awt.Color;

import interface_adapter.hud.Mood;
import view.PortraitLook.HairStyle;

/**
 * Who looks like what. The player, the don and the characters in
 * dialogues.json each have a look here, under their id.
 *
 * A character that has no look yet still gets a face: one is put
 * together from their id, so the same character always looks the same.
 * To give a new character their own face, add a line to lookFor().
 */
public final class Portraits {

    /** The id the player's own face goes by. */
    public static final String PLAYER_ID = "player";
    /** The id of Sam, the residence don who explains the game. */
    public static final String DON_ID = "don";

    private static final Color[] SKIN_TONES = {
        new Color(255, 224, 196), new Color(240, 200, 160), new Color(214, 164, 120),
        new Color(172, 122, 84), new Color(122, 82, 56)
    };
    private static final Color[] HAIR_COLOURS = {
        new Color(40, 32, 30), new Color(92, 58, 36), new Color(176, 122, 60),
        new Color(120, 124, 132), new Color(150, 60, 44)
    };
    private static final Color[] CLOTHES_COLOURS = {
        new Color(0, 42, 92), new Color(22, 138, 74), new Color(126, 94, 214),
        new Color(198, 80, 40), new Color(60, 70, 90)
    };
    private static final Color[] BACKGROUNDS = {
        new Color(222, 232, 248), new Color(226, 242, 232), new Color(246, 236, 220),
        new Color(238, 228, 246)
    };

    private Portraits() {
        // Only static helpers, so nobody needs to make one.
    }

    public static PortraitLook lookFor(String characterId) {
        if (PLAYER_ID.equals(characterId)) {
            // A first-year in a navy UofT hoodie.
            return new PortraitLook(SKIN_TONES[1], HAIR_COLOURS[1], CLOTHES_COLOURS[0], BACKGROUNDS[0],
                    HairStyle.SHORT, false, Mood.OKAY);
        }
        if (DON_ID.equals(characterId)) {
            // Sam: upper-year, relaxed, has seen every kind of first week.
            return new PortraitLook(SKIN_TONES[3], HAIR_COLOURS[0], CLOTHES_COLOURS[1], BACKGROUNDS[1],
                    HairStyle.LONG, true, Mood.CHEERFUL);
        }
        if ("shawarma_lady".equals(characterId)) {
            // Twenty years at the truck: grey bun, red apron.
            return new PortraitLook(SKIN_TONES[2], HAIR_COLOURS[3], CLOTHES_COLOURS[3], BACKGROUNDS[2],
                    HairStyle.BUN, false, Mood.OKAY);
        }
        if ("stressed_ta".equals(characterId)) {
            // Has not slept since the weekend, and it shows.
            return new PortraitLook(SKIN_TONES[0], HAIR_COLOURS[0], CLOTHES_COLOURS[4], BACKGROUNDS[3],
                    HairStyle.MESSY, true, Mood.WORN_OUT);
        }
        return makeUpLook(characterId);
    }

    /** Picks each part from the character's id, so they always come out the same. */
    private static PortraitLook makeUpLook(String characterId) {
        int number = characterId == null ? 0 : Math.abs(characterId.hashCode() % 10000);
        HairStyle[] styles = HairStyle.values();
        return new PortraitLook(
                SKIN_TONES[number % SKIN_TONES.length],
                HAIR_COLOURS[(number / 5) % HAIR_COLOURS.length],
                CLOTHES_COLOURS[(number / 25) % CLOTHES_COLOURS.length],
                BACKGROUNDS[(number / 125) % BACKGROUNDS.length],
                styles[(number / 3) % styles.length],
                number % 3 == 0,
                Mood.OKAY);
    }
}
