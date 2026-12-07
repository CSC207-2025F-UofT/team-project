package use_case.actual_meal.actual_portion.remove_actual_portion;

import use_case.actual_meal.ActualPortionOption;

import java.util.List;

/** Available consumed portions in one Actual meal slot. */
public final class RemoveActualPortionOptionsOutputData {
    private final List<ActualPortionOption> portions;

    public RemoveActualPortionOptionsOutputData(List<ActualPortionOption> portions) {
        this.portions = List.copyOf(portions);
    }

    public List<ActualPortionOption> getPortions() {
        return portions;
    }
}
