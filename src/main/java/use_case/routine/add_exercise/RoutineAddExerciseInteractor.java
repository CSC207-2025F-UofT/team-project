package use_case.routine.add_exercise;

import entity.Routine;
import use_case.routine.RoutineRepository;

public class RoutineAddExerciseInteractor implements RoutineAddExerciseInputBoundary {
    private final RoutineRepository repository;
    private final RoutineAddExerciseOutputBoundary outputBoundary;

    public RoutineAddExerciseInteractor(RoutineRepository repository,
                                        RoutineAddExerciseOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(RoutineAddExerciseInputData inputData) {
        Routine routine = repository.findByName(inputData.getRoutineName());

        if (routine == null) {
            outputBoundary.prepareFailView("No routine with this name");
            return;
        }
        try {
            routine.addExercise(inputData.getExerciseName());
        } catch (IllegalArgumentException e) {
            outputBoundary.prepareFailView(e.getMessage());
            return;
        }

        repository.save(routine);

        RoutineAddExerciseOutputData outputData = new RoutineAddExerciseOutputData(
                inputData.getRoutineName(), inputData.getExerciseName()
        );

        outputBoundary.prepareSuccessView(outputData);
    }
}
