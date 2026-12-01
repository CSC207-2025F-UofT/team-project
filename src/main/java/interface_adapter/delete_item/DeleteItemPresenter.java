package interface_adapter.delete_item;

import use_case.delete_item.DeleteItemOutputBoundary;

import java.util.function.Consumer;

public class DeleteItemPresenter implements DeleteItemOutputBoundary {
    private final Runnable refreshPantry;
    private final Runnable showSuccess;
    private final Consumer<String> showError;

    public DeleteItemPresenter(Runnable refreshPantry, Runnable showSuccess,
                               Consumer<String> showError) {
        this.refreshPantry = refreshPantry;
        this.showSuccess = showSuccess;
        this.showError = showError;
    }

    @Override
    public void prepareSuccessView() {
        refreshPantry.run();
        showSuccess.run();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        showError.accept(errorMessage);
    }
}
