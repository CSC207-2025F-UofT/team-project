package interface_adapter.route_planner;

import use_case.save_route.SaveRouteInputBoundary;
import use_case.save_route.SaveRouteInputData;

// The Controller for the Save Route Use Case.
public class SaveRouteController {

    private final SaveRouteInputBoundary saveRouteInteractor;

    public SaveRouteController(SaveRouteInputBoundary saveRouteInteractor) {
        this.saveRouteInteractor = saveRouteInteractor;
    }

    // Saves the planned route under the given name for the given user; slow (network), so call it off the Swing thread.
    public void execute(String name, String username) {
        saveRouteInteractor.execute(new SaveRouteInputData(name, username));
    }
}
