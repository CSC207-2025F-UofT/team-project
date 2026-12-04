package interface_adapter.food_bank.import_food;

import use_case.food_bank.import_food.ExternalFoodSearchResult;
import use_case.food_bank.import_food.ImportFoodOutputBoundary;
import use_case.food_bank.import_food.ImportFoodOutputData;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Presenter for the Import Food use case.
 *
 * <p>Converts use-case output into presentation-ready
 * data and publishes the results through the
 * {@link ImportFoodViewModel}.</p>
 *
 * <p>Implements the Import Food output boundary,
 * keeping the use-case interactor independent of
 * presentation-specific implementations.</p>
 *
 * <p>This presenter does not depend on Swing,
 * external APIs, or concrete data repositories.</p>
 *
 * <p>Property change events are fired on the calling
 * thread. Swing views observing the ViewModel are
 * responsible for dispatching UI updates to the
 * Event Dispatch Thread (EDT).</p>
 */
public final class ImportFoodPresenter
        implements ImportFoodOutputBoundary {

    /** View model receiving formatted search results. */
    private final ImportFoodViewModel viewModel;

    /**
     * Constructs the Import Food presenter.
     *
     * @param viewModel view model to update
     * @throws IllegalArgumentException if the view model is null
     */
    public ImportFoodPresenter(ImportFoodViewModel viewModel) {
        if (viewModel == null) {
            throw new IllegalArgumentException(
                    "Import Food view model cannot be null.");
        }

        this.viewModel = viewModel;
    }

    /**
     * Prepares the result of a successful external
     * food search.
     *
     * <p>Converts each external food search result into
     * a presentation-specific data object containing
     * its name, identifier, and nutritional values.</p>
     *
     * <p>An empty result list represents a successful
     * search with no matching foods.</p>
     *
     * @param outputData successful search output
     */
    @Override
    public void prepareSuccessView(
            ImportFoodOutputData outputData) {

        if (outputData == null) {
            prepareFailView(
                    "The nutritional database returned invalid results.");
            return;
        }

        List<ImportFoodViewModel.FoodData> foods =
                outputData.getFoods().stream()
                        .map(this::toPresentationData)
                        .collect(Collectors.toList());

        String message;

        if (foods.isEmpty()) {
            message = "No matching foods found.";
        }
        else if (foods.size() == 1) {
            message = "1 matching food found.";
        }
        else {
            message = foods.size() + " matching foods found.";
        }

        viewModel.setSuccess(foods, message);
    }

    /**
     * Prepares the result of an unsuccessful
     * external food search.
     *
     * <p>Replaces missing or blank error messages
     * with a default message and clears previously
     * displayed search results.</p>
     *
     * @param errorMessage failure description
     */
    @Override
    public void prepareFailView(String errorMessage) {
        String message = errorMessage;

        if (message == null || message.trim().isEmpty()) {
            message = "Unable to search for foods.";
        }

        viewModel.setFailure(message);
    }

    /**
     * Converts an external search result into
     * presentation-ready food data.
     *
     * <p>All nutritional quantities retain their
     * per-100-gram representation.</p>
     *
     * @param food external food search result
     * @return presentation-specific food data
     */
    private ImportFoodViewModel.FoodData toPresentationData(
            ExternalFoodSearchResult food) {

        return new ImportFoodViewModel.FoodData(
                food.getExternalId(),
                food.getName(),
                food.getCalories(),
                food.getProtein(),
                food.getCarbs(),
                food.getFat());
    }
}