package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocationTest {

    @Test
    void keepsNameAndCoordinates() {
        Location location = new Location("CN Tower", 43.6426, -79.3871);

        assertEquals("CN Tower", location.getName());
        assertEquals(43.6426, location.getLatitude());
        assertEquals(-79.3871, location.getLongitude());
    }

    @Test
    void acceptsTheEdgesOfTheMap() {
        new Location("North Pole", 90, 0);
        new Location("Date line", -90, -180);
        new Location("Date line", 0, 180);
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Location(" ", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Location(null, 0, 0));
    }

    @Test
    void rejectsCoordinatesOffTheMap() {
        assertThrows(IllegalArgumentException.class, () -> new Location("Too far north", 90.1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Location("Too far east", 0, 180.5));
    }

    @Test
    void equalWhenNameAndCoordinatesMatch() {
        assertEquals(new Location("A", 1, 2), new Location("A", 1, 2));
        assertEquals(new Location("A", 1, 2).hashCode(), new Location("A", 1, 2).hashCode());
        assertNotEquals(new Location("A", 1, 2), new Location("A", 1, 3));
    }
}
