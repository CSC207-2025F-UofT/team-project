package data_access;

import entity.GameState;
import entity.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the real locations.json, so a typo is caught by the tests instead of by a player. */
class JsonLocationDataAccessObjectTest {

    private final JsonLocationDataAccessObject locations = new JsonLocationDataAccessObject("locations.json");

    @Test
    void theMapHasTheFiveBuildingsInOrder() {
        List<String> ids = locations.getAllLocations().stream().map(Location::getId).toList();

        assertEquals(List.of("residence", "robarts", "bahen", "food_trucks", "exam_hall"), ids);
    }

    @Test
    void theGameStartsAtABuildingThatExists() {
        assertNotNull(locations.getLocation(GameState.START_LOCATION_ID));
    }

    @Test
    void everyBuildingHasANameAndDescription() {
        for (Location location : locations.getAllLocations()) {
            assertFalse(location.getName().isBlank(), location.getId());
            assertFalse(location.getDescription().isBlank(), location.getId());
        }
    }

    @Test
    void bahenIsClosedOnlyOnDaySeven() {
        Location bahen = locations.getLocation("bahen");
        for (int day = 1; day <= 6; day++) {
            assertTrue(bahen.isOpenOn(day));
        }
        assertFalse(bahen.isOpenOn(7));
    }

    @Test
    void examHallIsOpenOnlyOnDaysThreeAndSix() {
        Location examHall = locations.getLocation("exam_hall");
        for (int day = 1; day <= GameState.TOTAL_DAYS; day++) {
            assertEquals(day == 3 || day == 6, examHall.isOpenOn(day), "day " + day);
        }
    }

    @Test
    void theFoodTrucksCloseInBadWeatherAndTheShawarmaLadyIsThere() {
        Location foodTrucks = locations.getLocation("food_trucks");

        assertTrue(foodTrucks.isClosedInBadWeather());
        assertEquals(List.of("shawarma_lady"), foodTrucks.getNpcIds());
    }

    @Test
    void unknownIdGivesNull() {
        assertNull(locations.getLocation("narnia"));
    }

    @Test
    void missingFileThrowsAnExceptionThatNamesTheFile() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> new JsonLocationDataAccessObject("no_such_file.json"));

        assertTrue(e.getMessage().contains("no_such_file.json"));
    }
}
