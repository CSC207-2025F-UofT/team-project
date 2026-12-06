package use_case.actual_meal.food;

import entity.DailyFoodLog;
import entity.FoodItem;
import entity.MealSlot;
import entity.NutritionTotals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.food_bank.FoodBankLookup;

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

class AddActualFoodInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);
    private FakeHistory history;
    private FakeFoodBank foodBank;
    private TestPresenter presenter;
    private AddActualFoodInteractor interactor;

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
        interactor = new AddActualFoodInteractor(history, foodBank, presenter, clock);
    }

    @Test
    void addsTwoPortionsAsRecordedMealsInTheSelectedActualSlot() {
        interactor.execute(new AddActualFoodInputData(DATE, "actual-lunch", "rice", 50));
        interactor.execute(new AddActualFoodInputData(DATE, "actual-lunch", "rice", 100));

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
        interactor.execute(new AddActualFoodInputData(DATE, "planned-lunch", "rice", 50));
        assertTrue(presenter.failure.contains("actual meal slot"));
        interactor.execute(new AddActualFoodInputData(DATE, "actual-lunch", "rice", -1));
        assertTrue(presenter.failure.contains("positive"));
        assertEquals(0, history.saveCount);
        assertTrue(history.log.getRecordedMeals().isEmpty());
    }

    @Test
    void rejectsMissingFoodAndMissingLog() {
        interactor.execute(new AddActualFoodInputData(DATE, "actual-lunch", "missing", 50));
        assertTrue(presenter.failure.contains("does not exist"));
        history.log = null;
        interactor.execute(new AddActualFoodInputData(DATE, "actual-lunch", "rice", 50));
        assertTrue(presenter.failure.contains("slot first"));
        assertEquals(0, history.saveCount);
    }

    @Test
    void failedSaveLeavesStoredLogUntouched() {
        DailyFoodLog original = history.log;
        history.failSave = true;

        interactor.execute(new AddActualFoodInputData(DATE, "actual-lunch", "rice", 50));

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
        AddActualFoodOutputBoundary throwingPresenter = new AddActualFoodOutputBoundary() {
            @Override
            public void prepareFoodsView(AddActualFoodOptionsOutputData outputData) { }

            @Override
            public void prepareSuccessView(AddActualFoodOutputData outputData) {
                throw new IllegalStateException("listener failed");
            }

            @Override
            public void prepareFailView(String message) {
                presenter.failure = message;
            }
        };
        AddActualFoodInteractor withThrowingPresenter = new AddActualFoodInteractor(
                history, foodBank, throwingPresenter);

        assertThrows(IllegalStateException.class, () -> withThrowingPresenter.execute(
                new AddActualFoodInputData(DATE, "actual-lunch", "rice", 50)));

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

    private static final class FakeFoodBank implements FoodBankLookup {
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

    private static final class TestPresenter implements AddActualFoodOutputBoundary {
        private AddActualFoodOutputData success;
        private AddActualFoodOptionsOutputData options;
        private String failure;

        @Override
        public void prepareFoodsView(AddActualFoodOptionsOutputData outputData) {
            options = outputData;
        }

        @Override
        public void prepareSuccessView(AddActualFoodOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}
