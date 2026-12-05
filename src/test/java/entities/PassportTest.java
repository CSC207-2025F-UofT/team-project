package entities;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PassportTest {
    private Passport passport;

    @BeforeEach
    void setUp() {
        passport = new Passport("u1");
    }

    /** Makes a stamp with the given id from the given country. */
    private DishStamp stamp(String stampId, String countryCode) {
        Dish dish = new Dish("d-" + stampId, "Some dish", countryCode, null, null, "", false);
        return new DishStamp(stampId, dish, LocalDate.of(2026, 11, 1), PlaceType.HOME, 5, "", "");
    }

    @Test
    void removingAnExistingStampReturnsTrueAndRemovesIt() {
        passport.addStamp(stamp("s1", "THA"));
        passport.addStamp(stamp("s2", "ETH"));

        assertTrue(passport.removeStamp("s1"));

        assertEquals(1, passport.getStamps().size());
        assertEquals("s2", passport.getStamps().get(0).getId());
    }

    @Test
    void removingAnUnknownIdReturnsFalseAndChangesNothing() {
        passport.addStamp(stamp("s1", "THA"));

        assertFalse(passport.removeStamp("does-not-exist"));

        assertEquals(1, passport.getStamps().size());
        assertTrue(passport.hasTried("THA"));
    }

    @Test
    void removingACountrysOnlyStampForgetsTheCountry() {
        passport.addStamp(stamp("s1", "THA"));
        passport.addStamp(stamp("s2", "ETH"));

        passport.removeStamp("s1");

        assertFalse(passport.hasTried("THA"));
        assertFalse(passport.countriesTried().contains("THA"));
        assertTrue(passport.countriesTried().contains("ETH"));
    }

    @Test
    void removingOneOfTwoStampsKeepsTheCountry() {
        passport.addStamp(stamp("s1", "THA"));
        passport.addStamp(stamp("s2", "THA"));

        passport.removeStamp("s1");

        assertTrue(passport.hasTried("THA"));
        assertEquals(1, passport.stampsFor("THA").size());
    }
}
