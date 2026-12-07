package use_case.routine.add_exercise;

public class RoutineAddExerciseOutputData {
    private final String routineName;
    private final String exerciseName;

    public RoutineAddExerciseOutputData(String routineName, String exerciseName) {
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
