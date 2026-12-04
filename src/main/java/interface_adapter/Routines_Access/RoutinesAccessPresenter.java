package interface_adapter.Routines_Access;

import use_case.routine.RoutineData;
import use_case.routine.get.GetRoutinesOutputBoundary;
import use_case.routine.get.GetRoutinesOutputData;

import java.util.List;
import java.util.stream.Collectors;

public class RoutinesAccessPresenter implements GetRoutinesOutputBoundary {

    private final RoutinesAccessViewModel routinesAccessViewModel;

    public RoutinesAccessPresenter(RoutinesAccessViewModel routinesAccessViewModel) {
        this.routinesAccessViewModel = routinesAccessViewModel;
    }

    /**
     *
     * @param outputData that contains a list of routine names that are passed to the
     *                      AccessViewModel for display.
     */
    @Override
    public void prepareSuccessView(GetRoutinesOutputData outputData) {
        // Update routine access view with routines if they exist, otherwise display no routines
        final RoutinesAccessState state = routinesAccessViewModel.getState();

        List<String> routineNames = outputData.getRoutines().stream()
                .map(RoutineData::getName)
                .collect(Collectors.toList());

        state.setRoutines(routineNames);
        routinesAccessViewModel.notifyStateChanged();
    }
}
