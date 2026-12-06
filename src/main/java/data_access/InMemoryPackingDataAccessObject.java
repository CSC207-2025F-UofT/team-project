package data_access;

import entity.PackingItem;
import use_case.packing_checklist.PackingGateway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryPackingDataAccessObject
        implements PackingGateway {

    private final Map<String, PackingItem> items = new HashMap<>();

    @Override
    public void save(PackingItem item) {
        items.put(item.getItemId(), copyOf(item));
    }

    @Override
    public PackingItem findById(String itemId) {
        PackingItem item = items.get(itemId);
        return item == null ? null : copyOf(item);
    }

    @Override
    public List<PackingItem> findByTripId(String tripId) {
        List<PackingItem> result = new ArrayList<>();

        for (PackingItem item : items.values()) {
            if (item.getTripId().equals(tripId)) {
                result.add(copyOf(item));
            }
        }

        return result;
    }

    @Override
    public void delete(String itemId) {
        items.remove(itemId);
    }

    @Override
    public void deleteByTripId(String tripId) {
        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Trip ID cannot be empty.");
        }

        items.values().removeIf(
                item -> item.getTripId().equals(tripId));
    }

    private PackingItem copyOf(PackingItem item) {
        return new PackingItem(
                item.getItemId(),
                item.getTripId(),
                item.getName(),
                item.getQuantity(),
                item.isPacked()
        );
    }
}
