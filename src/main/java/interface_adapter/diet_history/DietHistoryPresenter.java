package interface_adapter.diet_history;

import entity.NutritionTotals;
import use_case.diet_history.DietHistoryOutputBoundary;
import use_case.diet_history.DietHistoryOutputData;
import use_case.diet_history.DailyNutritionHistoryData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Converts weekly diet history results into display-ready data.
 */
public final class DietHistoryPresenter
        implements DietHistoryOutputBoundary {

    private final DietHistoryViewModel viewModel;

    /**
     * Creates a new diet history presenter instance.
     *
     * @param viewModel the view model containing display state
     */
    public DietHistoryPresenter(
            DietHistoryViewModel viewModel) {

        this.viewModel = Objects.requireNonNull(viewModel);
    }

    /**
     * Publishes the successful use case result.
     *
     * @param outputData the use case result
     */
    @Override
    public void prepareSuccessView(
            DietHistoryOutputData outputData) {

        List<DietHistoryViewModel.DailyChartData> chartData =
                new ArrayList<>();

        for (DailyNutritionHistoryData record :
                outputData.getDailyRecords()) {

            chartData.add(
                    new DietHistoryViewModel.DailyChartData(
                            record.getDate(),
                            toChartNutrition(
                                    record.getPlannedNutrition()),
                            toChartNutrition(
                                    record.getActualNutrition())));
        }

        viewModel.setSuccessState(
                outputData.getWeekStart(),
                formatCalories(
                        outputData.getAveragePlannedCalories()),
                formatCalories(
                        outputData.getAverageActualCalories()),
                formatPercentage(
                        outputData.getCalorieIntakePercentage()),
                chartData);
    }

    /**
     * Publishes an error message for an unsuccessful request.
     *
     * @param errorMessage the error message to display
     */
    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setErrorState(errorMessage);
    }

    /**
     * Converts nutritional totals into chart-compatible values.
     *
     * @param nutrition the nutritional values
     * @return the resulting diet history view model.chart nutrition
     */
    private DietHistoryViewModel.ChartNutrition
            toChartNutrition(NutritionTotals nutrition) {

        if (nutrition == null) {
            return null;
        }

        return new DietHistoryViewModel.ChartNutrition(
                nutrition.isKnown(NutritionTotals.MISSING_CALORIES) ? nutrition.getCalories() : null,
                nutrition.isKnown(NutritionTotals.MISSING_PROTEIN) ? nutrition.getProtein() : null,
                nutrition.isKnown(NutritionTotals.MISSING_CARBS) ? nutrition.getCarbs() : null,
                nutrition.isKnown(NutritionTotals.MISSING_FAT) ? nutrition.getFat() : null);
    }

    /**
     * Formats a calorie value for display.
     *
     * @param calories the calorie value in kilocalories
     * @return the resulting string
     */
    private String formatCalories(Double calories) {

        if (calories == null || !Double.isFinite(calories)) {
            return "N/A";
        }

        return String.format(
                Locale.US, "%,.0f", calories);
    }

    /**
     * Formats a percentage for display.
     *
     * @param percentage the percentage
     * @return the resulting string
     */
    private String formatPercentage(Double percentage) {

        if (percentage == null || !Double.isFinite(percentage)) {
            return "N/A";
        }

        return String.format(
                Locale.US, "%.1f%%", percentage);
    }
}
