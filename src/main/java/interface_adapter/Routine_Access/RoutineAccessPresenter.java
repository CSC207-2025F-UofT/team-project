package interface_adapter.Routine_Access;

import use_case.routine.RoutineData;
import use_case.routine.get.GetRoutinesOutputBoundary;
import use_case.routine.get.GetRoutinesOutputData;
import interface_adapter.Routine_Access.RoutineAccessState;

import java.util.List;
import java.util.stream.Collectors;

public class RoutineAccessPresenter implements GetRoutinesOutputBoundary {

    private final RoutineAccessViewModel routineAccessViewModel;

    public RoutineAccessPresenter(RoutineAccessViewModel routineAccessViewModel) {
        this.routineAccessViewModel = routineAccessViewModel;
    }

    /**
     *
     * @param outputData that contains a list of routine names that are passed to the
     *                      AccessViewModel for display.
     */
    @Override
    public void prepareSuccessView(GetRoutinesOutputData outputData) {
        // Update routine access view with routines if they exist, otherwise display no routines
        final RoutineAccessState state = routineAccessViewModel.getState();

        List<String> routineNames = outputData.getRoutines().stream()
                .map(RoutineData::getName)
                .collect(Collectors.toList());

        state.setRoutines(routineNames);
        routineAccessViewModel.notifyStateChanged();
    }
}
