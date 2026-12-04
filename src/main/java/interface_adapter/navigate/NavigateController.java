package interface_adapter.navigate;

import use_case.navigate.NavigateInputBoundary;
import use_case.navigate.NavigateInputData;

/** Turns clicks on the map into calls on the navigate use case. */
public class NavigateController {

    private final NavigateInputBoundary interactor;

    public NavigateController(NavigateInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** The player clicked a building. */
    public void execute(String locationId) {
        interactor.execute(new NavigateInputData(locationId));
    }

    /** The map needs redrawing (new game, load, new day, after a walk). */
    public void showMap() {
        interactor.showMap();
    }
}
