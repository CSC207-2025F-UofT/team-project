package interface_adapter.route_planner;

import use_case.find_path.FindPathInputBoundary;

// The Controller for the Find Path Use Case.
public class FindPathController {

    private final FindPathInputBoundary findPathInteractor;

    public FindPathController(FindPathInputBoundary findPathInteractor) {
        this.findPathInteractor = findPathInteractor;
    }

    // Finds the path through the current main waypoints; slow (network), so call it off the Swing thread.
    public void execute() {
        findPathInteractor.execute();
    }
}
