package interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import java.util.List;

/** Result of the latest Actual meal slot removal. */
public final class RemoveActualMealSlotViewModel {
    private String message = "";
    private boolean success;
    private List<SlotOption> options = List.of();

    public List<SlotOption> getOptions() {
        return options;
    }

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

    void setOptions(List<SlotOption> options) {
        this.options = List.copyOf(options);
        this.message = "";
        this.success = false;
    }

    /** Display data for the slot selection dialog. */
    public static final class SlotOption {
        private final String id;
        private final String name;

        public SlotOption(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
