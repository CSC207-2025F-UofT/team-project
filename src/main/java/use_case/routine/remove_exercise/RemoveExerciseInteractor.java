package use_case.routine.remove_exercise;

import entity.Routine;
import use_case.routine.RoutineRepository;

public class RemoveExerciseInteractor implements RemoveExerciseInputBoundary{
    private final RoutineRepository repository;
    private final RemoveExerciseOutputBoundary outputBoundary;

    public RemoveExerciseInteractor(RoutineRepository repository,
                                 RemoveExerciseOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(RemoveExerciseInputData inputData) {
        Routine routine = repository.findByName(inputData.getRoutineName());

        if(routine == null) {
            outputBoundary.prepareFailView("No routine with this name");
            return;
        }
        try {
            routine.removeExercise(inputData.getExerciseName());
        } catch (IllegalArgumentException e) {
            outputBoundary.prepareFailView(e.getMessage());
            return;
        }
        repository.save(routine);

        RemoveExerciseOutputData outputData = new RemoveExerciseOutputData(
                inputData.getRoutineName(), inputData.getExerciseName()
        );

        outputBoundary.prepareSuccessView(outputData);
    }
}
