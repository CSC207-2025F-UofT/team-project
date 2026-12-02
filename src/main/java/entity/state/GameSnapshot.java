package entity.state;

import entity.GameStatus;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Immutable progress for one game. The matching story template supplies room layout and rules. */
public final class GameSnapshot {
    public static final int SCHEMA_VERSION = 4;

    private final int schemaVersion;
    private final String templateId;
    private final int templateVersion;
    private final String currentRoomId;
    private final GameStatus status;
    private final Map<String, String> generatedValues;
    private final List<ItemState> items;
    private final List<ObjectState> objects;
    private final List<LockState> locks;

    public GameSnapshot(int schemaVersion, String templateId, int templateVersion, String currentRoomId,
                        GameStatus status, Map<String, String> generatedValues, List<ItemState> items,
                        List<ObjectState> objects, List<LockState> locks) {
        if (schemaVersion != SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported save schema: " + schemaVersion);
        }
        if (templateVersion < 1) {
            throw new IllegalArgumentException("Template version must be positive");
        }
        this.schemaVersion = schemaVersion;
        this.templateId = requireText(templateId, "templateId");
        this.templateVersion = templateVersion;
        this.currentRoomId = requireText(currentRoomId, "currentRoomId");
        this.status = Objects.requireNonNull(status, "status");
        this.generatedValues = Map.copyOf(generatedValues);
        this.generatedValues.forEach((key, value) -> {
            requireText(key, "generated value key");
            requireText(value, "generated value");
        });
        this.items = List.copyOf(items);
        this.objects = List.copyOf(objects);
        this.locks = List.copyOf(locks);
        validateUniqueIds();
    }

    private void validateUniqueIds() {
        Set<String> ids = new HashSet<>();
        // Many items can refer to one room. Each item, object and lock has its own world ID.
        ids.add(currentRoomId);
        items.forEach(item -> item.roomId().ifPresent(ids::add));
        items.forEach(item -> addUnique(ids, item.collectableId()));
        objects.forEach(object -> addUnique(ids, object.id()));
        locks.forEach(lock -> addUnique(ids, lock.lockId()));
    }

    private static void addUnique(Set<String> ids, String id) {
        if (!ids.add(id)) {
            throw new IllegalArgumentException("Duplicate world ID: " + id);
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must contain text");
        }
        return value;
    }

    public int schemaVersion() {
        return schemaVersion;
    }

    public String templateId() {
        return templateId;
    }

    public int templateVersion() {
        return templateVersion;
    }

    public String currentRoomId() {
        return currentRoomId;
    }

    public GameStatus status() {
        return status;
    }

    public Map<String, String> generatedValues() {
        return generatedValues;
    }

    public List<ItemState> items() {
        return items;
    }

    public List<ObjectState> objects() {
        return objects;
    }

    public List<LockState> locks() {
        return locks;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof GameSnapshot)) {
            return false;
        }
        GameSnapshot that = (GameSnapshot) other;
        return schemaVersion == that.schemaVersion && templateId.equals(that.templateId)
                && templateVersion == that.templateVersion && currentRoomId.equals(that.currentRoomId)
                && status == that.status && generatedValues.equals(that.generatedValues)
                && items.equals(that.items) && objects.equals(that.objects) && locks.equals(that.locks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(schemaVersion, templateId, templateVersion, currentRoomId, status,
                generatedValues, items, objects, locks);
    }
}
