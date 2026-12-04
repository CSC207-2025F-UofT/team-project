package use_case.meal_generator.generate_meal;

import use_case.meal_generator.generate_meal.GenerateMealOutputBoundary.RecipeFailureReason;
import use_case.meal_generator.generate_meal.GenerateMealOutputData.Option;
import use_case.meal_generator.search_recipe.SearchRecipeOutputData;

import entity.FoodItem;
import entity.NutritionTotals;
import use_case.food_bank.FoodBankLookup;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies ingredient ordering, food ID resolution, and request validation. */
class GenerateMealInteractorTest {
    private final FoodItem salmon = new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final FoodBankLookup foodBank = new FoodBankLookup() {
        @Override
        public List<FoodItem> getAllFoods() {
            return List.of(salmon, new FoodItem("apple", "apple", new NutritionTotals(52, 0, 14, 0)));
        }

        @Override
        public FoodItem getFoodById(String foodId) {
            return salmon.getId().equals(foodId) ? salmon : null;
        }
    };

    @Test
    void loadsIngredientChoicesWithDisplayDataInCaseInsensitiveNameOrder() {
        countingInteractor(new AtomicInteger()).loadIngredients();

        assertEquals(2, presenter.choices.size());
        Option appleChoice = presenter.choices.get(0);
        assertEquals("apple", appleChoice.getFoodId());
        assertEquals("apple", appleChoice.getName());
        assertEquals(52, appleChoice.getCaloriesPer100g());
        Option salmonChoice = presenter.choices.get(1);
        assertEquals("salmon", salmonChoice.getFoodId());
        assertEquals("Salmon", salmonChoice.getName());
        assertEquals(200, salmonChoice.getCaloriesPer100g());
    }

    @Test
    void resolvesSelectedIdAndUsesFoodFromRepository() throws Exception {
        SearchRecipeOutputData expected = new SearchRecipeOutputData(
                "Provider", "Salmon", List.of("Oil"),
                List.of(new SearchRecipeOutputData.Row("Salmon", 100.0, 200.0, "100 g")), 200.0);
        GenerateMealInteractor interactor = new GenerateMealInteractor(foodBank, presenter,
                (input, output) -> {
                    assertEquals(1, input.getFoods().size());
                    assertSame(salmon, input.getFoods().get(0));
                    assertEquals(200, input.getTargetCalories());
                    output.prepareSuccessView(expected);
                });

        interactor.execute(new GenerateMealInputData(List.of("salmon"), 200));

        assertEquals(expected.source, presenter.result.source);
        assertEquals(expected.title, presenter.result.title);
        assertEquals(expected.missingIngredientNames, presenter.result.missingIngredientNames);
        assertEquals(expected.calories, presenter.result.calories);
        assertEquals(1, presenter.result.rows.size());
        assertEquals(expected.rows.get(0).grams, presenter.result.rows.get(0).grams);
        assertEquals(expected.rows.get(0).calories, presenter.result.rows.get(0).calories);
        assertEquals(expected.rows.get(0).originalMeasure, presenter.result.rows.get(0).originalMeasure);
        assertNull(presenter.failure);
    }

