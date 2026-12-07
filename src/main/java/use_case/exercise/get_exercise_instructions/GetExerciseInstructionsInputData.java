package use_case.exercise.get_exercise_instructions;

public class GetExerciseInstructionsInputData {

    private final String exerciseName;
    private final String requestId;

    public GetExerciseInstructionsInputData(String exerciseName) {
        this(exerciseName, null);
    }

    public GetExerciseInstructionsInputData(String exerciseName, String requestId) {
        this.exerciseName = exerciseName;
        this.requestId = requestId;
    }

    public String getRequestId() { return requestId; }

    public String getExerciseName() {
        return exerciseName;
    }
}
