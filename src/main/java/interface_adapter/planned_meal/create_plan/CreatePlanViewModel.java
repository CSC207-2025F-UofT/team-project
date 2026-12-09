package interface_adapter.planned_meal.create_plan;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;

/** Holds the result of creating a plan and notifies its Swing listeners. */
public class CreatePlanViewModel {

    private String planId;
    private LocalDate date;
    private String errorMessage = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public String getPlanId() {
        return planId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    /** Replaces the current result and announces it to registered listeners. */
    public void update(String planId, LocalDate date, String errorMessage) {
        this.planId = planId;
        this.date = date;
        this.errorMessage = errorMessage;

        support.firePropertyChange("createPlan", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
