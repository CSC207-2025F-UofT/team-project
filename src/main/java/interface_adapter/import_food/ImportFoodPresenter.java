package interface_adapter.import_food;

import use_case.import_food.ExternalFoodSearchResult;
import use_case.import_food.ImportFoodOutputBoundary;
import use_case.import_food.ImportFoodOutputData;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Presenter for the Import Food use case.
 *
 * <p>Converts external food search results into
 * presentation-ready data and updates the
 * {@link ImportFoodViewModel}.</p>
 *
 * <p>Implements the Import Food output boundary, keeping
 * the interactor independent of Swing components and
 * presentation-specific data structures.</p>
 *
 * <p>All ViewModel updates are dispatched to Swing's
 * Event Dispatch Thread (EDT). This ensures that Swing
 * views observing the ViewModel receive property change
 * events on the correct thread.</p>
 *
 * <p>The presenter does not communicate with external
 * APIs or modify foods in the local repository.</p>
 */
public class ImportFoodPresenter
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
     * Prepares a successful external food search result.
     *
     * <p>Converts each external food into a presentation
     * data object containing its identifier, name, and
     * nutritional values per 100 grams.</p>
     *
     * <p>A successful search with no matches produces an
     * empty list and an appropriate status message.</p>
     *
     * @param outputData matching external foods
     */
    @Override
    public void prepareSuccessView(ImportFoodOutputData outputData) {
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

        updateOnEventDispatchThread(
                () -> viewModel.setSuccess(foods, message));
    }

    /**
     * Prepares an unsuccessful external food search result.
     *
     * <p>Clears previous search results and publishes
     * the error message through the ViewModel.</p>
     *
     * @param errorMessage description of the failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        String message = errorMessage;

        if (message == null || message.trim().isEmpty()) {
            message = "Unable to search for foods.";
        }

        final String finalMessage = message;

        updateOnEventDispatchThread(
                () -> viewModel.setFailure(finalMessage));
    }

    /**
     * Converts one external food result into a
     * presentation-specific data object.
     *
     * <p>This conversion prevents external API response
     * structures from being exposed directly to Swing
     * components.</p>
     *
     * @param food result returned by the external data access layer
     * @return presentation-ready food data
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

    /**
     * Executes a ViewModel update on Swing's Event
     * Dispatch Thread.
     *
     * <p>If this method is already running on the EDT,
     * the update is executed immediately. Otherwise,
     * the update is scheduled using
     * {@link SwingUtilities#invokeLater(Runnable)}.</p>
     *
     * @param action ViewModel update to execute
     */
    private void updateOnEventDispatchThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        }
        else {
            SwingUtilities.invokeLater(action);
        }
    }
}