package interface_adapter.Search_Exercise_Instructions;

public class SearchExerciseInstructionsState {

    private String exerciseInstructions = "";
    private String requestId;

    public String getRequestId() { return requestId; }

    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getExerciseInstructions() {
        return exerciseInstructions;
    }

    public void setExerciseInstructions(String exerciseInstructions) {
        this.exerciseInstructions = exerciseInstructions;
    }
}
