package interface_adapter.actual_meal;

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