package entity;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EntityEnumsTest {
    @Test
    void difficultyDeclarationOrderAndLabelsMatchRequiredPriorityAndChoices() {
        assertArrayEquals(new DifficultyLevel[]{DifficultyLevel.DIFFICULT, DifficultyLevel.AVERAGE, DifficultyLevel.EASY},
                DifficultyLevel.values());
        assertEquals("Difficult", DifficultyLevel.DIFFICULT.getDisplayName());
        assertEquals("Average", DifficultyLevel.AVERAGE.getDisplayName());
        assertEquals("Easy", DifficultyLevel.EASY.getDisplayName());
        for (DifficultyLevel difficulty : DifficultyLevel.values()) {
            assertEquals(difficulty.getDisplayName(), difficulty.toString());
        }
    }

    @Test
    void countryChoicesHaveDistinctTwoLetterCodesAndNonemptyDisplayNames() {
        assertEquals(Country.CA, Country.values()[0]);
        assertEquals("Canada", Country.CA.getDisplayName());
        Set<String> codes = new HashSet<>();
        for (Country country : Country.values()) {
            assertTrue(country.name().matches("[A-Z]{2}"));
            assertTrue(codes.add(country.name()));
            assertNotNull(country.getDisplayName());
            assertFalse(country.getDisplayName().isEmpty());
            assertEquals(country.getDisplayName(), country.toString());
        }
    }

    @Test
    void sortingChoicesExposeNamesAndDescriptionsForMonitoringControls() {
        assertEquals(3, SortingStrategy.values().length);
        for (SortingStrategy strategy : SortingStrategy.values()) {
            assertNotNull(strategy.getDisplayName());
            assertFalse(strategy.getDisplayName().isEmpty());
            assertNotNull(strategy.getContext());
            assertFalse(strategy.getContext().isEmpty());
            assertTrue(strategy.toString().contains(strategy.getDisplayName()));
            assertTrue(strategy.toString().contains(strategy.getContext()));
        }
    }
}
