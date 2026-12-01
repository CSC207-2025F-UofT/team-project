package use_case.meal_generator.generate;

import java.util.List;

/** Carries an immutable snapshot of the sorted ingredient choices. */
public final class MealGeneratorOptionsOutputData {
    private final List<MealGeneratorOption> options;

    public MealGeneratorOptionsOutputData(List<MealGeneratorOption> options) {
        this.options = List.copyOf(options);
    }

    public List<MealGeneratorOption> getOptions() {
        return options;
    }
}
