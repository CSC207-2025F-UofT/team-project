package entity;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocationTest {

    private Location openOn(Set<Integer> days) {
        return new Location("exam_hall", "Exam Hall", "Tiny desks.", days, false, List.of(), List.of());
    }

    @Test
    void noOpenDaysMeansOpenEveryDay() {
        Location residence = openOn(Set.of());
        for (int day = 1; day <= GameState.TOTAL_DAYS; day++) {
            assertTrue(residence.isOpenOn(day));
            assertNull(residence.closedReason(day));
        }
    }

    @Test
    void openOnlyOnItsOpenDays() {
        Location examHall = openOn(Set.of(3, 6));

        assertTrue(examHall.isOpenOn(3));
        assertTrue(examHall.isOpenOn(6));
        assertFalse(examHall.isOpenOn(1));
        assertFalse(examHall.isOpenOn(7));
    }

    @Test
    void closedReasonNamesTheOpenDays() {
        assertEquals("Exam Hall is closed today. It is only open on Days 3 and 6.",
                openOn(Set.of(6, 3)).closedReason(1));
        assertEquals("Exam Hall is closed today. It is only open on Days 1, 2 and 3.",
                openOn(Set.of(1, 2, 3)).closedReason(7));
        assertEquals("Exam Hall is closed today. It is only open on Day 4.",
                openOn(Set.of(4)).closedReason(1));
    }
}
