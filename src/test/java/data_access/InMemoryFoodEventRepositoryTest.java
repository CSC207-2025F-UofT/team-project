package data_access;

import entity.Building;
import entity.FoodEvent;
import entity.FoodType;
import entity.Location;
import entity.Subject;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class InMemoryFoodEventRepositoryTest {

    @Test
    void testSaveFoodEvent() {
        InMemoryFoodEventRepository repository =
                new InMemoryFoodEventRepository();

        FoodEvent event = new FoodEvent(
                "001",
                "Free Pizza",
                "Pizza available at Bahen",
                new Location(
                        new Building("ba", "Bahen Centre", 43.6596, -79.3977),
                        "2250"
                ),
                Set.of(FoodType.SNACK),
                Set.of(Subject.COMPUTER_SCIENCE),
                false,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );

        repository.save(event);

        assertEquals(1, repository.getAllEvents().size());
        assertEquals("001",
                repository.getAllEvents().get(0).getEventId());
    }

    @Test
    void testGetFoodEventById() {
        InMemoryFoodEventRepository repository =
                new InMemoryFoodEventRepository();

        FoodEvent event = new FoodEvent(
                "001",
                "Free Pizza",
                "Pizza available at Bahen",
                new Location(
                        new Building("ba", "Bahen Centre", 43.6596, -79.3977),
                        "2250"
                ),
                Set.of(FoodType.SNACK),
                Set.of(Subject.COMPUTER_SCIENCE),
                false,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );

        repository.save(event);

        FoodEvent result = repository.getFoodEventById("001");

        assertEquals("001", result.getEventId());
    }

    @Test
    void testGetFoodEventByIdNotFound() {
        InMemoryFoodEventRepository repository =
                new InMemoryFoodEventRepository();

        FoodEvent result = repository.getFoodEventById("999");

        assertNull(result);
    }

    @Test
    void testRemoveFromActiveListings() {
        InMemoryFoodEventRepository repository =
                new InMemoryFoodEventRepository();

        FoodEvent event = new FoodEvent(
                "001",
                "Free Pizza",
                "Pizza available at Bahen",
                new Location(
                        new Building("ba", "Bahen Centre", 43.6596, -79.3977),
                        "2250"
                ),
                Set.of(FoodType.SNACK),
                Set.of(Subject.COMPUTER_SCIENCE),
                false,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );

        repository.save(event);

        repository.removeFromActiveListings("001");

        assertEquals(0, repository.getAllActiveEvents().size());
    }

    @Test
    void testGetAllActiveEvents() {
        InMemoryFoodEventRepository repository =
                new InMemoryFoodEventRepository();

        FoodEvent event = new FoodEvent(
                "001",
                "Free Pizza",
                "Pizza available at Bahen",
                new Location(
                        new Building("ba", "Bahen Centre", 43.6596, -79.3977),
                        "2250"
                ),
                Set.of(FoodType.SNACK),
                Set.of(Subject.COMPUTER_SCIENCE),
                false,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );

        repository.save(event);

        List<FoodEvent> activeEvents = repository.getAllActiveEvents();

        assertEquals(1, activeEvents.size());
        assertEquals("001", activeEvents.get(0).getEventId());
    }
    @Test
    void testGetAllEvents() {
        InMemoryFoodEventRepository repository =
                new InMemoryFoodEventRepository();

        FoodEvent event = new FoodEvent(
                "001",
                "Free Pizza",
                "Pizza available at Bahen",
                new Location(
                        new Building("ba", "Bahen Centre", 43.6596, -79.3977),
                        "2250"
                ),
                Set.of(FoodType.SNACK),
                Set.of(Subject.COMPUTER_SCIENCE),
                false,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );

        repository.save(event);

        List<FoodEvent> events = repository.getAllEvents();

        assertEquals(1, events.size());
        assertEquals("001", events.get(0).getEventId());
    }
}