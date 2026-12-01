package use_case;

import entity.*;
import entity.state.*;
import java.util.*;
import java.util.function.Function;
import java.util.regex.*;
import java.util.stream.Collectors;

/** Builds new runtime components from immutable definitions and one session's generated values. */
public final class GameFactory {
    private final Random random;
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^{}]+)}");

    public GameFactory(Random random) { this.random = Objects.requireNonNull(random); }

    public Game create(StoryTemplate template) {
        TemplateValidator.validate(template);
        Map<String, String> values = new LinkedHashMap<>();
        template.randomizationRules.forEach((key, rule) -> values.put(key, rule.generate(random)));
        Map<String, Room> rooms = buildRooms(template, values);
        return new Game(resolve(template.title, values), resolve(template.background, values), rooms,
                template.startingRoomId, template.id, template.version, values);
    }

    /** Rebuilds an independent session using only the template and saved progress. */
    public Game restore(StoryTemplate template, GameSnapshot saved) {
        if (saved.schemaVersion() != GameSnapshot.SCHEMA_VERSION
                || !template.id.equals(saved.templateId()) || template.version != saved.templateVersion()) {
            throw new IllegalArgumentException("Save schema or story template version does not match");
        }
        TemplateValidator.validate(template);
        Map<String, String> values = saved.generatedValues();
        if (!values.keySet().equals(template.randomizationRules.keySet())) {
            throw new IllegalArgumentException("Saved generated values do not match the template keys");
        }
        template.randomizationRules.forEach((key, rule) -> {
            if (!rule.accepts(values.get(key))) throw new IllegalArgumentException("Invalid generated value for " + key);
        });

        SavedProgress progress = new SavedProgress(saved);
        Map<String, Room> rooms = buildRooms(template, values, Optional.of(progress));
        progress.checkConsumed();
        // Inventory display order follows acquisition order in the save, not template declaration order.
        List<Collectable> inventory = saved.items().stream().filter(item -> item.location() == ItemLocation.INVENTORY)
                .map(item -> progress.heldItems.get(item.collectableId())).collect(Collectors.toList());
        return new Game(resolve(template.title, values), resolve(template.background, values), rooms,
                template.startingRoomId, saved, inventory);
    }

    static String resolve(String source, Map<String, String> values) {
        String result = PLACEHOLDER.matcher(source).replaceAll(match -> {
            String value = values.get(match.group(1));
            if (value == null) throw new IllegalArgumentException("Unknown placeholder " + match.group());
            return Matcher.quoteReplacement(value);
        });
        if (result.contains("${")) throw new IllegalArgumentException("Malformed placeholder in " + source);
        return result;
    }

    static Map<String, Room> buildRooms(StoryTemplate template, Map<String, String> values) {
        return buildRooms(template, values, Optional.empty());
    }

    private static Map<String, Room> buildRooms(StoryTemplate template, Map<String, String> values,
                                                 Optional<SavedProgress> saved) {
        Function<String, String> text = source -> resolve(source, values);
        Map<String, Room> rooms = new LinkedHashMap<>();
        for (RoomDefinition room : template.rooms) {
            Map<String, Collectable> items = new LinkedHashMap<>();
            for (CollectableDefinition item : template.items) {
                if (!room.id.equals(item.roomId)) continue;
                Optional<ItemState> state = saved.map(progress -> progress.takeItem(item));
                Collectable physical = new Collectable(item.id, text.apply(item.name), text.apply(item.description),
                        state.map(ItemState::revealed).orElse(item.initiallyRevealed));
                if (state.map(ItemState::location).orElse(ItemLocation.ROOM) == ItemLocation.INVENTORY) {
                    saved.orElseThrow().heldItems.put(item.id, physical);
                } else {
                    items.put(item.id, physical);
                }
            }
            Map<String, Interactable> objects = new LinkedHashMap<>();
            for (InteractableDefinition obj : room.interactables) {
                Optional<ObjectState> state = saved.map(progress -> progress.take(progress.objects, obj.id));
                objects.put(obj.id, buildObject(obj, text, state));
            }
            ItemLockDefinition door = room.doorLock;
            TriviaLockDefinition lock = room.exitChallenge;
            TriviaLock challenge = buildChallenge(lock, text, saved.map(progress -> progress.take(progress.locks, lock.id)));
            LockState gate = saved.map(progress -> progress.take(progress.locks, door.id))
                    .orElseGet(() -> new LockState(door.id, false, Optional.empty()));
            if (gate.trivia().isPresent()) throw new IllegalArgumentException("Unexpected question on " + door.id);
            rooms.put(room.id, new Room(room.id, text.apply(room.name), text.apply(room.description),
                    challenge,
                    new ItemLock(door.id, text.apply(door.description), text.apply(door.successText),
                            door.requiredItemIds, gate.unlocked()),
                    room.nextRoomId, objects, items));
        }
        return rooms;
    }

    private static Interactable buildObject(InteractableDefinition obj, Function<String, String> text,
                                             Optional<ObjectState> saved) {
        Map<String, Action> actions = new LinkedHashMap<>();
        for (ActionDefinition a : obj.actions) {
            List<Condition> conditions = a.preconditions.stream()
                    .map(c -> new ObjectStateCondition(c.objectId, c.key, c.value)).collect(Collectors.toList());
            List<Effect> effects = a.effects.stream()
                    .map(c -> new SetObjectStateEffect(c.objectId, c.key, c.value)).collect(Collectors.toList());
            actions.put(a.id, new Action(a.id, text.apply(a.label), a.requiredItemId, a.appearingItemIds,
                    text.apply(a.resultText), a.repeatable, conditions, effects));
        }
        Map<String, String> modes = new LinkedHashMap<>();
        obj.descriptionsByMode.forEach((key, desc) -> modes.put(key, text.apply(desc)));
        String name = text.apply(obj.name);
        if (saved.isPresent()) {
            return new Interactable(obj.id, name, modes, obj.initialState, obj.allowedStateValues, actions, saved.get());
        }
        return new Interactable(obj.id, name, modes, obj.initialState, obj.allowedStateValues, actions);
    }

    private static TriviaLock buildChallenge(TriviaLockDefinition lock, Function<String, String> text,
                                              Optional<LockState> saved) {
        Optional<TriviaState> authored = lock.initialTrivia.map(q -> new TriviaState(text.apply(q.prompt),
                q.choices.stream().map(text).collect(Collectors.toList()), text.apply(q.expectedAnswer)));
        Optional<TriviaState> question = saved.isPresent() ? saved.get().trivia() : authored;
        if (lock.spec.source == TriviaSource.TEMPLATE && !question.equals(authored)) {
            throw new IllegalArgumentException("Saved question differs from the authored question: " + lock.id);
        }
        return new TriviaLock(lock.id, text.apply(lock.description), text.apply(lock.successText),
                question.map(q -> new Trivia(q.prompt(), q.choices(), q.expectedAnswer())), lock.spec,
                saved.map(LockState::unlocked).orElse(false));
    }

    /** Each template component consumes exactly one entry of its own kind during construction. */
    private static final class SavedProgress {
        private final Map<String, ItemState> items = new HashMap<>();
        private final Map<String, ObjectState> objects = new HashMap<>();
        private final Map<String, LockState> locks = new HashMap<>();
        private final Map<String, Collectable> heldItems = new HashMap<>();

        SavedProgress(GameSnapshot saved) {
            // GameSnapshot rejects duplicate IDs across these collections.
            saved.items().forEach(item -> items.put(item.collectableId(), item));
            saved.objects().forEach(object -> objects.put(object.id(), object));
            saved.locks().forEach(lock -> locks.put(lock.lockId(), lock));
        }

        private <T> T take(Map<String, T> entries, String id) {
            T state = entries.remove(id);
            if (state == null) throw new IllegalArgumentException("Missing saved state for " + id);
            return state;
        }

        ItemState takeItem(CollectableDefinition item) {
            ItemState saved = take(items, item.id);
            if (saved.location() == ItemLocation.ROOM && !saved.roomId().equals(Optional.of(item.roomId))) {
                throw new IllegalArgumentException("Incorrect saved room for item " + item.id);
            }
            return saved;
        }

        void checkConsumed() {
            if (!items.isEmpty() || !objects.isEmpty() || !locks.isEmpty()) {
                throw new IllegalArgumentException("Save contains IDs outside the story template");
            }
        }
    }
}
