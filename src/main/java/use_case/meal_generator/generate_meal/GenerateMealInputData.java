package use_case.meal_generator.generate_meal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Carries the selected food IDs and calorie target for one request. */
public final class GenerateMealInputData {
    private final List<String> foodIds;
    private final double targetCalories;

    public GenerateMealInputData(List<String> foodIds, double targetCalories) {
        this.foodIds = foodIds == null ? null
                : Collections.unmodifiableList(new ArrayList<>(foodIds));
        this.targetCalories = targetCalories;
    }

    public List<String> getFoodIds() {
        return foodIds;
    }

    public double getTargetCalories() {
        return targetCalories;
    }
}
