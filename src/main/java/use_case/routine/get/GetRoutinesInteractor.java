package use_case.routine.get;

import entity.Routine;
import use_case.routine.RoutineData;
import use_case.routine.RoutineRepository;

import java.util.ArrayList;
import java.util.List;

public class GetRoutinesInteractor  implements GetRoutinesInputBoundary{

    private final RoutineRepository repository;
    private final GetRoutinesOutputBoundary outputBoundary;

    public GetRoutinesInteractor(RoutineRepository repository, GetRoutinesOutputBoundary outputBoundary) {
        this.repository = repository;
        this.outputBoundary = outputBoundary;
    }


    @Override
    public void execute() {
        List<Routine> routines = repository.findAll();
        List<RoutineData> routinesData = new ArrayList<>();

        for (Routine routine: routines) {
            RoutineData routineData = new RoutineData(
                    routine.getId(),
                    routine.getName(),
                    routine.getExercises()
            );
            routinesData.add(routineData);
        }
        GetRoutinesOutputData outputData = new GetRoutinesOutputData(routinesData);
        outputBoundary.prepareSuccessView(outputData);
    }
}
