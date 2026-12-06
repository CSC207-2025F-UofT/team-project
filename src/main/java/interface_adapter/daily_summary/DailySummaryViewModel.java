package interface_adapter.daily_summary;

import entity.NutritionTotals;
import use_case.daily_summary.MealSummaryData;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.util.List;

/**
 * Stores the display state for the daily summary view.
 */
public class DailySummaryViewModel {

    public static final String DAILY_SUMMARY_PROPERTY =
            "dailySummary";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private LocalDate date = LocalDate.now();

    private List<MealSummaryData> plannedMeals = List.of();
    private List<MealSummaryData> actualMeals = List.of();

    private NutritionTotals plannedTotal =
            new NutritionTotals(0, 0, 0, 0);

    private NutritionTotals actualTotal =
            new NutritionTotals(0, 0, 0, 0);

    private String errorMessage = "";
    private boolean planExists;

    public boolean isPlanExists() {
        return planExists;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<MealSummaryData> getPlannedMeals() {
        return plannedMeals;
    }

    public List<MealSummaryData> getActualMeals() {
        return actualMeals;
    }

    public NutritionTotals getPlannedTotal() {
        return plannedTotal;
    }

    public NutritionTotals getActualTotal() {
        return actualTotal;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Updates the view model with the daily summary result
     * and notifies registered listeners.
     *
     * @param date the selected date
     * @param plannedMeals the planned meal slots
     * @param actualMeals the actual meal slots
     * @param plannedTotal the total planned daily nutrition
     * @param actualTotal the total recorded daily nutrition
     */
    public void setSuccessResult(
            LocalDate date,
            List<MealSummaryData> plannedMeals,
            List<MealSummaryData> actualMeals,
            NutritionTotals plannedTotal,
            NutritionTotals actualTotal,
            boolean planExists) {

        this.date = date;
        this.plannedMeals = List.copyOf(plannedMeals);
        this.actualMeals = List.copyOf(actualMeals);
        this.plannedTotal = plannedTotal;
        this.actualTotal = actualTotal;
        this.planExists = planExists;
        this.errorMessage = "";

        support.firePropertyChange(
                DAILY_SUMMARY_PROPERTY, null, this);
    }

    /**
     * Stores an error message while preserving the last
     * successfully retrieved summary.
     *
     * @param errorMessage the error message to display
     */
    public void setFailureResult(String errorMessage) {
        this.errorMessage = errorMessage;

        support.firePropertyChange(
                DAILY_SUMMARY_PROPERTY, null, this);
    }

    /**
     * Registers a listener for view model updates.
     *
     * @param listener the listener to register
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a registered listener.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
