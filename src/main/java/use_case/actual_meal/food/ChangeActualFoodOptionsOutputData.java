package use_case.actual_meal.food;

import java.util.List;

/** Consumed portions available for editing in one Actual slot. */
public final class ChangeActualFoodOptionsOutputData {
    private final List<ActualPortionOption> portions;

    public ChangeActualFoodOptionsOutputData(List<ActualPortionOption> portions) {
        this.portions = List.copyOf(portions);
    }

    public List<ActualPortionOption> getPortions() {
        return portions;
    }
}
