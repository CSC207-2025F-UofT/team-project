package use_case.meal_generator.generate;

import use_case.meal_generator.RecipeCuisine;
import use_case.meal_generator.generate.MealGeneratorOutputBoundary.RecipeFailureReason;

import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Verifies ingredient ordering, food ID resolution, and request validation. */
class MealGeneratorInteractorTest {
    private final FoodItem salmon = new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final MealGeneratorDataAccessInterface foodBank = new MealGeneratorDataAccessInterface() {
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
        MealGeneratorOption appleChoice = presenter.choices.get(0);
        assertEquals("apple", appleChoice.getFoodId());
        assertEquals("apple", appleChoice.getName());
        assertEquals(52, appleChoice.getCaloriesPer100g());
        MealGeneratorOption salmonChoice = presenter.choices.get(1);
        assertEquals("salmon", salmonChoice.getFoodId());
        assertEquals("Salmon", salmonChoice.getName());
        assertEquals(200, salmonChoice.getCaloriesPer100g());
    }

    @Test
    void resolvesSelectedIdAndUsesFoodFromRepository() throws Exception {
        MealGeneratorOutputData expected = new MealGeneratorOutputData(
                "Provider", "Salmon", List.of(), List.of(), null);
        MealGeneratorInteractor interactor = new MealGeneratorInteractor(foodBank, presenter,
                (foods, target, cuisine) -> {
                    assertEquals(1, foods.size());
                    assertSame(salmon, foods.get(0));
                    assertEquals(200, target);
                    assertEquals(RecipeCuisine.JAPANESE, cuisine);
                    return expected;
                });

        interactor.execute(new MealGeneratorInputData(List.of("salmon"), 200, RecipeCuisine.JAPANESE));

        assertSame(expected, presenter.result);
        assertNull(presenter.failure);
    }

    @Test
    void rejectsInvalidTargetsBeforeCallingSearch() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        MealGeneratorInteractor interactor = countingInteractor(requests);

        for (double target : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            interactor.execute(new MealGeneratorInputData(List.of("salmon"), target, RecipeCuisine.ANY));
            assertEquals(RecipeFailureReason.INVALID_TARGET, presenter.failure);
        }

        assertEquals(0, requests.get());
    }

    @Test
    void rejectsEmptyOrStaleSelectionBeforeCallingSearch() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        MealGeneratorInteractor interactor = countingInteractor(requests);

        interactor.execute(new MealGeneratorInputData(List.of(), 200, RecipeCuisine.ANY));
        assertEquals(RecipeFailureReason.INVALID_INGREDIENT_SELECTION, presenter.failure);

        interactor.execute(new MealGeneratorInputData(
                List.of("salmon", "missing-id"), 200, RecipeCuisine.ANY));
        assertEquals(RecipeFailureReason.STALE_FOOD_SELECTION, presenter.failure);
        assertEquals(0, requests.get());
    }

    @Test
    void reportsUnavailableSearchWithoutAnExceptionMessage() throws Exception {
        MealGeneratorInteractor interactor = new MealGeneratorInteractor(foodBank, presenter,
                (foods, target, cuisine) -> {
                    throw new IOException();
                });

        interactor.execute(new MealGeneratorInputData(List.of("salmon"), 200, RecipeCuisine.ANY));

        assertNull(presenter.result);
        assertEquals(RecipeFailureReason.SEARCH_FAILED, presenter.failure);
    }

    private MealGeneratorInteractor countingInteractor(AtomicInteger requests) {
        return new MealGeneratorInteractor(foodBank, presenter, (foods, target, cuisine) -> {
            requests.incrementAndGet();
            throw new AssertionError("Recipe search called before validating input");
        });
    }

    private static final class RecordingPresenter implements MealGeneratorOutputBoundary {
        private List<MealGeneratorOption> choices = List.of();
        private MealGeneratorOutputData result;
        private RecipeFailureReason failure;

        @Override
        public void prepareIngredientChoices(MealGeneratorOptionsOutputData choices) {
            this.choices = choices.getOptions();
        }

        @Override
        public void prepareRecipeView(MealGeneratorOutputData result) {
            this.result = result;
        }

        @Override
        public void prepareRecipeFailure(RecipeFailureReason reason) {
            this.failure = reason;
        }
}
