package use_case.goal.create;

import entity.Goal;
import use_case.goal.GoalRepository;

import java.util.UUID;

public class CreateGoalInteractor implements CreateGoalInputBoundary{
    private final GoalRepository repository;
    private final CreateGoalOutputBoundary outputBoundary;

    public CreateGoalInteractor(GoalRepository repository,
                                CreateGoalOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(CreateGoalInputData inputData) {
        String id = UUID.randomUUID().toString();

        Goal goal;

        try {
            goal = new Goal(
                    id,
                    inputData.getExerciseName(),
                    inputData.getType(),
                    inputData.getTargetRepsOrTime(),
                    inputData.getTargetWeightOrPace()
            );
        } catch (IllegalArgumentException e) {
            outputBoundary.prepareFailView("Cannot create goal. Error: " + e.getMessage());
            return;
        }

        repository.save(goal);

        CreateGoalOutputData outputData = new CreateGoalOutputData(
                goal.getId(),
                goal.getExerciseName(),
                goal.getType(),
                goal.getTargetRepsOrTime(),
                goal.getTargetWeightOrPace()
        );
        outputBoundary.prepareSuccessView(outputData);
    }
}
