package interface_adapter.browse_diet_history;

import use_case.browse_diet_history.BrowseDietHistoryInputBoundary;
import use_case.browse_diet_history.BrowseDietHistoryInputData;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Converts week selection actions into use-case requests.
 */
public final class BrowseDietHistoryController {

    private final BrowseDietHistoryInputBoundary interactor;

    public BrowseDietHistoryController(
            BrowseDietHistoryInputBoundary interactor) {

        this.interactor = Objects.requireNonNull(interactor);
    }

    /**
     * Requests nutritional history for the selected week.
     *
     * @param weekStart Sunday of the selected week
     */
    public void execute(LocalDate weekStart) {

        interactor.execute(
                new BrowseDietHistoryInputData(weekStart));
    }
}
