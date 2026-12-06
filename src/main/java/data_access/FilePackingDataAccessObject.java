package data_access;

import entity.PackingItem;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.packing_checklist.PackingGateway;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FilePackingDataAccessObject implements PackingGateway {

    private final Path filePath;
    private final Map<String, PackingItem> items = new HashMap<>();

    public FilePackingDataAccessObject(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path is required.");
        }
        this.filePath = filePath;
        loadFromFile();
    }

    @Override
    public synchronized void save(PackingItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Packing item is required.");
        }

        Map<String, PackingItem> updated = copyItems();
        updated.put(item.getItemId(), copyOf(item));

        writeToFile(updated);

        items.clear();
        items.putAll(updated);
    }

    @Override
    public synchronized PackingItem findById(String itemId) {
        PackingItem item = items.get(itemId);
        return item == null ? null : copyOf(item);
    }

    @Override
    public synchronized List<PackingItem> findByTripId(String tripId) {
        List<PackingItem> result = new ArrayList<>();

        for (PackingItem item : items.values()) {
            if (item.getTripId().equals(tripId)) {
                result.add(copyOf(item));
            }
        }

        return result;
    }

    @Override
    public synchronized void delete(String itemId) {
        if (!items.containsKey(itemId)) {
            return;
        }

        Map<String, PackingItem> updated = copyItems();
        updated.remove(itemId);

        writeToFile(updated);

        items.clear();
        items.putAll(updated);
    }


    @Override
    public synchronized void deleteByTripId(String tripId) {

        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Trip ID cannot be empty.");
        }

        Map<String, PackingItem> updated = copyItems();

        boolean changed = updated.values().removeIf(
                item -> item.getTripId().equals(tripId));

        if (!changed) {
            return;
        }

        writeToFile(updated);

        items.clear();
        items.putAll(updated);
    }


    private Map<String, PackingItem> copyItems() {
        Map<String, PackingItem> copy = new HashMap<>();

        for (PackingItem item : items.values()) {
            copy.put(item.getItemId(), copyOf(item));
        }

        return copy;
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

    private void writeToFile(Map<String, PackingItem> data) {
        JSONArray array = new JSONArray();

        for (PackingItem item : data.values()) {
            JSONObject object = new JSONObject();

            object.put("itemId", item.getItemId());
            object.put("tripId", item.getTripId());
            object.put("name", item.getName());
            object.put("quantity", item.getQuantity());
            object.put("packed", item.isPacked());

            array.put(object);
        }

        Path tempFile = null;

        try {
            Path absolutePath = filePath.toAbsolutePath();
            Path parent = absolutePath.getParent();

            Files.createDirectories(parent);

            tempFile = Files.createTempFile(
                    parent, "packing-", ".tmp");

            Files.writeString(
                    tempFile,
                    array.toString(2),
                    StandardCharsets.UTF_8);

            Files.move(
                    tempFile,
                    absolutePath,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save packing items.", e);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Cleanup is best effort.
                }
            }
        }
    }

    private void loadFromFile() {
        if (!Files.exists(filePath)) {
            return;
        }

        try {
            String content = Files.readString(
                    filePath, StandardCharsets.UTF_8);

            JSONArray array = new JSONArray(content);

            Map<String, PackingItem> loaded = new HashMap<>();

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                PackingItem item = new PackingItem(
                        object.getString("itemId"),
                        object.getString("tripId"),
                        object.getString("name"),
                        object.getInt("quantity"),
                        object.getBoolean("packed")
                );

                if (loaded.put(item.getItemId(), item) != null) {
                    throw new IllegalStateException(
                            "Duplicate packing item ID.");
                }
            }

            items.clear();
            items.putAll(loaded);

        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException(
                    "Unable to load packing items.", e);
        }
    }
}
