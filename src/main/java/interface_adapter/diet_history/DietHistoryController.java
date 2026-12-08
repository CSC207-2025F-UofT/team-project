package interface_adapter.diet_history;

import use_case.diet_history.DietHistoryInputBoundary;
import use_case.diet_history.DietHistoryInputData;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Converts week selection actions into use-case requests.
 */
public final class DietHistoryController {

    private final DietHistoryInputBoundary interactor;

    /**
     * Creates a new diet history controller instance.
     *
     * @param interactor the input boundary for the use case
     */
    public DietHistoryController(
            DietHistoryInputBoundary interactor) {

        this.interactor = Objects.requireNonNull(interactor);
    }

    /**
     * Requests nutritional history for the selected week.
     *
     * @param weekStart Sunday of the selected week
     */
    public void execute(LocalDate weekStart) {

        interactor.execute(
                new DietHistoryInputData(weekStart));
    }
}
