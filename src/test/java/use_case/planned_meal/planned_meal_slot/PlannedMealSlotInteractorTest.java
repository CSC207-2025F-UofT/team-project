package use_case.planned_meal.planned_meal_slot;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;
import data_access.user_history.InMemoryMealPlanDataAccessObject;
import entity.DailyMealPlan;
import entity.FoodItem;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import org.junit.jupiter.api.Test;
import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.planned_meal_slot.add_planned_meal_slot.AddMealSlotInputData;
import use_case.planned_meal.planned_meal_slot.add_planned_meal_slot.AddMealSlotInteractor;
import use_case.planned_meal.planned_meal_slot.add_planned_meal_slot.AddMealSlotOutputBoundary;
import use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemoveMealSlotInputData;
import use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemoveMealSlotInteractor;
import use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemoveMealSlotOutputBoundary;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests adding and removing slots while keeping plans and schedules consistent. */
class PlannedMealSlotInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    @Test
    void insertsEmptySlotImmediatelyAfterSelectedSlot() throws Exception {
        Fixture fixture = new Fixture(true);
        Result presenter = new Result();

        new AddMealSlotInteractor(fixture.dao, presenter).execute(
                new AddMealSlotInputData(DATE, "breakfast", " Second breakfast "));

        assertNull(presenter.error);
        MealSchedule updated = fixture.dao.findScheduleByPlanId("plan-1");
        assertEquals(List.of("Breakfast", "Second breakfast", "Lunch"),
                updated.getSlots().stream().map(MealSlot::getName).collect(Collectors.toList()));
        assertEquals(presenter.output.getSlotId(), updated.getSlots().get(1).getId());
        assertEquals(1, fixture.dao.findPlanByDate(DATE).getPlannedMeals().size());
        assertEquals(100, presenter.output.getDailyCalories());
    }

    @Test
    void canAddFirstSlotToAnEmptySchedule() throws Exception {
        Fixture fixture = new Fixture(false);
        Result presenter = new Result();

        new AddMealSlotInteractor(fixture.dao, presenter).execute(
                new AddMealSlotInputData(DATE, null, "Brunch"));

        assertNull(presenter.error);
        assertEquals("Brunch", fixture.dao.findScheduleByPlanId("plan-1")
                .getSlots().get(0).getName());
        assertEquals(1, presenter.output.getSlotCount());
    }

    @Test
    void removesSlotAndItsPlannedFoodWithoutChangingOtherSlots() throws Exception {
        Fixture fixture = new Fixture(true);
        Result presenter = new Result();

        new RemoveMealSlotInteractor(fixture.dao, presenter).execute(
                new RemoveMealSlotInputData(DATE, "breakfast"));

        assertNull(presenter.error);
        assertEquals(List.of("lunch"), fixture.dao.findScheduleByPlanId("plan-1")
                .getSlots().stream().map(MealSlot::getId).collect(Collectors.toList()));
        assertTrue(fixture.dao.findPlanByDate(DATE).getPlannedMeals().isEmpty());
        assertEquals(0, presenter.output.getDailyCalories());
    }

    @Test
    void rejectsInvalidInputWithoutChangingStoredData() throws Exception {
        Fixture fixture = new Fixture(true);
        DailyMealPlan originalPlan = fixture.dao.findPlanByDate(DATE);
        MealSchedule originalSchedule = fixture.dao.findScheduleByPlanId("plan-1");
        Result presenter = new Result();

        AddMealSlotInteractor add = new AddMealSlotInteractor(fixture.dao, presenter);
        add.execute(new AddMealSlotInputData(DATE, "breakfast", "  "));
        assertEquals("Meal slot name cannot be empty.", presenter.error);
        add.execute(new AddMealSlotInputData(DATE, "unknown", "Snack"));
        assertEquals("Select an existing meal slot to add after.", presenter.error);

        new RemoveMealSlotInteractor(fixture.dao, presenter).execute(
                new RemoveMealSlotInputData(DATE, "unknown"));
        assertEquals("The selected meal slot does not exist.", presenter.error);
        assertSame(originalPlan, fixture.dao.findPlanByDate(DATE));
        assertSame(originalSchedule, fixture.dao.findScheduleByPlanId("plan-1"));
    }

    @Test
    void failedSaveLeavesPlanAndScheduleUnchanged() throws Exception {
        Fixture fixture = new Fixture(true);
        DailyMealPlan originalPlan = fixture.dao.findPlanByDate(DATE);
        MealSchedule originalSchedule = fixture.dao.findScheduleByPlanId("plan-1");
        MealSlotDataAccessInterface failing = new MealSlotDataAccessInterface() {
            @Override
            public DailyMealPlan findPlanByDate(LocalDate date) {
                return fixture.dao.findPlanByDate(date);
            }

            @Override
            public MealSchedule findScheduleByPlanId(String planId) {
                return fixture.dao.findScheduleByPlanId(planId);
            }

            @Override
            public void saveUpdatedPlanAndSchedule(DailyMealPlan plan, MealSchedule schedule)
                    throws PlannedMealDataAccessException {
                throw new PlannedMealDataAccessException("Simulated save failure");
            }
        };
        Result presenter = new Result();

        new RemoveMealSlotInteractor(failing, presenter).execute(
                new RemoveMealSlotInputData(DATE, "breakfast"));

        assertEquals("Unable to access the meal schedule. Please try again.", presenter.error);
        assertSame(originalPlan, fixture.dao.findPlanByDate(DATE));
        assertSame(originalSchedule, fixture.dao.findScheduleByPlanId("plan-1"));
        assertNotNull(originalPlan.getMealBySlotId("breakfast"));
    }

    @Test
    void repositoryRejectsOrphanedPlannedMealBeforeChangingEitherRecord() throws Exception {
        Fixture fixture = new Fixture(true);
        DailyMealPlan originalPlan = fixture.dao.findPlanByDate(DATE);
        MealSchedule originalSchedule = fixture.dao.findScheduleByPlanId("plan-1");

        boolean rejected = false;
        try {
            fixture.dao.saveUpdatedPlanAndSchedule(originalPlan,
                    new MealSchedule(List.of(new MealSlot("lunch", "Lunch"))));
        } catch (PlannedMealDataAccessException exception) {
            rejected = true;
        }

        assertTrue(rejected);
        assertSame(originalPlan, fixture.dao.findPlanByDate(DATE));
        assertSame(originalSchedule, fixture.dao.findScheduleByPlanId("plan-1"));
    }

    private static final class Fixture {
        private final InMemoryMealPlanDataAccessObject dao =
                new InMemoryMealPlanDataAccessObject(new InMemoryFoodBankDataAccessObject());

        Fixture(boolean withSlots) throws Exception {
            DailyMealPlan plan = new DailyMealPlan("plan-1", DATE);
            MealSchedule schedule = new MealSchedule();
            if (withSlots) {
                schedule.addSlot(new MealSlot("breakfast", "Breakfast"));
                schedule.addSlot(new MealSlot("lunch", "Lunch"));
                FoodItem oats = new FoodItem("oats", "Oats",
                        new NutritionTotals(200, 5, 30, 2));
                PlannedMeal meal = new PlannedMeal("meal-1", "breakfast");
                meal.addPortion(FoodPortion.from(oats, 50));
                plan.addMeal(meal);
            }
            dao.save(plan, schedule);
        }
    }

    private static final class Result implements AddMealSlotOutputBoundary,
            RemoveMealSlotOutputBoundary {
        private MealSlotUpdateOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(MealSlotUpdateOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
