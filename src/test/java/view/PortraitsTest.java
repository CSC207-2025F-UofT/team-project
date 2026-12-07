package view;

import interface_adapter.hud.Mood;
import org.junit.jupiter.api.Test;
import view.PortraitLook.HairStyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Who looks like what (Story 14). */
class PortraitsTest {

    @Test
    void thePlayerAndTheDonHaveTheirOwnLooks() {
        PortraitLook player = Portraits.lookFor(Portraits.PLAYER_ID);
        PortraitLook don = Portraits.lookFor(Portraits.DON_ID);

        assertEquals(HairStyle.SHORT, player.getHairStyle());
        assertEquals(Mood.OKAY, player.getUsualMood());
        assertEquals(HairStyle.LONG, don.getHairStyle());
        assertTrue(don.hasGlasses());
        assertEquals(Mood.CHEERFUL, don.getUsualMood());
    }

    @Test
    void theStressedTaAlwaysLooksWornOut() {
        PortraitLook ta = Portraits.lookFor("stressed_ta");

        assertEquals(Mood.WORN_OUT, ta.getUsualMood());
        assertEquals(HairStyle.MESSY, ta.getHairStyle());
        assertTrue(ta.hasGlasses());
    }

    @Test
    void theShawarmaLadyHasHerBun() {
        assertEquals(HairStyle.BUN, Portraits.lookFor("shawarma_lady").getHairStyle());
    }

    @Test
    void aCharacterWithoutALookStillGetsAFaceAndKeepsIt() {
        PortraitLook first = Portraits.lookFor("duo_owl");
        PortraitLook again = Portraits.lookFor("duo_owl");

        assertNotNull(first.getSkin());
        assertNotNull(first.getHair());
        assertNotNull(first.getClothes());
        assertEquals(first.getSkin(), again.getSkin());
        assertEquals(first.getHair(), again.getHair());
        assertEquals(first.getHairStyle(), again.getHairStyle());
        assertEquals(Mood.OKAY, first.getUsualMood());
    }

    @Test
    void aMissingIdDoesNotBreakAnything() {
        assertNotNull(Portraits.lookFor(null));
        assertNotNull(Portraits.lookFor(""));
    }
}
