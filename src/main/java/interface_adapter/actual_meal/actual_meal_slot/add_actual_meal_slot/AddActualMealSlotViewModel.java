package interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot;

/** Stores the latest success message or error from creating an Actual slot. */
public final class AddActualMealSlotViewModel {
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
