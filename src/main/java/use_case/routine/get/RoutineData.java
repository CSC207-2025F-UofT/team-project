package use_case.routine.get;

import java.util.ArrayList;
import java.util.List;

public class RoutineData {
    private final String id;
    private final String name;
    private final List<String> exercises;

    public RoutineData(String id, String name, List<String> exercises) {
        this.id = id;
        this.name = name;
        this.exercises = new ArrayList<>(exercises);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getExercises() {
        return new ArrayList<>(exercises);
    }
}