    @Test
    void forwardsAllRecipesInOrderWithTheirOwnDetails() throws Exception {
        SearchRecipeOutputData.Recipe first = new SearchRecipeOutputData.Recipe(
                "First provider", "Roast Salmon", List.of(),
                List.of(new SearchRecipeOutputData.Row("Salmon", 100.0, 200.0, "150 g")),
                200.0, "Roast the salmon.");
        SearchRecipeOutputData.Recipe second = new SearchRecipeOutputData.Recipe(
                "Second provider", "Lemon Salmon", List.of("Lemon"),
                List.of(new SearchRecipeOutputData.Row("Salmon", null, null, "1 fillet")),
                null, "Serve with lemon.");
        GenerateMealInteractor interactor = new GenerateMealInteractor(foodBank, presenter,
                (input, output) -> output.prepareSuccessView(new SearchRecipeOutputData(List.of(first, second))));

        interactor.execute(new GenerateMealInputData(List.of("salmon"), 200));

        assertEquals(2, presenter.result.recipes.size());
        GenerateMealOutputData.Recipe firstResult = presenter.result.recipes.get(0);
        assertEquals(first.title, firstResult.title);
        assertEquals(first.instructions, firstResult.instructions);
        assertEquals(100.0, firstResult.rows.get(0).grams);

        GenerateMealOutputData.Recipe secondResult = presenter.result.recipes.get(1);
        assertEquals(second.title, secondResult.title);
        assertEquals(second.source, secondResult.source);
        assertEquals(second.instructions, secondResult.instructions);
        assertEquals(List.of("Lemon"), secondResult.missingIngredientNames);
        assertEquals("1 fillet", secondResult.rows.get(0).originalMeasure);
        assertNull(secondResult.calories);
        assertNull(presenter.failure);
    }

    @Test
    void rejectsInvalidTargetsBeforeCallingSearch() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        GenerateMealInteractor interactor = countingInteractor(requests);

        for (double target : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            interactor.execute(new GenerateMealInputData(List.of("salmon"), target));
            assertEquals(RecipeFailureReason.INVALID_TARGET, presenter.failure);
        }

        assertEquals(0, requests.get());
    }

    @Test
    void rejectsEmptyOrStaleSelectionBeforeCallingSearch() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        GenerateMealInteractor interactor = countingInteractor(requests);

        interactor.execute(new GenerateMealInputData(List.of(), 200));
        assertEquals(RecipeFailureReason.INVALID_INGREDIENT_SELECTION, presenter.failure);

        interactor.execute(new GenerateMealInputData(
                List.of("salmon", "missing-id"), 200));
        assertEquals(RecipeFailureReason.STALE_FOOD_SELECTION, presenter.failure);
        assertEquals(0, requests.get());
    }

    @Test
    void reportsSearchFailureWithoutProviderDetails() throws Exception {
        GenerateMealInteractor interactor = new GenerateMealInteractor(foodBank, presenter,
                (input, output) -> output.prepareFailView(null));

        interactor.execute(new GenerateMealInputData(List.of("salmon"), 200));

        assertNull(presenter.result);
        assertEquals(RecipeFailureReason.SEARCH_FAILED, presenter.failure);
    }

    @Test
    void propagatesInterruptedSearchWithoutPublishingAResult() {
        InterruptedException interruption = new InterruptedException("Search cancelled");
        GenerateMealInteractor interactor = new GenerateMealInteractor(foodBank, presenter,
                (input, output) -> {
                    throw interruption;
                });

        InterruptedException thrown = assertThrows(InterruptedException.class,
                () -> interactor.execute(new GenerateMealInputData(List.of("salmon"), 200)));

        assertSame(interruption, thrown);
        assertNull(presenter.result);
        assertNull(presenter.failure);
    }

    private GenerateMealInteractor countingInteractor(AtomicInteger requests) {
        return new GenerateMealInteractor(foodBank, presenter, (input, output) -> {
            requests.incrementAndGet();
            throw new AssertionError("Recipe search called before validating input");
        });
    }

    private static final class RecordingPresenter implements GenerateMealOutputBoundary {
        private List<Option> choices = List.of();
        private GenerateMealOutputData result;
        private RecipeFailureReason failure;

        @Override
        public void prepareIngredientChoices(GenerateMealOutputData.IngredientChoices choices) {
            this.choices = choices.getOptions();
        }

        @Override
        public void prepareSuccessView(GenerateMealOutputData result, BooleanSupplier isCurrent) {
            this.result = result;
        }

        @Override
        public void prepareFailView(RecipeFailureReason reason, BooleanSupplier isCurrent) {
            this.failure = reason;
        }
    }
}
