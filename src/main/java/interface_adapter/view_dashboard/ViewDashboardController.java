package interface_adapter.view_dashboard;

import use_case.view_dashboard.ViewDashboardInputBoundary;
import use_case.view_dashboard.ViewDashboardInputData;

import java.util.function.Supplier;

/** Loads the logged-in user's quests, for the homepage's current quests and the History page. */
public class ViewDashboardController {

    private final ViewDashboardInputBoundary interactor;
    private final Supplier<String> currentUsername;

    /**
     * Creates the controller.
     *
     * @param interactor      the View Dashboard use case
     * @param currentUsername gives the logged-in user's name
     */
    public ViewDashboardController(ViewDashboardInputBoundary interactor, Supplier<String> currentUsername) {
        this.interactor = interactor;
        this.currentUsername = currentUsername;
    }

    /** Loads the logged-in user's quests. */
    public void execute() {
        interactor.execute(new ViewDashboardInputData(currentUsername.get()));
    }
}
