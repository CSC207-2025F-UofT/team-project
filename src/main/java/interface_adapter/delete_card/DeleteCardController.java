package interface_adapter.delete_card;

import use_case.delete_card.DeleteCardInputBoundary;
import use_case.delete_card.DeleteCardInputData;

public class DeleteCardController {
    private final DeleteCardInputBoundary interactor;

    public DeleteCardController(DeleteCardInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(int deckId, int cardId) {
        interactor.execute(new DeleteCardInputData(deckId, cardId));
    }
}
