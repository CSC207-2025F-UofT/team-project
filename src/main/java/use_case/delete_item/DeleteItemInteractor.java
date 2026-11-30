package use_case.delete_item;

import use_case.PantryDataAccessInterface;

import java.io.UncheckedIOException;

public class DeleteItemInteractor implements DeleteItemInputBoundary {
    private final PantryDataAccessInterface pantryDataAccessObject;
    private final DeleteItemOutputBoundary deleteItemPresenter;

    public DeleteItemInteractor(PantryDataAccessInterface pantryDataAccessObject,
                                DeleteItemOutputBoundary deleteItemPresenter) {
        this.pantryDataAccessObject = pantryDataAccessObject;
        this.deleteItemPresenter = deleteItemPresenter;
    }

    @Override
    public void execute(DeleteItemInputData inputData) {
        final String itemId = inputData.getItemId();

        if (!pantryDataAccessObject.existsById(itemId)) {
            deleteItemPresenter.prepareFailView("This item is no longer in the pantry.");
            return;
        }

        try {
            pantryDataAccessObject.deleteById(itemId);
        } catch (UncheckedIOException exception) {
            deleteItemPresenter.prepareFailView(
                    "Could not save the deletion to the pantry file.");
            return;
        }

        deleteItemPresenter.prepareSuccessView();
    }
}
