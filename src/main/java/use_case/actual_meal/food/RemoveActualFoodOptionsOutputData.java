package use_case.actual_meal.food;

import java.util.List;

/** Available consumed portions in one Actual meal slot. */
public final class RemoveActualFoodOptionsOutputData {
    private final List<ActualPortionOption> portions;

    public RemoveActualFoodOptionsOutputData(List<ActualPortionOption> portions) {
        this.portions = List.copyOf(portions);
    }

    public List<ActualPortionOption> getPortions() {
        return portions;
    }
}
