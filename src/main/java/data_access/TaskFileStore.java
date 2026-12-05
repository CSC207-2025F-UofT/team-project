package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import entity.Task;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import use_case.task.TaskStorage;

/** Saves task IDs, titles and completion states without exposing the file format to the use case. */
public final class TaskFileStore implements TaskStorage {
    private final Path path;
    private final Gson json = new GsonBuilder().setStrictness(Strictness.STRICT).setPrettyPrinting().create();

    public TaskFileStore(Path path) {
        this.path = path;
    }

    @Override
    public List<Task> load() throws IOException {
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonArray rows = json.fromJson(reader, JsonArray.class);
            if (rows == null) {
                throw new JsonParseException("Missing task list");
            }
            List<Task> tasks = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            for (JsonElement item : rows) {
                if (!item.isJsonObject()) {
                    throw new JsonParseException("Invalid task record");
                }
                JsonObject row = item.getAsJsonObject();
                String id = text(row, "id");
                JsonPrimitive completed = value(row, "completed");
                if (id.isBlank() || !ids.add(id) || !completed.isBoolean()) {
                    throw new JsonParseException("Invalid task ID or completion status");
                }
                tasks.add(new Task(id, text(row, "title"), completed.getAsBoolean()));
            }
            return tasks;
        } catch (NoSuchFileException missing) {
            return List.of();
        } catch (JsonParseException | IllegalArgumentException malformed) {
            throw new IOException("Invalid task file; it was not changed.", malformed);
        }
    }

    @Override
    public void save(List<Task> tasks) throws IOException {
        JsonArray rows = new JsonArray();
        for (Task task : tasks) {
            JsonObject row = new JsonObject();
            row.addProperty("id", task.getId());
            row.addProperty("title", task.getTitle());
            row.addProperty("completed", task.isCompleted());
            rows.add(row);
        }
        AtomicFiles.replace(path, json.toJson(rows) + "\n");
    }

    private static String text(JsonObject row, String key) {
        JsonPrimitive value = value(row, key);
        if (!value.isString()) {
            throw new JsonParseException("Expected text: " + key);
        }
        return value.getAsString();
    }

    private static JsonPrimitive value(JsonObject row, String key) {
        JsonElement value = row.get(key);
        if (value == null || !value.isJsonPrimitive()) {
            throw new JsonParseException("Missing task field: " + key);
        }
        return value.getAsJsonPrimitive();
    }
}
