package home.interface_adapter.editDecks;


import home.use_case.editDeck.EditDeckInputBoundary;

public class EnterDeckController{
    private final EditDeckInputBoundary editDeckInteractor;

    public EnterDeckController(EditDeckInputBoundary boundary) {
        this.editDeckInteractor = boundary;
    }

    public void execute() {
        editDeckInteractor.execute();
    }
}

