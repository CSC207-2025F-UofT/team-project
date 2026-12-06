package use_case.routine.delete;

import entity.Routine;
import use_case.routine.RoutineRepository;

public class DeleteRoutineInteractor implements DeleteRoutineInputBoundary{
    private final RoutineRepository repository;
    private final DeleteRoutineOutputBoundary outputBoundary;

    public DeleteRoutineInteractor(RoutineRepository repository,
                                   DeleteRoutineOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(DeleteRoutineInputData inputData) {
        Routine routine = repository.findByName(inputData.getRoutineName());

        if (routine == null) {
            outputBoundary.prepareFailView("No routine with that name exists.");
            return;
        }

        repository.deleteById(routine.getId());

        DeleteRoutineOutputData outputData = new DeleteRoutineOutputData(routine.getId(),
                routine.getName());

        outputBoundary.prepareSuccessView(outputData);
    }
}
