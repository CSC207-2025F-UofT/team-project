package use_case.goal.complete;

import entity.Goal;
import use_case.goal.GoalData;
import use_case.goal.GoalRepository;

public class CompleteGoalInteractor implements CompleteGoalInputBoundary{
    private final GoalRepository repository;
    private final CompleteGoalOutputBoundary outputBoundary;

    public CompleteGoalInteractor(GoalRepository repository,
                                  CompleteGoalOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(CompleteGoalInputData inputData) {
        Goal goal = repository.findById(inputData.getGoalId());

        if (goal == null) {
            outputBoundary.prepareFailView("That goal does not exist.");
            return;
        }

        goal.markCompleted();
        repository.save(goal);

        GoalData goalData = new GoalData(
                goal.getId(),
                goal.getExerciseName(),
                goal.getType(),
                goal.getTargetRepsOrTime(),
                goal.getTargetWeightOrPace(),
                goal.isCompleted(),
                goal.getCompletedAt()
        );

        CompleteGoalOutputData outputData = new CompleteGoalOutputData(
                goal.getId(),
                goal.isCompleted(),
                goal.getCompletedAt(),
                goalData
        );
        outputBoundary.prepareSuccessView(outputData);
    }
}
