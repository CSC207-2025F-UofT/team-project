package interface_adapter.mark_pet;

import use_case.mark_pet.ToggleMarkInputBoundary;
import use_case.mark_pet.ToggleMarkInputData;

/**
 * Receives the Mark button press from a screen and starts the use case.
 */
public class ToggleMarkController {
    private final ToggleMarkInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the use case to start
     */
    public ToggleMarkController(ToggleMarkInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Marks the cat, or removes the mark if it was marked.
     *
     * @param adopterId the adopter, empty if nobody is logged in
     * @param petId the cat
     */
    public void toggle(String adopterId, String petId) {
        interactor.execute(new ToggleMarkInputData(adopterId, petId));
    }
}
