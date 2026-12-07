package use_case.goal.get;

import entity.Goal;
import use_case.goal.GoalData;
import use_case.goal.GoalRepository;
import use_case.routine.get_single.GetRoutineOutputData;

import java.util.ArrayList;
import java.util.List;

public class GetGoalsInteractor implements GetGoalsInputBoundary{
    private final GoalRepository repository;
    private final GetGoalsOutputBoundary outputBoundary;

    public GetGoalsInteractor(GoalRepository repository, GetGoalsOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute() {
        List<Goal> goals = repository.findAll();
        List<GoalData> goalsData = new ArrayList<>();

        for (Goal goal: goals) {
            GoalData goalData = new GoalData(
                    goal.getId(),
                    goal.getExerciseName(),
                    goal.getType(),
                    goal.getTargetRepsOrTime(),
                    goal.getTargetWeightOrPace(),
                    goal.isCompleted(),
                    goal.getCompletedAt()
            );
            goalsData.add(goalData);
        }

        GetGoalsOutputData outputData = new GetGoalsOutputData(goalsData);
        outputBoundary.prepareSuccessView(outputData);
    }
}
