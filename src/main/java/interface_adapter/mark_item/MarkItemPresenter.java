package interface_adapter.mark_item;

import use_case.mark_item.MarkItemOutputBoundary;

import java.util.function.Consumer;

public class MarkItemPresenter implements MarkItemOutputBoundary {
    private final Runnable refreshPantry;
    private final Consumer<String> showError;

    public MarkItemPresenter(Runnable refreshPantry, Consumer<String> showError) {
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
