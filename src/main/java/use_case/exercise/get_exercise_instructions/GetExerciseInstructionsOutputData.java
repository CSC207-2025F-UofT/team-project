package use_case.exercise.get_exercise_instructions;

public class GetExerciseInstructionsOutputData {

    private final String exerciseInstructions;
    private final String requestId;

    public GetExerciseInstructionsOutputData(String exerciseInstructions) {
        this(exerciseInstructions, null);
    }

    public GetExerciseInstructionsOutputData(String exerciseInstructions, String requestId) {
        this.exerciseInstructions = exerciseInstructions;
        this.requestId = requestId;
    }

    public String getRequestId() { return requestId; }

    public String getExerciseInstructions() {
        return exerciseInstructions;
    }
}
