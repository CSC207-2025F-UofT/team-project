package interface_adapter.browse_diet_history;

import entity.NutritionTotals;
import use_case.browse_diet_history.BrowseDietHistoryOutputBoundary;
import use_case.browse_diet_history.BrowseDietHistoryOutputData;
import use_case.browse_diet_history.DailyNutritionHistoryData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Converts weekly diet history results into display-ready data.
 */
public final class BrowseDietHistoryPresenter
        implements BrowseDietHistoryOutputBoundary {

    private final BrowseDietHistoryViewModel viewModel;

    public BrowseDietHistoryPresenter(
            BrowseDietHistoryViewModel viewModel) {

        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(
            BrowseDietHistoryOutputData outputData) {

        List<BrowseDietHistoryViewModel.DailyChartData> chartData =
                new ArrayList<>();

        for (DailyNutritionHistoryData record :
                outputData.getDailyRecords()) {

            chartData.add(
                    new BrowseDietHistoryViewModel.DailyChartData(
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

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setErrorState(errorMessage);
    }

    private BrowseDietHistoryViewModel.ChartNutrition
            toChartNutrition(NutritionTotals nutrition) {

        if (nutrition == null) {
            return null;
        }

        return new BrowseDietHistoryViewModel.ChartNutrition(
                nutrition.isKnown(NutritionTotals.MISSING_CALORIES) ? nutrition.getCalories() : null,
                nutrition.isKnown(NutritionTotals.MISSING_PROTEIN) ? nutrition.getProtein() : null,
                nutrition.isKnown(NutritionTotals.MISSING_CARBS) ? nutrition.getCarbs() : null,
                nutrition.isKnown(NutritionTotals.MISSING_FAT) ? nutrition.getFat() : null);
    }

    private String formatCalories(Double calories) {

        if (calories == null || !Double.isFinite(calories)) {
            return "N/A";
        }

        return String.format(
                Locale.US, "%,.0f", calories);
    }

    private String formatPercentage(Double percentage) {

        if (percentage == null || !Double.isFinite(percentage)) {
            return "N/A";
        }

        return String.format(
                Locale.US, "%.1f%%", percentage);
    }
}
