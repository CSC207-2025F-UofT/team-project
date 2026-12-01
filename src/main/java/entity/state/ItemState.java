package entity.state;

import java.util.Objects;
import java.util.Optional;

/** The location and visibility of one physical item at the time of saving. */
public final class ItemState {
    private final String collectableId;
    private final ItemLocation location;
    private final Optional<String> roomId;
    private final boolean revealed;

    public ItemState(String collectableId, ItemLocation location, Optional<String> roomId, boolean revealed) {
        if (collectableId == null || collectableId.isBlank()) {
            throw new IllegalArgumentException("A collectable ID is required");
        }
        this.location = Objects.requireNonNull(location, "location");
        this.roomId = Objects.requireNonNull(roomId, "roomId");
        if (location == ItemLocation.ROOM && roomId.filter(id -> !id.isBlank()).isEmpty()) {
            throw new IllegalArgumentException("A room item requires a room ID");
        }
        if (location == ItemLocation.INVENTORY && (roomId.isPresent() || !revealed)) {
            throw new IllegalArgumentException("An inventory item must be revealed and have no room ID");
        }
        this.collectableId = collectableId;
        this.revealed = revealed;
    }

    public String collectableId() {
        return collectableId;
    }

    public ItemLocation location() {
        return location;
    }

    public Optional<String> roomId() {
        return roomId;
    }

    public boolean revealed() {
        return revealed;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ItemState)) {
            return false;
        }
        ItemState that = (ItemState) other;
        return collectableId.equals(that.collectableId) && location == that.location
                && roomId.equals(that.roomId) && revealed == that.revealed;
    }

    @Override
    public int hashCode() {
        return Objects.hash(collectableId, location, roomId, revealed);
    }
}
