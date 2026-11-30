package interface_adapter.list_marked_pets;

import use_case.list_marked_pets.ListMarkedPetsInputBoundary;

/**
 * Receives "show my marked cats" from the screen and starts the use case.
 */
public class ListMarkedPetsController {
    private final ListMarkedPetsInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the use case to start
     */
    public ListMarkedPetsController(ListMarkedPetsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Lists the cats an adopter marked.
     *
     * @param adopterId the adopter, empty if nobody is logged in
     */
    public void list(String adopterId) {
        interactor.execute(adopterId);
    }
}
