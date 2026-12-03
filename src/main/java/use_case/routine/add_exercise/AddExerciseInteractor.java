package use_case.routine.add_exercise;

import entity.Routine;
import use_case.routine.RoutineRepository;

public class AddExerciseInteractor implements AddExerciseInputBoundary{
    private final RoutineRepository repository;
    private final AddExerciseOutputBoundary outputBoundary;

    public AddExerciseInteractor(RoutineRepository repository,
                                 AddExerciseOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(AddExerciseInputData inputData) {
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

        AddExerciseOutputData outputData = new AddExerciseOutputData(
                inputData.getRoutineName(), inputData.getExerciseName()
        );

        outputBoundary.prepareSuccessView(outputData);
    }
}
