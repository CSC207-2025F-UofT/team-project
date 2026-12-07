package use_case.actual_meal.actual_portion.change_actual_portion;

import use_case.actual_meal.ActualPortionOption;

import java.util.List;

/** Consumed portions available for editing in one Actual slot. */
public final class ChangeActualPortionOptionsOutputData {
    private final List<ActualPortionOption> portions;

    public ChangeActualPortionOptionsOutputData(List<ActualPortionOption> portions) {
        this.portions = List.copyOf(portions);
    }

    public List<ActualPortionOption> getPortions() {
        return portions;
    }
}
