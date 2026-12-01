package use_case.view_meal_plan;

import data_access.InMemoryMealPlanDataAccessObject;
import entity.MealPlanEntry;
import entity.MealType;
import entity.Recipe;
import org.junit.jupiter.api.Test;
import use_case.common.PlannedMeal;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewMealPlanInteractorTest {

    private ViewMealPlanOutputData received;

    @Test
    void presentsEveryPlannedMeal() {
        InMemoryMealPlanDataAccessObject plans =
                new InMemoryMealPlanDataAccessObject(LocalDate.of(2026, 11, 30));
        plans.saveEntry(new MealPlanEntry(DayOfWeek.MONDAY, MealType.DINNER,
                new Recipe("52854", "Pancakes", "", List.of(), "", "")));
        ViewMealPlanInteractor interactor =
                new ViewMealPlanInteractor(plans, outputData -> received = outputData);

        interactor.execute();

        List<PlannedMeal> meals = received.getPlannedMeals();
        assertEquals(1, meals.size());
        assertEquals(DayOfWeek.MONDAY, meals.get(0).getDay());
        assertEquals(MealType.DINNER, meals.get(0).getMealType());
        assertEquals("Pancakes", meals.get(0).getRecipeName());
    }

    @Test
    void emptyPlanIsPresentedAsAnEmptyList() {
        ViewMealPlanInteractor interactor = new ViewMealPlanInteractor(
                new InMemoryMealPlanDataAccessObject(), outputData -> received = outputData);

        interactor.execute();

        assertTrue(received.getPlannedMeals().isEmpty());
    }
}

