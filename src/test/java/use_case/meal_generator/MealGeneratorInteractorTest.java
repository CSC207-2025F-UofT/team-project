package use_case.meal_generator;

import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealGeneratorInteractorTest {
    private final FoodItem salmon = new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final MealGeneratorFoodDataAccessInterface foodBank = new MealGeneratorFoodDataAccessInterface() {
        @Override
        public List<FoodItem> getAllFoods() {
            return List.of(salmon);
        }

        @Override
        public FoodItem getFoodById(String foodId) {
            return salmon.getId().equals(foodId) ? salmon : null;
        }
    };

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
            assertTrue(presenter.failure.contains("positive, finite calorie target"));
        }

        assertEquals(0, requests.get());
    }

    @Test
    void rejectsEmptyOrStaleSelectionBeforeCallingSearch() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        MealGeneratorInteractor interactor = countingInteractor(requests);

        interactor.execute(new MealGeneratorInputData(List.of(), 200, RecipeCuisine.ANY));
        assertTrue(presenter.failure.contains("Select at least one valid ingredient"));

        interactor.execute(new MealGeneratorInputData(
                List.of("salmon", "missing-id"), 200, RecipeCuisine.ANY));
        assertTrue(presenter.failure.contains("no longer in your Food Bank"));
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
        assertEquals("Recipe search is temporarily unavailable.", presenter.failure);
    }

    private MealGeneratorInteractor countingInteractor(AtomicInteger requests) {
        return new MealGeneratorInteractor(foodBank, presenter, (foods, target, cuisine) -> {
            requests.incrementAndGet();
            throw new AssertionError("Recipe search called before validating input");
        });
    }

    private static final class RecordingPresenter implements MealGeneratorOutputBoundary {
        private MealGeneratorOutputData result;
        private String failure;

        @Override
        public void prepareIngredientChoices(List<FoodItem> foods) {
        }

        @Override
        public void prepareRecipeView(MealGeneratorOutputData result) {
            this.result = result;
        }

        @Override
        public void prepareRecipeFailure(String message) {
            failure = message;
        }
    }
}
