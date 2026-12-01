package interface_adapter.edit_item;

import use_case.edit_item.EditItemOutputBoundary;

public class EditItemPresenter implements EditItemOutputBoundary {
    private final EditItemViewModel editItemViewModel;
    private final Runnable refreshPantry;

    public EditItemPresenter(EditItemViewModel editItemViewModel, Runnable refreshPantry) {
        this.editItemViewModel = editItemViewModel;
        this.refreshPantry = refreshPantry;
    }

    @Override
    public void prepareSuccessView() {
        editItemViewModel.notifyItemSaved();
        refreshPantry.run();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        editItemViewModel.notifySaveFailed(errorMessage);
    }
}
