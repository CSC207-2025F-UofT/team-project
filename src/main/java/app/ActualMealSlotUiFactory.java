package app;

import interface_adapter.actual_meal.AddActualMealSlotController;
import interface_adapter.actual_meal.AddActualMealSlotPresenter;
import interface_adapter.actual_meal.AddActualMealSlotViewModel;
import interface_adapter.actual_meal.RemoveActualMealSlotController;
import interface_adapter.actual_meal.RemoveActualMealSlotPresenter;
import interface_adapter.actual_meal.RemoveActualMealSlotViewModel;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.slot.AddActualMealSlotInteractor;
import use_case.actual_meal.slot.RemoveActualMealSlotInteractor;
import view.DailySummaryView;

import java.util.Objects;

/** Wires Actual slot controls using the application's shared User History repository. */
public final class ActualMealSlotUiFactory {
    private ActualMealSlotUiFactory() {
    }

    public static void configure(
            DailySummaryView summaryView,
            ActualMealDataAccessInterface userHistory) {
        Objects.requireNonNull(summaryView);
        Objects.requireNonNull(userHistory);

        AddActualMealSlotViewModel addViewModel = new AddActualMealSlotViewModel();
        AddActualMealSlotController addController = new AddActualMealSlotController(
                new AddActualMealSlotInteractor(
                        userHistory, new AddActualMealSlotPresenter(addViewModel)));

        RemoveActualMealSlotViewModel removeViewModel = new RemoveActualMealSlotViewModel();
        RemoveActualMealSlotController removeController = new RemoveActualMealSlotController(
                new RemoveActualMealSlotInteractor(
                        userHistory, new RemoveActualMealSlotPresenter(removeViewModel)));

        summaryView.configureActualMealSlots(
                addController, addViewModel, removeController, removeViewModel);
    }
}
