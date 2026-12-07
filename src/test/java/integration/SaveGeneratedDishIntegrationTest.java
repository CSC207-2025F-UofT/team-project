package integration;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;
import data_access.user_history.InMemoryMealPlanDataAccessObject;
import data_access.food_bank.JsonFoodBankDataAccessObject;
import data_access.user_history.JsonUserHistoryDataAccessObject;
import data_access.meal_generator.SaveGeneratedDishDataAccessObject;
import entity.DailyMealPlan;
import entity.FoodItem;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.planned_meal.create_plan.CreatePlanDataAccessInterface;
import use_case.planned_meal.PlannedMealDataAccessInterface;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionInputData;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionInteractor;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionOutputBoundary;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionOutputData;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionInputData;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionInteractor;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionOutputBoundary;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionOutputData;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputBoundary;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputData.DishSnapshot;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputData;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInteractor;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputBoundary;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputData.MealSlotChoices;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputData.SaveResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SaveGeneratedDishIntegrationTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-05T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate DATE = LocalDate.now(CLOCK);
    private static final String SLOT = "dinner";
    private static final FoodItem SALMON =
            new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    private static final FoodPortion EXISTING = FoodPortion.from(SALMON, 50);
    private static final DishSnapshot DISH =
            new DishSnapshot("Salmon Bowl", 250, new NutritionTotals(400, 30, 40, 12));

    private final Output output = new Output();

    @Test
    void requiresAcknowledgementAndPersistsKnownZeroSeparatelyFromUnknown(@TempDir Path directory) throws Exception {
        Path foodsFile = directory.resolve("foods.json");
        Path historyFile = directory.resolve("history.json");
        JsonFoodBankDataAccessObject foodBank = new JsonFoodBankDataAccessObject(foodsFile);
        foodBank.addFood(SALMON);
        byte[] foodsBefore = Files.readAllBytes(foodsFile);
        JsonUserHistoryDataAccessObject history = new JsonUserHistoryDataAccessObject(historyFile, foodBank);
        createPlan(history);
        byte[] historyBefore = Files.readAllBytes(historyFile);
        DishSnapshot partial = new DishSnapshot("Unknown serving", 0,
                NutritionTotals.fromKnown(null, 0.0, null, 2.0), true);
        SaveGeneratedDishInputBoundary useCase = saveUseCase(history);

        useCase.execute(new SaveGeneratedDishInputData(DATE, SLOT, partial));
        assertFalse(output.result.success);
        assertArrayEquals(historyBefore, Files.readAllBytes(historyFile));

        useCase.execute(new SaveGeneratedDishInputData(DATE, SLOT, partial, true));
        assertTrue(output.result.success);
        var reopened = new JsonUserHistoryDataAccessObject(historyFile, foodBank);
        FoodPortion saved = portions(reopened).get(1);
        assertTrue(saved.hasPartialWeight());
        assertEquals(0.0, saved.getQuantityGrams());
        NutritionTotals nutrition = saved.getNutrition();
        assertEquals(0.0, nutrition.getProtein());
        assertEquals(0.0, nutrition.getCalories());
        assertTrue(nutrition.isKnown(NutritionTotals.MISSING_PROTEIN));
        assertFalse(nutrition.isKnown(NutritionTotals.MISSING_CALORIES));
        assertFalse(nutrition.isKnown(NutritionTotals.MISSING_CARBS));
        assertFalse(reopened.findPlanByDate(DATE).getTotalNutrition().isComplete());
        assertTrue(portions(reopened).get(0).getNutrition().isComplete());
        assertArrayEquals(foodsBefore, Files.readAllBytes(foodsFile));
    }

    @Test
    void restartsWithBothDishesAndSupportsExistingPortionEdits(@TempDir Path directory) throws Exception {
        Path foodsFile = directory.resolve("foods.json");
        Path historyFile = directory.resolve("history.json");
        JsonFoodBankDataAccessObject foodBank = new JsonFoodBankDataAccessObject(foodsFile);
        JsonUserHistoryDataAccessObject history = new JsonUserHistoryDataAccessObject(historyFile, foodBank);
        foodBank.addFood(SALMON);
        byte[] originalFoods = Files.readAllBytes(foodsFile);
        createPlan(history);

        SaveGeneratedDishInputBoundary save = saveUseCase(history);
        save.execute(new SaveGeneratedDishInputData(DATE, SLOT, DISH));
        assertTrue(output.result.success);
        save.execute(new SaveGeneratedDishInputData(DATE, SLOT, DISH));
        assertTrue(output.result.success);

        List<FoodPortion> saved = portions(history);
        FoodPortion first = saved.get(1);
        FoodPortion second = saved.get(2);
        assertDishId(first.getFoodId());
        assertDishId(second.getFoodId());
        assertNotEquals(first.getFoodId(), second.getFoodId());
        assertNull(foodBank.getFoodById(first.getFoodId()));
        assertNull(foodBank.getFoodById(second.getFoodId()));
        assertEquals(1, foodBank.getAllFoods().size());
        assertArrayEquals(originalFoods, Files.readAllBytes(foodsFile));

        JsonFoodBankDataAccessObject reopenedFoodBank = new JsonFoodBankDataAccessObject(foodsFile);
        JsonUserHistoryDataAccessObject reopenedHistory =
                new JsonUserHistoryDataAccessObject(historyFile, reopenedFoodBank);
        assertOriginalAndDishes(portions(reopenedHistory), first.getFoodId(), second.getFoodId());

        reopenedFoodBank.updateFood(new FoodItem(SALMON.getId(), "Updated Salmon",
                new NutritionTotals(350, 12, 4, 18)));
        assertOriginalAndDishes(portions(new JsonUserHistoryDataAccessObject(historyFile, reopenedFoodBank)),
                first.getFoodId(), second.getFoodId());

        reopenedFoodBank.deleteFood(SALMON.getId());
        JsonFoodBankDataAccessObject emptyFoodBank = new JsonFoodBankDataAccessObject(foodsFile);
        assertTrue(emptyFoodBank.getAllFoods().isEmpty());
        assertOriginalAndDishes(portions(new JsonUserHistoryDataAccessObject(historyFile, emptyFoodBank)),
                first.getFoodId(), second.getFoodId());

        new ChangePlannedPortionInteractor(reopenedHistory, output)
                .execute(new ChangePlannedPortionInputData(DATE, SLOT, 1, 375));
        assertTrue(output.changed);
        List<FoodPortion> changed = portions(new JsonUserHistoryDataAccessObject(historyFile, emptyFoodBank));
        assertEquals(3, changed.size());
        assertPortion(changed.get(0), EXISTING.getFoodId(), EXISTING.getFoodName(),
                EXISTING.getQuantityGrams(), EXISTING.getNutrition());
        assertPortion(changed.get(1), first.getFoodId(), DISH.title, 375,
                new NutritionTotals(600, 45, 60, 18));
        assertPortion(changed.get(2), second.getFoodId(), DISH.title, DISH.grams, DISH.nutrition);

        new RemovePlannedPortionInteractor(reopenedHistory, output)
                .execute(new RemovePlannedPortionInputData(DATE, SLOT, 1));
        assertTrue(output.removed);
        List<FoodPortion> remaining = portions(new JsonUserHistoryDataAccessObject(historyFile, emptyFoodBank));
        assertEquals(2, remaining.size());
        assertPortion(remaining.get(0), EXISTING.getFoodId(), EXISTING.getFoodName(),
                EXISTING.getQuantityGrams(), EXISTING.getNutrition());
        assertPortion(remaining.get(1), second.getFoodId(), DISH.title, DISH.grams, DISH.nutrition);
    }

    @Test
    void reportsJsonWriteFailureWithoutPublishingTheNewPortion(@TempDir Path directory) throws Exception {
        Path foodsFile = directory.resolve("foods.json");
        JsonFoodBankDataAccessObject foodBank = new JsonFoodBankDataAccessObject(foodsFile);
        foodBank.addFood(SALMON);
        byte[] originalFoods = Files.readAllBytes(foodsFile);
        Path historyDir = directory.resolve("history");
        Path historyFile = historyDir.resolve("history.json");
        JsonUserHistoryDataAccessObject history = new JsonUserHistoryDataAccessObject(historyFile, foodBank);
        createPlan(history);

        Path backup = Files.move(historyDir, directory.resolve("history-backup"));
        Files.createFile(historyDir); // Block directory creation while leaving the stored history intact.
        SaveGeneratedDishInputBoundary save = saveUseCase(history);
        save.execute(new SaveGeneratedDishInputData(DATE, SLOT, DISH));

        assertFalse(output.result.success);
        assertEquals("Could not save the dish.", output.result.message);
        assertOnlyExistingPortion(history);
        assertOnlyExistingPortion(new JsonUserHistoryDataAccessObject(backup.resolve("history.json"), foodBank));
        assertArrayEquals(originalFoods, Files.readAllBytes(foodsFile));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void savesTodayOrLaterIntoAnExistingSlotWithoutAPlannedMeal(int daysAhead) throws Exception {
        LocalDate date = DATE.plusDays(daysAhead);
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodBankDataAccessObject());
        history.save(new DailyMealPlan("plan", date), schedule());

        SaveGeneratedDishInputBoundary save = saveUseCase(history);
        save.loadMealSlots(date);
        assertEquals(SLOT, output.choices.options.get(0).id);
        save.execute(new SaveGeneratedDishInputData(date, SLOT, DISH));

        assertTrue(output.result.success);
        List<FoodPortion> saved = history.findPlanByDate(date).getMealBySlotId(SLOT).getPortions();
        assertEquals(1, saved.size());
        assertDishId(saved.get(0).getFoodId());
        assertPortion(saved.get(0), saved.get(0).getFoodId(), DISH.title, DISH.grams, DISH.nutrition);
    }

    @Test
    void rejectsSavingToAnExistingPastPlanAndLeavesItsPortionsIntact() throws Exception {
        LocalDate pastDate = DATE.minusDays(1);
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodBankDataAccessObject());
        var meal = new PlannedMeal("dinner-meal", SLOT, List.of(EXISTING));
        history.save(new DailyMealPlan("plan", pastDate, List.of(meal)), schedule());

        SaveGeneratedDishInputBoundary save = saveUseCase(history);
        save.loadMealSlots(pastDate);
        assertEquals(pastDate, output.choices.date);
        assertTrue(output.choices.options.isEmpty());

        save.execute(new SaveGeneratedDishInputData(pastDate, SLOT, DISH));
        assertFalse(output.result.success);
        assertEquals("Past meal plans are read-only. Select today or a future date.", output.result.message);
        assertEquals(output.choices.message, output.result.message);
        assertEquals(List.of(EXISTING),
                history.findPlanByDate(pastDate).getMealBySlotId(SLOT).getPortions());
    }

    @Test
    void rejectsAValidSnapshotThatWouldOverflowPlanNutrition() throws Exception {
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodBankDataAccessObject());
        history.save(new DailyMealPlan("plan", DATE), schedule());
        var hugeDish = new DishSnapshot("Dish", 1, new NutritionTotals(Double.MAX_VALUE, 0, 0, 0));

        SaveGeneratedDishInputBoundary save = saveUseCase(history);
        var input = new SaveGeneratedDishInputData(DATE, SLOT, hugeDish);
        save.execute(input);
        assertTrue(output.result.success);
        save.execute(input);

        assertFalse(output.result.success);
        assertEquals(1, portions(history).size());
    }

    @ParameterizedTest
    @MethodSource("invalidRequests")
    void rejectsInvalidRequestsWithoutUpdatingThePlan(SaveGeneratedDishInputData input, String message)
            throws Exception {
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodBankDataAccessObject());
        createPlan(history);
        SaveGeneratedDishInputBoundary save = saveUseCase(history);

        save.execute(input);

        assertNotNull(output.result);
        assertFalse(output.result.success);
        assertEquals(message, output.result.message);
        assertOnlyExistingPortion(history);
    }

    @Test
    void publishesAnEmptySlotListForAnInvalidDate() {
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodBankDataAccessObject());
        saveUseCase(history).loadMealSlots(null);
        assertTrue(output.choices.options.isEmpty());
        assertEquals("Enter a date in YYYY-MM-DD format.", output.choices.message);
    }

    private SaveGeneratedDishInputBoundary saveUseCase(PlannedMealDataAccessInterface history) {
        return new SaveGeneratedDishInteractor(new SaveGeneratedDishDataAccessObject(history), output, CLOCK);
    }

    private static Stream<Arguments> invalidRequests() {
        Stream<Arguments> destinations = Stream.of(
                Arguments.of(null, "Select a date."),
                Arguments.of(new SaveGeneratedDishInputData(null, SLOT, DISH), "Select a date."),
                Arguments.of(new SaveGeneratedDishInputData(DATE.plusDays(1), SLOT, DISH),
                        "No meal plan exists for this date."),
                Arguments.of(new SaveGeneratedDishInputData(DATE, null, DISH), "Select a meal slot."),
                Arguments.of(new SaveGeneratedDishInputData(DATE, " ", DISH), "Select a meal slot."),
                Arguments.of(new SaveGeneratedDishInputData(DATE, "missing", DISH),
                        "The selected meal slot no longer exists."),
                Arguments.of(new SaveGeneratedDishInputData(DATE, SLOT, null), "The dish title is missing."),
                Arguments.of(new SaveGeneratedDishInputData(DATE, SLOT,
                        new DishSnapshot(null, DISH.grams, DISH.nutrition)), "The dish title is missing."),
                Arguments.of(new SaveGeneratedDishInputData(DATE, SLOT,
                        new DishSnapshot(" ", DISH.grams, DISH.nutrition)), "The dish title is missing."),
                Arguments.of(new SaveGeneratedDishInputData(DATE, SLOT,
                        new DishSnapshot(DISH.title, DISH.grams, null)), "Dish nutrition or weight is incomplete."));
        Stream<Arguments> quantities = Stream.of(0.0, -1.0, Double.NaN,
                        Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)
                .map(grams -> Arguments.of(new SaveGeneratedDishInputData(DATE, SLOT,
                                new DishSnapshot(DISH.title, grams, DISH.nutrition)),
                        "Dish nutrition or weight is incomplete."));
        return Stream.concat(destinations, quantities);
    }

    private static void createPlan(CreatePlanDataAccessInterface history) throws Exception {
        PlannedMeal meal = new PlannedMeal("dinner-meal", SLOT, List.of(EXISTING));
        history.save(new DailyMealPlan("plan", DATE, List.of(meal)), schedule());
    }

    private static MealSchedule schedule() {
        return new MealSchedule(List.of(new MealSlot(SLOT, "Dinner")));
    }

    private static List<FoodPortion> portions(PlannedMealDataAccessInterface history) throws Exception {
        return history.findPlanByDate(DATE).getMealBySlotId(SLOT).getPortions();
    }

    private static void assertOnlyExistingPortion(PlannedMealDataAccessInterface history) throws Exception {
        List<FoodPortion> saved = portions(history);
        assertEquals(1, saved.size());
        assertPortion(saved.get(0), EXISTING.getFoodId(), EXISTING.getFoodName(),
                EXISTING.getQuantityGrams(), EXISTING.getNutrition());
    }

    private static void assertOriginalAndDishes(List<FoodPortion> portions, String firstId, String secondId) {
        assertEquals(3, portions.size());
        assertPortion(portions.get(0), EXISTING.getFoodId(), EXISTING.getFoodName(),
                EXISTING.getQuantityGrams(), EXISTING.getNutrition());
        assertPortion(portions.get(1), firstId, DISH.title, DISH.grams, DISH.nutrition);
        assertPortion(portions.get(2), secondId, DISH.title, DISH.grams, DISH.nutrition);
    }

    private static void assertDishId(String id) {
        assertTrue(id.startsWith("dish-"));
        assertDoesNotThrow(() -> UUID.fromString(id.substring("dish-".length())));
    }

    private static void assertPortion(FoodPortion portion, String id, String name,
                                      double grams, NutritionTotals nutrition) {
        assertEquals(id, portion.getFoodId());
        assertEquals(name, portion.getFoodName());
        assertEquals(grams, portion.getQuantityGrams());
        assertEquals(nutrition.getCalories(), portion.getNutrition().getCalories());
        assertEquals(nutrition.getProtein(), portion.getNutrition().getProtein());
        assertEquals(nutrition.getCarbs(), portion.getNutrition().getCarbs());
        assertEquals(nutrition.getFat(), portion.getNutrition().getFat());
    }

    private static final class Output implements SaveGeneratedDishOutputBoundary,
            ChangePlannedPortionOutputBoundary, RemovePlannedPortionOutputBoundary {
        private SaveResult result;
        private MealSlotChoices choices;
        private boolean changed;
        private boolean removed;

        @Override
        public void prepareMealSlotChoices(MealSlotChoices choices) {
            this.choices = choices;
        }

        @Override
        public void prepareSaveResult(SaveResult result) {
            this.result = result;
        }

        @Override
        public void prepareSuccessView(ChangePlannedPortionOutputData output) {
            changed = true;
        }

        @Override
        public void prepareSuccessView(RemovePlannedPortionOutputData output) {
            removed = true;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            fail(errorMessage);
        }
    }
}
