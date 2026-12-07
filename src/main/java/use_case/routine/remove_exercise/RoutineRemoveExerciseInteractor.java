package use_case.routine.remove_exercise;

import entity.Routine;
import use_case.routine.RoutineRepository;

public class RoutineRemoveExerciseInteractor implements RoutineRemoveExerciseInputBoundary {
    private final RoutineRepository repository;
    private final RoutineRemoveExerciseOutputBoundary outputBoundary;

    public RoutineRemoveExerciseInteractor(RoutineRepository repository,
                                           RoutineRemoveExerciseOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(RoutineRemoveExerciseInputData inputData) {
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

        RoutineRemoveExerciseOutputData outputData = new RoutineRemoveExerciseOutputData(
                inputData.getRoutineName(), inputData.getExerciseName()
        );

        outputBoundary.prepareSuccessView(outputData);
    }
}
