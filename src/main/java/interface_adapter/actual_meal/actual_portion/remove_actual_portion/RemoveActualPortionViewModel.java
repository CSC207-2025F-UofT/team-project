package interface_adapter.actual_meal.actual_portion.remove_actual_portion;

import java.util.List;
import java.util.Locale;

/** Choices and result shown when removing a consumed portion. */
public final class RemoveActualPortionViewModel {
    public static final class PortionOption {
        private final String recordedMealId;
        private final int portionIndex;
        private final String label;

        public PortionOption(String recordedMealId, int portionIndex,
                             String foodName, double grams) {
            this.recordedMealId = recordedMealId;
            this.portionIndex = portionIndex;
            this.label = String.format(Locale.US, "%s — %.1f g", foodName, grams);
        }

        public String getRecordedMealId() {
            return recordedMealId;
        }

        public int getPortionIndex() {
            return portionIndex;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private List<PortionOption> options = List.of();
    private String message = "";
    private boolean success;

    public List<PortionOption> getOptions() {
        return options;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void showOptions(List<PortionOption> choices) {
        options = List.copyOf(choices);
        message = "";
        success = false;
    }

    public void showResult(String resultMessage, boolean succeeded) {
        message = resultMessage;
        success = succeeded;
    }
}
