package interface_adapter.item;

import entity.GameStatus;
import entity.Inventory;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import use_case.ItemOutputData;
import use_case.collect_item.CollectItemOutputBoundary;
import use_case.collect_item.CollectItemOutputData;
import use_case.use_item.UseItemOutputBoundary;
import use_case.use_item.UseItemOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows what the two item use cases did: redraws the inventory and the
 * "Pick up" buttons, refreshes the stats after an item is used, and opens
 * the result screen if using it lost the game.
 */
public final class ItemPresenter implements CollectItemOutputBoundary, UseItemOutputBoundary {
    private final InventoryViewModel inventoryViewModel;
    private final PickupViewModel pickupViewModel;
    private final HudViewModel hudViewModel;
    private final ResultViewModel resultViewModel;
    private final ViewManagerModel viewManagerModel;

    public ItemPresenter(InventoryViewModel inventoryViewModel, PickupViewModel pickupViewModel,
                         HudViewModel hudViewModel, ResultViewModel resultViewModel,
                         ViewManagerModel viewManagerModel) {
        this.inventoryViewModel = inventoryViewModel;
        this.pickupViewModel = pickupViewModel;
        this.hudViewModel = hudViewModel;
        this.resultViewModel = resultViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareItemView(CollectItemOutputData output) {
        showInventory(output.inventory(), output.message());
        pickupViewModel.setState(toRows(output.pickups()));
        pickupViewModel.firePropertyChanged();
    }

    @Override
    public void prepareSuccessView(CollectItemOutputData output) {
        prepareItemView(output);
    }

    @Override
    public void prepareSuccessView(UseItemOutputData output) {
        showInventory(output.inventory(), output.message());

        HudState hud = new HudState(hudViewModel.getState());
        hud.setEnergy(output.energy());
        hud.setSanity(output.sanity());
        hud.setAcademicSurvival(output.academicSurvival());
        hud.setMoney(output.money());
        hudViewModel.setState(hud);
        hudViewModel.firePropertyChanged();

        if (output.status() != GameStatus.IN_PROGRESS) {
            ResultState result = ResultState.forFinishedGame(output.status(), output.energy(),
                    output.sanity(), output.academicSurvival());
            result.setLastEvent(output.message());
            resultViewModel.setState(result);
            resultViewModel.firePropertyChanged();
            viewManagerModel.setState(resultViewModel.getViewName());
            viewManagerModel.firePropertyChanged();
        }
    }

    @Override
    public void prepareFailView(String message) {
        hudViewModel.firePropertyChanged("error", message);
    }

    private void showInventory(List<ItemOutputData> items, String message) {
        inventoryViewModel.setState(new InventoryState(toRows(items), Inventory.MAX_CAPACITY, message));
        inventoryViewModel.firePropertyChanged();
    }

    private List<ItemRow> toRows(List<ItemOutputData> items) {
        List<ItemRow> rows = new ArrayList<ItemRow>();
        for (ItemOutputData item : items) {
            rows.add(new ItemRow(item.id(), item.name(), item.description(), item.usable()));
        }
        return rows;
    }
}
