package entity;

public class PackingItem {

    private final String itemId;
    private final String tripId;
    private final String name;
    private final int quantity;
    private boolean packed;

    public PackingItem(
            String itemId,
            String tripId,
            String name,
            int quantity,
            boolean packed) {

        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Item ID cannot be empty.");
        }

        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Trip ID cannot be empty.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Item name cannot be empty.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        this.itemId = itemId;
        this.tripId = tripId;
        this.name = name.trim();
        this.quantity = quantity;
        this.packed = packed;
    }

    public String getItemId() {
        return itemId;
    }

    public String getTripId() {
        return tripId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isPacked() {
        return packed;
    }

    public void setPacked(boolean packed) {
        this.packed = packed;
    }
}
