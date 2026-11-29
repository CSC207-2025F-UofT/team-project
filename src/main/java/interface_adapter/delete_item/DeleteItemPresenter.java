package interface_adapter.delete_item;

import use_case.delete_item.DeleteItemOutputBoundary;

import java.util.function.Consumer;

public class DeleteItemPresenter implements DeleteItemOutputBoundary {
    private final Runnable refreshPantry;
    private final Consumer<String> showError;

    public DeleteItemPresenter(Runnable refreshPantry, Consumer<String> showError) {
        this.refreshPantry = refreshPantry;
        this.showError = showError;
    }

    @Override
    public void prepareSuccessView() {
        refreshPantry.run();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        showError.accept(errorMessage);
    }
}
