package use_case.routine.get_single;

import entity.Routine;
import use_case.routine.RoutineData;
import use_case.routine.RoutineRepository;

public class GetRoutineInteractor implements GetRoutineInputBoundary {
    private final RoutineRepository repository;
    private final GetRoutineOutputBoundary outputBoundary;

    public GetRoutineInteractor(RoutineRepository repository,
                                GetRoutineOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(GetRoutineInputData inputData) {
        Routine routine = repository.findByName(inputData.getRoutineName());

        /*if(routine == null) {
            outputBoundary.prepareFailView("No routine with this name.");
            return;
        }
        */
        RoutineData routineData = new RoutineData(
                routine.getId(),
                routine.getName(),
                routine.getExercises()
        );

        GetRoutineOutputData outputData = new GetRoutineOutputData(routineData);
        outputBoundary.prepareSuccessView(outputData);
    }
}
