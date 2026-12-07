package interface_adapter.planned_meal.planned_meal_slot;

/** Result of the last meal-slot editing request. */
public final class PlannedMealSlotViewModel {
    private String message = "";
    private boolean success;

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

    void update(String message, boolean success) {
        this.message = message;
        this.success = success;
    }
}
