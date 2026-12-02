package support;

import entity.Collectable;
import entity.Game;
import entity.ItemLock;
import entity.Room;
import entity.Trivia;
import entity.TriviaLock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Two forward rooms with visible keys and a hidden item in the final room. */
public final class MovementFixtures {
    private MovementFixtures() { }

    public static Game twoRoomGame() {
        Room first = room("first", Optional.of("second"),
                Map.of("first-key", item("first-key", true)), Set.of("first-key"));
        Room second = room("second", Optional.empty(),
                Map.of("second-key", item("second-key", true), "hidden", item("hidden", false)),
                Set.of("second-key"));
        return game(first, second);
    }

    public static Collectable item(String id, boolean visible) {
        return new Collectable(id, id + " label", id + " description", visible);
    }

    public static Room room(String id, Optional<String> next, Map<String, Collectable> items,
                            Set<String> requiredIds) {
        return new Room(id, id + " name", id + " description",
                new TriviaLock(id + "-question", "Exit question", "Question passed.",
                        Optional.of(new Trivia("Enter the exit code.", List.of(), "PASS"))),
                new ItemLock(id + "-door", "Exit door", "Door opened.", requiredIds),
                next, Map.of(), items);
    }

    public static Game game(Room... rooms) {
        Map<String, Room> world = new LinkedHashMap<>();
        for (Room room : rooms) world.put(room.id(), room);
        return new Game("Movement story", "Find the exit.", world, rooms[0].id());
    }

    public static void completeGates(Game game) {
        Room room = game.currentRoom();
        game.useItems(room.doorLock().id());
        game.submitAnswer(room.exitChallenge().id(), "PASS");
    }
}
