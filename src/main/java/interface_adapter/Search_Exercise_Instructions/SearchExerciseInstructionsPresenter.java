package interface_adapter.Search_Exercise_Instructions;

import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.exercise.get_exercise_instructions.GetExerciseInstructionsOutputBoundary;
import use_case.exercise.get_exercise_instructions.GetExerciseInstructionsOutputData;

public class SearchExerciseInstructionsPresenter implements GetExerciseInstructionsOutputBoundary {
    private final SearchExerciseInstructionsViewModel searchExerciseInstructionsViewModel;

    private final Executor presentationExecutor;

    public SearchExerciseInstructionsPresenter(SearchExerciseInstructionsViewModel searchExerciseInstructionsViewModel,
                                               Executor presentationExecutor) {
        this.searchExerciseInstructionsViewModel = Objects.requireNonNull(searchExerciseInstructionsViewModel);
        this.presentationExecutor = Objects.requireNonNull(presentationExecutor);
    }

    @Override
    public void prepareSuccessView(GetExerciseInstructionsOutputData outputData) {
        presentationExecutor.execute(() -> {
            final SearchExerciseInstructionsState state = searchExerciseInstructionsViewModel.getState();
            state.setExerciseInstructions(outputData.getExerciseInstructions());
            state.setRequestId(outputData.getRequestId());
            searchExerciseInstructionsViewModel.notifyStateChanged();
        });
    }

    @Override
    public void prepareFailView(String errorMessage) {
        /**
         * Do nothing because a user can still type in their own description if they want.
         */
    }

}
