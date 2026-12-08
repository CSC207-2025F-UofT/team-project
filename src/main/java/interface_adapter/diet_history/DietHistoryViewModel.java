package interface_adapter.diet_history;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Stores display-ready weekly nutritional information.
 */
public final class DietHistoryViewModel {

    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private LocalDate weekStart;

    private String averagePlannedCalories = "N/A";
    private String averageActualCalories = "N/A";
    private String calorieIntakePercentage = "N/A";
    private String errorMessage = "";

    private List<DailyChartData> dailyChartData = List.of();

    /**
     * Returns the week start.
     *
     * @return the week start
     */
    public LocalDate getWeekStart() {
        return weekStart;
    }

    /**
     * Returns the average planned calories.
     *
     * @return the average planned calories
     */
    public String getAveragePlannedCalories() {
        return averagePlannedCalories;
    }

    /**
     * Returns the average actual calories.
     *
     * @return the average actual calories
     */
    public String getAverageActualCalories() {
        return averageActualCalories;
    }

    /**
     * Returns the calorie intake percentage.
     *
     * @return the calorie intake percentage
     */
    public String getCalorieIntakePercentage() {
        return calorieIntakePercentage;
    }

    /**
     * Returns the error message.
     *
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Returns the daily chart data.
     *
     * @return the daily chart data
     */
    public List<DailyChartData> getDailyChartData() {
        return dailyChartData;
    }

    /**
     * Checks whether error is available.
     *
     * @return whether the condition is satisfied
     */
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

    /**
     * Registers a listener for display state changes.
     *
     * @param listener the property change listener
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a registered display state listener.
     *
     * @param listener the property change listener
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(listener);
    }

    /**
     * Notifies listeners that the display state has changed.
     */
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

        /**
         * Returns the label.
         *
         * @return the label
         */
        public String getLabel() {
            return label;
        }

        /**
         * Returns the unit.
         *
         * @return the unit
         */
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

        /**
         * Checks whether any nutritional value is unavailable.
         *
         * @return whether the condition is satisfied
         */
        boolean isPartial() {
            return calories == null || protein == null || carbs == null || fat == null;
        }

        /**
         * Returns the selected value.
         *
         * @param nutrient the selected nutritional measurement
         * @return the value
         */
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

        /**
         * Returns the date.
         *
         * @return the date
         */
        public LocalDate getDate() {
            return date;
        }

        /**
         * Returns the planned value.
         *
         * @param nutrient the selected nutritional measurement
         * @return the planned value
         */
        public Double getPlannedValue(Nutrient nutrient) {

            return planned == null
                    ? null
                    : planned.getValue(nutrient);
        }

        /**
         * Returns the actual value.
         *
         * @param nutrient the selected nutritional measurement
         * @return the actual value
         */
        public Double getActualValue(Nutrient nutrient) {

            return actual == null
                    ? null
                    : actual.getValue(nutrient);
        }

        /**
         * Checks whether either nutritional record contains incomplete values.
         *
         * @return whether the condition is satisfied
         */
        public boolean hasPartialNutrition() {
            return (planned != null && planned.isPartial()) || (actual != null && actual.isPartial());
        }

        /**
         * Checks whether planned data is available.
         *
         * @return whether the condition is satisfied
         */
        public boolean hasPlannedData() {
            return planned != null;
        }

        /**
         * Checks whether actual data is available.
         *
         * @return whether the condition is satisfied
         */
        public boolean hasActualData() {
            return actual != null;
        }
    }
}
