package use_case.routine.remove_exercise;

public class RoutineRemoveExerciseOutputData {
    private final String routineName;
    private final String exerciseName;

    public RoutineRemoveExerciseOutputData(String routineName, String exerciseName) {
        this.routineName = routineName;
        this.exerciseName = exerciseName;
    }

    public String getRoutineName() {
        return this.routineName;
    }

    public String getExerciseName() {
        return this.exerciseName;
    }
}
