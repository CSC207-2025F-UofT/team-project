package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class AdopterPreferencesTest {

    @Test
    void gettersReturnConstructorValues() {
        AdopterPreferences prefs = new AdopterPreferences(true, false, true, false, true, Species.CAT);

        assertTrue(prefs.hasChildren());
        assertFalse(prefs.hasOtherPets());
        assertTrue(prefs.canHandleMedicalNeeds());
        assertFalse(prefs.canHandleKitten());
        assertTrue(prefs.canHandlePregnantAnimal());
        assertEquals(Species.CAT, prefs.getPreferredSpecies());
    }

    @Test
    void nullSpeciesMeansNoPreference() {
        AdopterPreferences prefs = new AdopterPreferences(false, false, false, false, false, null);

        assertNull(prefs.getPreferredSpecies());
    }

    @Test
    void sameValuesAreEqual() {
        AdopterPreferences a = new AdopterPreferences(true, true, false, false, true, Species.CAT);
        AdopterPreferences b = new AdopterPreferences(true, true, false, false, true, Species.CAT);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentValuesAreNotEqual() {
        AdopterPreferences a = new AdopterPreferences(true, true, false, false, true, Species.CAT);
        AdopterPreferences b = new AdopterPreferences(true, true, false, false, true, null);

        assertNotEquals(a, b);
        assertNotEquals(a, null);
        assertNotEquals(a, "not preferences");
    }

    @Test
    void preferencesMadeWithoutTheQuietHomeAnswerCountAsQuiet() {
        assertTrue(new AdopterPreferences(false, false, false, false, false, null).hasQuietHome());
    }

    @Test
    void theQuietHomeAnswerIsKeptAndPartOfEquality() {
        final AdopterPreferences noisy = new AdopterPreferences(false, false, false, false, false, null, false);

        assertFalse(noisy.hasQuietHome());
        assertFalse(noisy.equals(new AdopterPreferences(false, false, false, false, false, null, true)));
    }

    @Test
    void equalsIgnoresOtherTypesAndHashCodeMatchesEqualValues() {
        final AdopterPreferences a = new AdopterPreferences(true, true, false, false, true, Species.CAT);
        final AdopterPreferences b = new AdopterPreferences(true, true, false, false, true, Species.CAT);

        assertFalse(a.equals("not preferences"));
        assertFalse(a.equals(null));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void sameInstanceIsEqualAndEachFieldMattersForEquality() {
        final AdopterPreferences base = new AdopterPreferences(true, true, true, true, true, Species.CAT, true);

        assertTrue(base.equals(base));
        assertFalse(base.equals(new AdopterPreferences(false, true, true, true, true, Species.CAT, true)));
        assertFalse(base.equals(new AdopterPreferences(true, false, true, true, true, Species.CAT, true)));
        assertFalse(base.equals(new AdopterPreferences(true, true, false, true, true, Species.CAT, true)));
        assertFalse(base.equals(new AdopterPreferences(true, true, true, false, true, Species.CAT, true)));
        assertFalse(base.equals(new AdopterPreferences(true, true, true, true, false, Species.CAT, true)));
        assertFalse(base.equals(new AdopterPreferences(true, true, true, true, true, null, true)));
    }
}
