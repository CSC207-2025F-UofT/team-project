package interface_adapter.add_item;

import use_case.add_item.AddItemOutputBoundary;

public class AddItemPresenter implements AddItemOutputBoundary {
    private final AddItemViewModel addItemViewModel;
    private final Runnable refreshPantry;

    public AddItemPresenter(AddItemViewModel addItemViewModel, Runnable refreshPantry) {
        this.addItemViewModel = addItemViewModel;
        this.refreshPantry = refreshPantry;
    }

    @Override
    public void prepareSuccessView() {
        addItemViewModel.notifyItemSaved();
        refreshPantry.run();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        addItemViewModel.notifySaveFailed(errorMessage);
    }
}
