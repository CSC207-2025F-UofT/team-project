package interface_adapter.view_recipe_details;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.view_recipe_details.IngredientDetail;
import use_case.view_recipe_details.ViewRecipeDetailsOutputData;

class ViewRecipeDetailsPresenterTest {

    @Test
    void successCopiesEveryFieldIntoState() {
        // Arrange
        RecipeDetailsViewModel viewModel = new RecipeDetailsViewModel();
        ViewRecipeDetailsPresenter presenter = new ViewRecipeDetailsPresenter(viewModel);

        // Act
        presenter.prepareSuccessView(teriyakiOutputData(List.of(
                new IngredientDetail("Soy Sauce", "3/4 cup"))));

        // Assert: every plain field reaches the state
        RecipeDetailsState state = viewModel.getState();
        assertEquals("Teriyaki Chicken Casserole", state.getName());
        assertEquals("Chicken", state.getCategory());
        assertEquals("https://img/teriyaki.jpg", state.getImageUrl());
        assertEquals("Preheat oven to 350F.", state.getInstructions());
        assertEquals(4, state.getServings());
        assertEquals("Less salt", state.getNotes());
        assertTrue(state.isSaved());
    }

    @Test
    void successFormatsIngredientLinesAsMeasureThenName() {
        // Arrange: two rows, so order bugs show
        RecipeDetailsViewModel viewModel = new RecipeDetailsViewModel();
        ViewRecipeDetailsPresenter presenter = new ViewRecipeDetailsPresenter(viewModel);

        // Act
        presenter.prepareSuccessView(teriyakiOutputData(List.of(
                new IngredientDetail("Soy Sauce", "3/4 cup"),
                new IngredientDetail("Water", "1/2 cup"))));

        // Assert
        assertEquals(List.of("3/4 cup Soy Sauce", "1/2 cup Water"),
                viewModel.getState().getIngredientLines());
    }

    @Test
    void blankMeasureShowsNameOnly() {
        // Arrange: empty, whitespace-only and null measures
        RecipeDetailsViewModel viewModel = new RecipeDetailsViewModel();
        ViewRecipeDetailsPresenter presenter = new ViewRecipeDetailsPresenter(viewModel);

        // Act
        presenter.prepareSuccessView(teriyakiOutputData(List.of(
                new IngredientDetail("Salt", ""),
                new IngredientDetail("Pepper", "  "),
                new IngredientDetail("Water", null))));

        // Assert: no leading space on any line
        assertEquals(List.of("Salt", "Pepper", "Water"),
                viewModel.getState().getIngredientLines());
    }

    @Test
    void successClearsOldErrorAndNotifiesOnce() {
        // Arrange: an error left over from an earlier failed load
        RecipeDetailsViewModel viewModel = new RecipeDetailsViewModel();
        CountingListener listener = new CountingListener();
        viewModel.addListener(listener);
        viewModel.getState().setErrorMessage("Could not load this recipe's details.");
        ViewRecipeDetailsPresenter presenter = new ViewRecipeDetailsPresenter(viewModel);

        // Act
        presenter.prepareSuccessView(teriyakiOutputData(List.of()));

        // Assert
        assertNull(viewModel.getState().getErrorMessage());
        assertEquals(1, listener.counter);
    }

    @Test
    void failSetsErrorOnlyAndNotifiesOnce() {
        // Arrange: state already showing an earlier recipe
        RecipeDetailsViewModel viewModel = new RecipeDetailsViewModel();
        CountingListener listener = new CountingListener();
        viewModel.addListener(listener);
        viewModel.getState().setName("Earlier Recipe");
        ViewRecipeDetailsPresenter presenter = new ViewRecipeDetailsPresenter(viewModel);

        // Act
        presenter.prepareFailView("Could not load this recipe's details.");

        // Assert: error set, other fields untouched, listener fired once
        assertEquals("Could not load this recipe's details.",
                viewModel.getState().getErrorMessage());
        assertEquals("Earlier Recipe", viewModel.getState().getName());
        assertEquals(1, listener.counter);
    }

    /** Builds saved output data for the teriyaki recipe with the given rows. */
    private static ViewRecipeDetailsOutputData teriyakiOutputData(List<IngredientDetail> rows) {
        return new ViewRecipeDetailsOutputData("52772", "Teriyaki Chicken Casserole",
                "Chicken", "https://img/teriyaki.jpg", "Preheat oven to 350F.", 4,
                "Less salt", true, rows);
    }

    /** Counts how often the view model notified it. */
    private static class CountingListener implements RecipeDetailsViewModelListener {
        private int counter;

        @Override
        public void stateChanged() {
            counter++;
        }
    }
}
