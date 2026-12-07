package use_case.exercise;

import java.util.List;

public interface ExerciseCatalogGateway {
    List<String> searchExercises(String query);

    List<String> getExerciseInstructions(String exerciseName);
}
