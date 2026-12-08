package interface_adapter.route_planner;

import use_case.save_route.SaveRouteOutputBoundary;
import use_case.save_route.SaveRouteOutputData;

// Presenter for the Save Route Use Case: the save message under the waypoint list.
public class SaveRoutePresenter implements SaveRouteOutputBoundary {

    private final RoutePlannerViewModel viewModel;

    public SaveRoutePresenter(RoutePlannerViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SaveRouteOutputData outputData) {
        final RoutePlannerState state = viewModel.getState();
        state.setRouteName(outputData.getName());
        state.setSaveStatus("Saved \"" + outputData.getName() + "\"");
        state.setError(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final RoutePlannerState state = viewModel.getState();
        state.setSaveStatus(null);
        state.setError(errorMessage);
        viewModel.notifyStateChanged();
    }
}
