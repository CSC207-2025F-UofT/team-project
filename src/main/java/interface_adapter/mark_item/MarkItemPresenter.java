package interface_adapter.mark_item;

import entity.EventType;
import use_case.mark_item.MarkItemOutputBoundary;

import java.util.function.Consumer;

public class MarkItemPresenter implements MarkItemOutputBoundary {
    private final Runnable refreshPantry;
    private final Consumer<EventType> showSuccess;
    private final Consumer<String> showError;

    public MarkItemPresenter(Runnable refreshPantry, Consumer<EventType> showSuccess,
                             Consumer<String> showError) {
        this.refreshPantry = refreshPantry;
        this.showSuccess = showSuccess;
        this.showError = showError;
    }

    @Override
    public void prepareSuccessView(EventType eventType) {
        refreshPantry.run();
        showSuccess.accept(eventType);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        showError.accept(errorMessage);
    }
}
