package use_case.goal.get_single;

import entity.Goal;
import use_case.goal.GoalData;
import use_case.goal.GoalRepository;

public class GetGoalInteractor implements GetGoalInputBoundary{
    private final GoalRepository repository;
    private final GetGoalOutputBoundary outputBoundary;

    public GetGoalInteractor(GoalRepository repository,
                             GetGoalOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(GetGoalInputData inputData) {
        Goal goal = repository.findById(inputData.getGoalId());

        if (goal == null) {
            outputBoundary.prepareFailView("That goal does not exist.");
            return;
        }

        GoalData goalData = new GoalData(
                goal.getId(),
                goal.getExerciseName(),
                goal.getType(),
                goal.getTargetRepsOrTime(),
                goal.getTargetWeightOrPace(),
                goal.isCompleted(),
                goal.getCompletedAt()
        );
        GetGoalOutputData outputData = new GetGoalOutputData(goalData);
        outputBoundary.prepareSuccessView(outputData);
    }
}
