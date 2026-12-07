package interface_adapter.actual_meal.actual_portion.add_actual_portion;

import java.util.List;

/** State used by the Add Actual Food dialog. */
public final class AddActualPortionViewModel {
    public static final class FoodOption {
        private final String id;
        private final String name;

        public FoodOption(String id, String name) {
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

    private List<FoodOption> foods = List.of();
    private String message = "";
    private boolean success;

    public List<FoodOption> getFoods() {
        return foods;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void showFoods(List<FoodOption> choices) {
        foods = List.copyOf(choices);
        message = "";
        success = false;
    }

    public void showResult(String resultMessage, boolean succeeded) {
        message = resultMessage;
        success = succeeded;
    }
}
