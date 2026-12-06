package integration;

import data_access.InMemoryFoodDataAccessObject;
import data_access.InMemoryMealPlanDataAccessObject;
import data_access.JsonFoodDataAccessObject;
import data_access.SaveGeneratedDishDataAccessAdapter;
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
import org.opentest4j.TestAbortedException;
import use_case.create_plan.CreatePlanDataAccessInterface;
import use_case.edit_meal.PlannedMealDataAccessInterface;
import use_case.edit_meal.change.ChangePlannedPortionInputData;
import use_case.edit_meal.change.ChangePlannedPortionInteractor;
import use_case.edit_meal.change.ChangePlannedPortionOutputBoundary;
import use_case.edit_meal.change.ChangePlannedPortionOutputData;
import use_case.edit_meal.remove.RemovePlannedPortionInputData;
import use_case.edit_meal.remove.RemovePlannedPortionInteractor;
import use_case.edit_meal.remove.RemovePlannedPortionOutputBoundary;
import use_case.edit_meal.remove.RemovePlannedPortionOutputData;
import use_case.food_bank.FoodBankLookup;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputBoundary;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputData.DishSnapshot;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputData;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInteractor;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputBoundary;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputData.MealSlotChoices;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputData.SaveResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SaveGeneratedDishIntegrationTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);
    private static final String SLOT = "dinner";
    private static final FoodItem SALMON =
            new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    private static final FoodPortion EXISTING = FoodPortion.from(SALMON, 50);
    private static final DishSnapshot DISH =
            new DishSnapshot("Salmon Bowl", 250, new NutritionTotals(400, 30, 40, 12));

    private final Output output = new Output();

    @Test
    void restartsWithBothDishesAndSupportsExistingPortionEdits(@TempDir Path directory) throws Exception {
        Path foodsFile = directory.resolve("foods.json");
        Path historyFile = directory.resolve("history.json");
        JsonFoodDataAccessObject foodBank = new JsonFoodDataAccessObject(foodsFile);
        PlannedMealDataAccessInterface history = openHistory(historyFile, foodBank);
        foodBank.addFood(SALMON);
        createPlan((CreatePlanDataAccessInterface) history);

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

        JsonFoodDataAccessObject reopenedFoodBank = new JsonFoodDataAccessObject(foodsFile);
        PlannedMealDataAccessInterface reopenedHistory = openHistory(historyFile, reopenedFoodBank);
        assertOriginalAndDishes(portions(reopenedHistory), first.getFoodId(), second.getFoodId());

        reopenedFoodBank.updateFood(new FoodItem(SALMON.getId(), "Updated Salmon",
                new NutritionTotals(350, 12, 4, 18)));
        assertOriginalAndDishes(portions(openHistory(historyFile, reopenedFoodBank)),
                first.getFoodId(), second.getFoodId());

        reopenedFoodBank.deleteFood(SALMON.getId());
        JsonFoodDataAccessObject emptyFoodBank = new JsonFoodDataAccessObject(foodsFile);
        assertTrue(emptyFoodBank.getAllFoods().isEmpty());
        assertOriginalAndDishes(portions(openHistory(historyFile, emptyFoodBank)),
                first.getFoodId(), second.getFoodId());

        new ChangePlannedPortionInteractor(reopenedHistory, output)
                .execute(new ChangePlannedPortionInputData(DATE, SLOT, 1, 375));
        assertTrue(output.changed);
        List<FoodPortion> changed = portions(openHistory(historyFile, emptyFoodBank));
        assertEquals(3, changed.size());
        assertPortion(changed.get(0), EXISTING.getFoodId(), EXISTING.getFoodName(),
                EXISTING.getQuantityGrams(), EXISTING.getNutrition());
        assertPortion(changed.get(1), first.getFoodId(), DISH.title, 375,
                new NutritionTotals(600, 45, 60, 18));
        assertPortion(changed.get(2), second.getFoodId(), DISH.title, DISH.grams, DISH.nutrition);

        new RemovePlannedPortionInteractor(reopenedHistory, output)
                .execute(new RemovePlannedPortionInputData(DATE, SLOT, 1));
        assertTrue(output.removed);
        List<FoodPortion> remaining = portions(openHistory(historyFile, emptyFoodBank));
        assertEquals(2, remaining.size());
        assertPortion(remaining.get(0), EXISTING.getFoodId(), EXISTING.getFoodName(),
                EXISTING.getQuantityGrams(), EXISTING.getNutrition());
        assertPortion(remaining.get(1), second.getFoodId(), DISH.title, DISH.grams, DISH.nutrition);
    }

    @Test
    void reportsJsonWriteFailureWithoutPublishingTheNewPortion(@TempDir Path directory) throws Exception {
        JsonFoodDataAccessObject foodBank = new JsonFoodDataAccessObject(directory.resolve("foods.json"));
        Path historyDir = directory.resolve("history");
        Path historyFile = historyDir.resolve("history.json");
        PlannedMealDataAccessInterface history = openHistory(historyFile, foodBank);
        createPlan((CreatePlanDataAccessInterface) history);

        Path backup = Files.move(historyDir, directory.resolve("history-backup"));
        Files.createFile(historyDir); // Block directory creation while leaving the stored history intact.
        SaveGeneratedDishInputBoundary save = saveUseCase(history);
        save.execute(new SaveGeneratedDishInputData(DATE, SLOT, DISH));

        assertFalse(output.result.success);
        assertEquals("Could not save the dish.", output.result.message);
        assertOnlyExistingPortion(history);
        assertOnlyExistingPortion(openHistory(backup.resolve("history.json"), foodBank));
    }

    @Test
    void savesIntoAnExistingSlotWithoutAPlannedMeal() throws Exception {
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodDataAccessObject());
        history.save(new DailyMealPlan("plan", DATE), schedule());

        SaveGeneratedDishInputBoundary save = saveUseCase(history);
        save.execute(new SaveGeneratedDishInputData(DATE, SLOT, DISH));

        assertTrue(output.result.success);
        List<FoodPortion> saved = portions(history);
        assertEquals(1, saved.size());
        assertDishId(saved.get(0).getFoodId());
        assertPortion(saved.get(0), saved.get(0).getFoodId(), DISH.title, DISH.grams, DISH.nutrition);
    }

    @Test
    void rejectsAValidSnapshotThatWouldOverflowPlanNutrition() throws Exception {
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodDataAccessObject());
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
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodDataAccessObject());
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
        var history = new InMemoryMealPlanDataAccessObject(new InMemoryFoodDataAccessObject());
        saveUseCase(history).loadMealSlots(null);
        assertTrue(output.choices.options.isEmpty());
        assertEquals("Enter a date in YYYY-MM-DD format.", output.choices.message);
    }

    private SaveGeneratedDishInputBoundary saveUseCase(PlannedMealDataAccessInterface history) {
        return new SaveGeneratedDishInteractor(new SaveGeneratedDishDataAccessAdapter(history), output);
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

    private static PlannedMealDataAccessInterface openHistory(Path file, FoodBankLookup foodBank)
            throws ReflectiveOperationException {
        // PR #28 predates the JSON history class. Use its real implementation when the base is present.
        Class<?> historyType;
        try {
            historyType = Class.forName("data_access.JsonUserHistoryDataAccessObject");
        } catch (ClassNotFoundException exception) {
            throw new TestAbortedException("JSON User History is absent on the standalone PR base.", exception);
        }
        return (PlannedMealDataAccessInterface) historyType.getConstructor(Path.class, FoodBankLookup.class)
                .newInstance(file, foodBank);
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
