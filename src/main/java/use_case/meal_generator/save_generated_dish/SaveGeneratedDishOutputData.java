package use_case.meal_generator.save_generated_dish;

import java.time.LocalDate;
import java.util.List;

/** Carries results for the generated dish's meal-plan destination and save operation. */
public final class SaveGeneratedDishOutputData {
    private SaveGeneratedDishOutputData() {
    }

    public static final class MealSlotOption {
        public final String id;
        public final String name;

        public MealSlotOption(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static final class MealSlotChoices {
        public final LocalDate date;
        public final List<MealSlotOption> options;
        public final String message;

        public MealSlotChoices(LocalDate date, List<MealSlotOption> options, String message) {
            this.date = date;
            this.options = List.copyOf(options);
            this.message = message;
        }
    }

    public static final class SaveResult {
        public final boolean success;
        public final String message;

        public SaveResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}
