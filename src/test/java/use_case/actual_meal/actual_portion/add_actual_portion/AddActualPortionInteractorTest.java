package use_case.actual_meal.actual_portion.add_actual_portion;

import entity.DailyFoodLog;
import entity.FoodItem;
import entity.MealSlot;
import entity.NutritionTotals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.food_bank.FoodBankLookupDataAccessInterface;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests recording Food Bank portions in independent Actual meal slots. */
class AddActualPortionInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);
    private FakeHistory history;
    private FakeFoodBank foodBank;
    private TestPresenter presenter;
    private AddActualPortionInteractor interactor;

    @BeforeEach
    void setUp() {
        history = new FakeHistory();
        history.log = new DailyFoodLog("log-1", DATE);
        history.log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        foodBank = new FakeFoodBank();
        presenter = new TestPresenter();
        Clock clock = Clock.fixed(
                LocalDateTime.of(DATE, java.time.LocalTime.of(12, 30))
                        .toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        interactor = new AddActualPortionInteractor(history, foodBank, presenter, clock);
    }

    @Test
    void addsTwoPortionsAsRecordedMealsInTheSelectedActualSlot() {
        interactor.execute(new AddActualPortionInputData(DATE, "actual-lunch", "rice", 50));
        interactor.execute(new AddActualPortionInputData(DATE, "actual-lunch", "rice", 100));

        assertEquals(2, history.log.getRecordedMeals().size());
        assertEquals(2, history.saveCount);
        assertEquals("Lunch", history.log.getActualSlots().get(0).getName());
        assertEquals("actual-lunch", history.log.getRecordedMeals().get(0).getMealSlotId());
        assertEquals(DATE.atTime(12, 30),
                history.log.getRecordedMeals().get(0).getConsumedAt());
        assertEquals(150, history.log.getTotalNutrition().getCalories(), 0.0001);
        assertNotNull(presenter.success);
    }

    @Test
    void rejectsMissingSlotAndInvalidQuantityWithoutSaving() {
        interactor.execute(new AddActualPortionInputData(DATE, "planned-lunch", "rice", 50));
        assertTrue(presenter.failure.contains("actual meal slot"));
        interactor.execute(new AddActualPortionInputData(DATE, "actual-lunch", "rice", -1));
        assertTrue(presenter.failure.contains("positive"));
        assertEquals(0, history.saveCount);
        assertTrue(history.log.getRecordedMeals().isEmpty());
    }

    @Test
    void rejectsMissingFoodAndMissingLog() {
        interactor.execute(new AddActualPortionInputData(DATE, "actual-lunch", "missing", 50));
        assertTrue(presenter.failure.contains("does not exist"));
        history.log = null;
        interactor.execute(new AddActualPortionInputData(DATE, "actual-lunch", "rice", 50));
        assertTrue(presenter.failure.contains("slot first"));
        assertEquals(0, history.saveCount);
    }

    @Test
    void failedSaveLeavesStoredLogUntouched() {
        DailyFoodLog original = history.log;
        history.failSave = true;

        interactor.execute(new AddActualPortionInputData(DATE, "actual-lunch", "rice", 50));

        assertNull(presenter.success);
        assertNotNull(presenter.failure);
        assertTrue(original.getRecordedMeals().isEmpty());
        assertEquals(1, original.getActualSlots().size());
    }

    @Test
    void loadsFoodChoicesWithoutDependingOnPlannedSlots() {
        interactor.loadFoods();

        assertEquals(1, presenter.options.getFoods().size());
        assertEquals("rice", presenter.options.getFoods().get(0).getId());
    }

    @Test
    void throwingSuccessPresenterDoesNotReportAFailedSave() {
        AddActualPortionOutputBoundary throwingPresenter = new AddActualPortionOutputBoundary() {
            @Override
            public void prepareFoodsView(AddActualPortionOptionsOutputData outputData) { }

            @Override
            public void prepareSuccessView(AddActualPortionOutputData outputData) {
                throw new IllegalStateException("listener failed");
            }

            @Override
            public void prepareFailView(String message) {
                presenter.failure = message;
            }
        };
        AddActualPortionInteractor withThrowingPresenter = new AddActualPortionInteractor(
                history, foodBank, throwingPresenter);

        assertThrows(IllegalStateException.class, () -> withThrowingPresenter.execute(
                new AddActualPortionInputData(DATE, "actual-lunch", "rice", 50)));

        assertEquals(1, history.saveCount);
        assertEquals(1, history.log.getRecordedMeals().size());
        assertNull(presenter.failure);
    }

    private static final class FakeHistory implements ActualMealDataAccessInterface {
        private DailyFoodLog log;
        private boolean failSave;
        private int saveCount;

        @Override
        public DailyFoodLog findLogByDate(LocalDate date) {
            return log;
        }

        @Override
        public void saveLog(DailyFoodLog updated) throws ActualMealDataAccessException {
            if (failSave) {
                throw new ActualMealDataAccessException("write failed");
            }
            log = updated;
            saveCount++;
        }
    }

    private static final class FakeFoodBank implements FoodBankLookupDataAccessInterface {
        private final FoodItem rice = new FoodItem("rice", "Rice",
                new NutritionTotals(100, 2, 20, 0));

        @Override
        public List<FoodItem> getAllFoods() {
            return List.of(rice);
        }

        @Override
        public FoodItem getFoodById(String foodId) {
            return rice.getId().equals(foodId) ? rice : null;
        }
    }

    private static final class TestPresenter implements AddActualPortionOutputBoundary {
        private AddActualPortionOutputData success;
        private AddActualPortionOptionsOutputData options;
        private String failure;

        @Override
        public void prepareFoodsView(AddActualPortionOptionsOutputData outputData) {
            options = outputData;
        }

        @Override
        public void prepareSuccessView(AddActualPortionOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}
