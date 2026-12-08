package use_case.actual_meal.actual_portion.add_actual_portion;

import entity.DailyFoodLog;
import entity.FoodItem;
import entity.FoodPortion;
import entity.MealSlot;
import entity.RecordedMeal;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.ActualFoodOption;
import use_case.food_bank.FoodBankLookupDataAccessInterface;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Adds one consumed food portion to an existing Actual slot.
 * A new recorded meal retains the time and nutrition snapshot of this entry.
 */
public final class AddActualPortionInteractor implements AddActualPortionInputBoundary {
    private final ActualMealDataAccessInterface dataAccess;
    private final FoodBankLookupDataAccessInterface foodBank;
    private final AddActualPortionOutputBoundary presenter;
    private final Clock clock;

    public AddActualPortionInteractor(ActualMealDataAccessInterface dataAccess,
                                      FoodBankLookupDataAccessInterface foodBank,
                                      AddActualPortionOutputBoundary presenter) {
        this(dataAccess, foodBank, presenter, Clock.systemDefaultZone());
    }

    public AddActualPortionInteractor(ActualMealDataAccessInterface dataAccess,
                                      FoodBankLookupDataAccessInterface foodBank,
                                      AddActualPortionOutputBoundary presenter,
                                      Clock clock) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.foodBank = Objects.requireNonNull(foodBank);
        this.presenter = Objects.requireNonNull(presenter);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public void loadFoods() {
        try {
            List<ActualFoodOption> options = new ArrayList<>();
            for (FoodItem food : foodBank.getAllFoods()) {
                options.add(new ActualFoodOption(food.getId(), food.getName()));
            }
            options.sort(Comparator.comparing(ActualFoodOption::getName,
                    String.CASE_INSENSITIVE_ORDER));
            presenter.prepareFoodsView(new AddActualPortionOptionsOutputData(options));
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to load foods from the Food Bank.");
        }
    }

    @Override
    public void execute(AddActualPortionInputData inputData) {
        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        if (inputData.getSlotId() == null || inputData.getSlotId().isBlank()) {
            presenter.prepareFailView("Please select an actual meal slot.");
            return;
        }
        if (inputData.getFoodId() == null || inputData.getFoodId().isBlank()) {
            presenter.prepareFailView("Please select a food.");
            return;
        }
        if (!Double.isFinite(inputData.getGrams()) || inputData.getGrams() <= 0) {
            presenter.prepareFailView("Enter a positive quantity in grams.");
            return;
        }

        final FoodItem food;
        try {
            food = foodBank.getFoodById(inputData.getFoodId());
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to read the selected food.");
            return;
        }
        if (food == null) {
            presenter.prepareFailView("The selected food does not exist.");
            return;
        }

        final String slotName;
        try {
            DailyFoodLog storedLog = dataAccess.findLogByDate(inputData.getDate());
            if (storedLog == null) {
                presenter.prepareFailView("Create an actual meal slot first.");
                return;
            }
            MealSlot slot = storedLog.getActualSlotById(inputData.getSlotId());
            if (slot == null) {
                presenter.prepareFailView("The selected actual meal slot does not exist.");
                return;
            }
            FoodPortion portion = FoodPortion.from(food, inputData.getGrams());
            DailyFoodLog updatedLog = copyLog(storedLog);
            RecordedMeal recordedMeal = new RecordedMeal(
                    UUID.randomUUID().toString(), slot.getId(),
                    LocalDateTime.of(inputData.getDate(), LocalTime.now(clock)),
                    List.of(portion));
            updatedLog.addMeal(recordedMeal);
            dataAccess.saveLog(updatedLog);
            slotName = slot.getName();
        } catch (ActualMealDataAccessException exception) {
            presenter.prepareFailView("Unable to save the actual food. Please try again.");
            return;
        } catch (IllegalArgumentException exception) {
            presenter.prepareFailView("The selected food or quantity is invalid.");
            return;
        }
        presenter.prepareSuccessView(new AddActualPortionOutputData(slotName, food.getName()));
    }

    /** Copies the log before saving a new entry, leaving the loaded log intact. */
    private static DailyFoodLog copyLog(DailyFoodLog original) {
        List<RecordedMeal> meals = new ArrayList<>();
        for (RecordedMeal meal : original.getRecordedMeals()) {
            meals.add(new RecordedMeal(meal.getId(), meal.getMealSlotId(),
                    meal.getConsumedAt(), meal.getPortions()));
        }
        return new DailyFoodLog(original.getId(), original.getDate(),
                original.getActualSlots(), meals);
    }
}
