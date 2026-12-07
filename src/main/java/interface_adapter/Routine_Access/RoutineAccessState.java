package interface_adapter.Routine_Access;

import use_case.log_workout.ExerciseData;
import java.util.ArrayList;
import java.util.List;

/** Snapshot of one routine. Older routines contain names only. */
public final class RoutineAccessState {
    public record Entry(String name, ExerciseData data) {}
    private String routineId;
    private String routineName;
    private List<Entry> exercises = List.of();

    public String getRoutineId() { return routineId; }
    public void setRoutineId(String routineId) { this.routineId = routineId; }
    public String getRoutineName() { return routineName; }
    public void setRoutineName(String routineName) { this.routineName = routineName; }
    public List<Entry> getExercises() { return exercises; }

    public void setExercises(List<?> source) {
        List<Entry> entries = new ArrayList<>();
        if (source != null) {
            for (Object item : source) {
                if (item instanceof String name) {
                    entries.add(new Entry(name, null));
                } else if (item instanceof ExerciseData data) {
                    entries.add(new Entry(data.getName(), data));
                } else if (item != null) {
                    throw new IllegalArgumentException("Unsupported routine exercise data: " + item.getClass().getName());
                }
            }
        }
        exercises = List.copyOf(entries);
    }
}

