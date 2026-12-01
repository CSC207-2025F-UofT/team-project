package interface_adapter.meal_plan;

import entity.MealType;
import org.junit.jupiter.api.Test;
import use_case.common.PlannedMeal;
import use_case.view_meal_plan.ViewMealPlanOutputData;

import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewMealPlanPresenterTest {

    private int notifications;

    @Test
    void storedPlanReplacesWhatTheGridShowed() {
        MealPlanViewModel viewModel = new MealPlanViewModel();
        viewModel.getState().setRecipeName("FRIDAY", "LUNCH", "Old meal");
        viewModel.addListener(() -> notifications++);
        ViewMealPlanPresenter presenter = new ViewMealPlanPresenter(viewModel);

        presenter.prepareSuccessView(new ViewMealPlanOutputData(List.of(
                new PlannedMeal(DayOfWeek.MONDAY, MealType.DINNER, "Pancakes"))));

        assertEquals("Pancakes", viewModel.getState().getRecipeName("MONDAY", "DINNER"));
        assertEquals("", viewModel.getState().getRecipeName("FRIDAY", "LUNCH"));
        assertEquals(1, notifications);
    }
}

