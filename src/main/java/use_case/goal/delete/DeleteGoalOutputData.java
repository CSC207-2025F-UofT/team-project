package use_case.goal.delete;

public class DeleteGoalOutputData {
    private final String id;
    private final String exerciseName;

    public DeleteGoalOutputData(String id, String exerciseName) {
        this.id = id;
        this.exerciseName = exerciseName;
    }

    public String getId() {
        return id;
    }

    public String getExerciseName() {
        return exerciseName;
    }
}
