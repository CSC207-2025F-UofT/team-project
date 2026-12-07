package interface_adapter.daily_summary;

import use_case.daily_summary.DailySummaryOutputBoundary;
import use_case.daily_summary.DailySummaryOutputData;

import java.util.Objects;

/**
 * Presenter for the daily summary use case.
 */
public class DailySummaryPresenter
        implements DailySummaryOutputBoundary {

    private final DailySummaryViewModel viewModel;

    /**
     * Creates the daily summary presenter.
     *
     * @param viewModel the view model to update
     */
    public DailySummaryPresenter(
            DailySummaryViewModel viewModel) {

        this.viewModel = Objects.requireNonNull(viewModel);
    }

    /**
     * Updates the view model with the retrieved daily summary.
     *
     * @param outputData the daily nutritional summary
     */
    @Override
    public void prepareSuccessView(
            DailySummaryOutputData outputData) {

        viewModel.setSuccessResult(
                outputData.getDate(),
                outputData.getPlannedMeals(),
                outputData.getActualMeals(),
                outputData.getPlannedTotal(),
                outputData.getActualTotal(),
                outputData.isPlanExists()
        );
    }

    /**
     * Updates the view model with an error message.
     *
     * @param errorMessage the error message to display
     */
    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setFailureResult(errorMessage);
    }
}
