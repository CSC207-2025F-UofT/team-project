package interface_adapter.access_deck;

import use_case.access_deck.AccessDeckInputBoundary;
import use_case.access_deck.AccessDeckInputData;

public class AccessDeckController {
    private final AccessDeckInputBoundary interactor;

    public AccessDeckController(AccessDeckInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String permission) {
        interactor.execute(new AccessDeckInputData(permission));
    }
}
