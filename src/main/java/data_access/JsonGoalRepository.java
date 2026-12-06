package data_access;

import com.google.gson.*;
import entity.Goal;
import entity.GoalType;
import use_case.goal.GoalRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JsonGoalRepository implements GoalRepository {
    private final Gson gson;
    private final Path filePath;

    public JsonGoalRepository(Path filePath) {
        this.filePath = filePath;
        this.gson = new GsonBuilder().setPrettyPrinting().create();

        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (Files.notExists(filePath)) {
                Files.writeString(filePath, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Goal> readGoals() {
        try {
            String json = Files.readString(filePath);
            JsonArray goalsArray = JsonParser.parseString(json).getAsJsonArray();

            List<Goal> goals = new ArrayList<>();

            for (JsonElement element : goalsArray) {
                Goal goal = getGoal(element);
                goals.add(goal);
            }

            return goals;

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read goals.", e);
        }
    }

    private Goal getGoal(JsonElement element) {
        JsonObject object = element.getAsJsonObject();

        String id = object.get("id").getAsString();
        String exerciseName = object.get("exerciseName").getAsString();
        GoalType type = GoalType.valueOf(
                object.get("type").getAsString()
        );
        double targetRepsOrTime = object.get("targetRepsOrTime").getAsDouble();
        double targetWeightOrPace = object.get("targetWeightOrPace").getAsDouble();
        boolean completed = object.get("completed").getAsBoolean();

        // Only parse the completion date if it exists and is not JSON null.
        LocalDateTime completedAt = null;
        JsonElement dateElement = object.get("completedAt");
        if (dateElement != null && !dateElement.isJsonNull()) {
            completedAt = LocalDateTime.parse(dateElement.getAsString());
        }

        return new Goal(id,
                exerciseName,
                type,
                targetRepsOrTime,
                targetWeightOrPace,
                completed,
                completedAt);
    }

    private void writeGoals(List<Goal> goals) {
        JsonArray goalsArray = new JsonArray();

        for (Goal goal : goals) {
            goalsArray.add(getGoalJson(goal));
        }

        try {
            Files.writeString(filePath, gson.toJson(goalsArray));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write goals.", e);
        }
    }

    private JsonObject getGoalJson(Goal goal) {
        JsonObject object = new JsonObject();

        object.addProperty("id", goal.getId());
        object.addProperty("exerciseName", goal.getExerciseName());
        object.addProperty("type", goal.getType().name());
        object.addProperty("targetRepsOrTime", goal.getTargetRepsOrTime());
        object.addProperty("targetWeightOrPace", goal.getTargetWeightOrPace());
        object.addProperty("completed", goal.isCompleted());

        if (goal.getCompletedAt() != null) {
            object.addProperty("completedAt", goal.getCompletedAt().toString());
        } else {
            object.add("completedAt", JsonNull.INSTANCE);
        }

        return object;
    }

    @Override
    public void save(Goal goal) {
        List<Goal> goals = readGoals();

        for (int i = 0; i < goals.size(); i++) {
            if (goals.get(i).getId().equals(goal.getId())) {
                goals.set(i, goal);
                writeGoals(goals);
                return;
            }
        }
        goals.add(goal);
        writeGoals(goals);
    }

    @Override
    public Goal findById(String id) {
        List<Goal> goals = readGoals();
        for (Goal goal : goals) {
            if (goal.getId().equals(id)) {
                return goal;
            }
        }
        return null;
    }

    @Override
    public List<Goal> findAll() {
        return readGoals();
    }

    @Override
    public void deleteById(String id) {
        List<Goal> goals = readGoals();

        if(goals.removeIf(goal -> goal.getId().equals(id))) {
            writeGoals(goals);
        }
    }
}
