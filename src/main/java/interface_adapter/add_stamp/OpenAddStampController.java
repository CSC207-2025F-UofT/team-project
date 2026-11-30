package interface_adapter.add_stamp;

import use_case.open_add_stamp.OpenAddStampInputBoundary;

/**
 * Called when the user clicks Add Stamp on the Home screen.
 */
public class OpenAddStampController {
    private final OpenAddStampInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Open Add Stamp use case
     */
    public OpenAddStampController(OpenAddStampInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Opens the Add Stamp screen for whoever is logged in.
     */
    public void execute() {
        interactor.execute();
    }
}