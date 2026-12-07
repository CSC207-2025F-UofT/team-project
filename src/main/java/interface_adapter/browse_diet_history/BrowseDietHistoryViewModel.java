package interface_adapter.browse_diet_history;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Stores display-ready weekly nutritional information.
 */
public final class BrowseDietHistoryViewModel {

    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private LocalDate weekStart;

    private String averagePlannedCalories = "N/A";
    private String averageActualCalories = "N/A";
    private String calorieIntakePercentage = "N/A";
    private String errorMessage = "";

    private List<DailyChartData> dailyChartData = List.of();

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public String getAveragePlannedCalories() {
        return averagePlannedCalories;
    }

    public String getAverageActualCalories() {
        return averageActualCalories;
    }

    public String getCalorieIntakePercentage() {
        return calorieIntakePercentage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public List<DailyChartData> getDailyChartData() {
        return dailyChartData;
    }

    public boolean hasError() {
        return !errorMessage.isEmpty();
    }

    /**
     * Replaces the displayed weekly information.
     */
    void setSuccessState(
            LocalDate weekStart,
            String averagePlannedCalories,
            String averageActualCalories,
            String calorieIntakePercentage,
            List<DailyChartData> dailyChartData) {

        this.weekStart = Objects.requireNonNull(weekStart);
        this.averagePlannedCalories = averagePlannedCalories;
        this.averageActualCalories = averageActualCalories;
        this.calorieIntakePercentage = calorieIntakePercentage;
        this.dailyChartData = List.copyOf(dailyChartData);
        this.errorMessage = "";

        firePropertyChanged();
    }

    /**
     * Clears stale results after an unsuccessful request.
     *
     * @param errorMessage message to display
     */
    void setErrorState(String errorMessage) {

        this.weekStart = null;
        this.errorMessage = Objects.requireNonNull(errorMessage);

        this.averagePlannedCalories = "N/A";
        this.averageActualCalories = "N/A";
        this.calorieIntakePercentage = "N/A";
        this.dailyChartData = List.of();

        firePropertyChanged();
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(listener);
    }

    private void firePropertyChanged() {

        support.firePropertyChange(
                STATE_PROPERTY, null, this);
    }

    /**
     * Supported nutritional measurements.
     */
    public enum Nutrient {

        CALORIES("Calories", "kcal"),
        PROTEIN("Protein", "g"),
        CARBS("Carbs", "g"),
        FAT("Fat", "g");

        private final String label;
        private final String unit;

        Nutrient(String label, String unit) {
            this.label = label;
            this.unit = unit;
        }

        public String getLabel() {
            return label;
        }

        public String getUnit() {
            return unit;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * Immutable nutritional values for chart rendering.
     */
    public static final class ChartNutrition {

        private final Double calories;
        private final Double protein;
        private final Double carbs;
        private final Double fat;

        public ChartNutrition(double calories, double protein, double carbs, double fat) {
            this(Double.valueOf(calories), Double.valueOf(protein), Double.valueOf(carbs), Double.valueOf(fat));
        }

        ChartNutrition(Double calories, Double protein, Double carbs, Double fat) {

            this.calories = calories;
            this.protein = protein;
            this.carbs = carbs;
            this.fat = fat;
        }

        boolean isPartial() {
            return calories == null || protein == null || carbs == null || fat == null;
        }

        public Double getValue(Nutrient nutrient) {

            switch (nutrient) {
                case CALORIES:
                    return calories;
                case PROTEIN:
                    return protein;
                case CARBS:
                    return carbs;
                case FAT:
                    return fat;
                default:
                    throw new IllegalArgumentException(
                            "Unsupported nutrient.");
            }
        }
    }

    /**
     * Chart information for one calendar date.
     *
     * Null values represent unavailable nutritional records.
     */
    public static final class DailyChartData {

        private final LocalDate date;
        private final ChartNutrition planned;
        private final ChartNutrition actual;

        public DailyChartData(
                LocalDate date,
                ChartNutrition planned,
                ChartNutrition actual) {

            this.date = Objects.requireNonNull(date);
            this.planned = planned;
            this.actual = actual;
        }

        public LocalDate getDate() {
            return date;
        }

        public Double getPlannedValue(Nutrient nutrient) {

            return planned == null
                    ? null
                    : planned.getValue(nutrient);
        }

        public Double getActualValue(Nutrient nutrient) {

            return actual == null
                    ? null
                    : actual.getValue(nutrient);
        }

        public boolean hasPartialNutrition() {
            return (planned != null && planned.isPartial()) || (actual != null && actual.isPartial());
        }

        public boolean hasPlannedData() {
            return planned != null;
        }

        public boolean hasActualData() {
            return actual != null;
        }
    }
}
