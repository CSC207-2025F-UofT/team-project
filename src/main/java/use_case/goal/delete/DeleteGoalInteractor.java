package use_case.goal.delete;

import entity.Goal;
import use_case.goal.GoalRepository;

public class DeleteGoalInteractor implements DeleteGoalInputBoundary {
    private final GoalRepository repository;
    private final DeleteGoalOutputBoundary outputBoundary;

    public DeleteGoalInteractor(GoalRepository repository,
                                DeleteGoalOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(DeleteGoalInputData inputData) {
        Goal goal = repository.findById(inputData.getGoalId());

        if (goal == null) {
            outputBoundary.prepareFailView("No goal with that ID exists.");
            return;
        }

        repository.deleteById(goal.getId());

        DeleteGoalOutputData outputData = new DeleteGoalOutputData(goal.getId(),
                goal.getExerciseName());

        outputBoundary.prepareSuccessView(outputData);
    }
}
