package data_access;

import entity.Activity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryActivityDataAccessObjectTest {

    private Activity createActivity(
            String id,
            String tripId,
            int day,
            int hour) {

        return new Activity(
                id,
                tripId,
                "Activity " + id,
                LocalDate.of(2027, 1, day),
                LocalTime.of(hour, 0),
                LocalTime.of(hour + 1, 0),
                "Tokyo",
                "Test description"
        );
    }

    @Test
    void testSaveAndFindById() {
        InMemoryActivityDataAccessObject dao =
                new InMemoryActivityDataAccessObject();

        Activity activity = createActivity(
                "a1", "trip-001", 10, 9);

        dao.save(activity);

        Activity found = dao.findById("a1");

        assertNotNull(found);
        assertEquals("a1", found.getActivityId());
        assertEquals("trip-001", found.getTripId());
    }

    @Test
    void testFindByTripId() {
        InMemoryActivityDataAccessObject dao =
                new InMemoryActivityDataAccessObject();

        dao.save(createActivity(
                "a1", "trip-001", 10, 9));

        dao.save(createActivity(
                "a2", "trip-001", 10, 12));

        dao.save(createActivity(
                "a3", "trip-002", 11, 10));

        assertEquals(2,
                dao.findByTripId("trip-001").size());

        assertEquals(1,
                dao.findByTripId("trip-002").size());
    }

    @Test
    void testActivitiesAreSortedByDateAndTime() {
        InMemoryActivityDataAccessObject dao =
                new InMemoryActivityDataAccessObject();

        dao.save(createActivity(
                "a3", "trip-001", 11, 10));

        dao.save(createActivity(
                "a2", "trip-001", 10, 12));

        dao.save(createActivity(
                "a1", "trip-001", 10, 9));

        List<Activity> result =
                dao.findByTripId("trip-001");

        assertEquals("a1", result.get(0).getActivityId());
        assertEquals("a2", result.get(1).getActivityId());
        assertEquals("a3", result.get(2).getActivityId());
    }

    @Test
    void testDeleteActivity() {
        InMemoryActivityDataAccessObject dao =
                new InMemoryActivityDataAccessObject();

        dao.save(createActivity(
                "a1", "trip-001", 10, 9));

        dao.delete("a1");

        assertNull(dao.findById("a1"));
    }

    @Test
    void testDeleteByTripId() {
        InMemoryActivityDataAccessObject dao =
                new InMemoryActivityDataAccessObject();

        dao.save(createActivity(
                "a1", "trip-001", 10, 9));

        dao.save(createActivity(
                "a2", "trip-001", 10, 12));

        dao.save(createActivity(
                "a3", "trip-002", 11, 10));

        dao.deleteByTripId("trip-001");

        assertTrue(
                dao.findByTripId("trip-001").isEmpty());

        assertEquals(1,
                dao.findByTripId("trip-002").size());
    }

    @Test
    void testSaveMakesDefensiveCopy() {
        InMemoryActivityDataAccessObject dao =
                new InMemoryActivityDataAccessObject();

        Activity original = createActivity(
                "a1", "trip-001", 10, 9);

        dao.save(original);

        Activity retrieved = dao.findById("a1");

        assertNotSame(original, retrieved);
        assertEquals(original.getName(), retrieved.getName());
    }

    @Test
    void testMissingActivityReturnsNull() {
        InMemoryActivityDataAccessObject dao =
                new InMemoryActivityDataAccessObject();

        assertNull(dao.findById("missing"));
    }
}
