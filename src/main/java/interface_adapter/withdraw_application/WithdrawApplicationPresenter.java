package interface_adapter.withdraw_application;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.track_applications.ApplicationRow;
import interface_adapter.track_applications.TrackApplicationsState;
import interface_adapter.track_applications.TrackApplicationsViewModel;
import use_case.withdraw_application.WithdrawApplicationOutputBoundary;
import use_case.withdraw_application.WithdrawApplicationOutputData;

/**
 * The Presenter for the Withdraw Application Use Case.
 * It updates the My Applications list, so the withdrawn application shows its new status straight away.
 */
public class WithdrawApplicationPresenter implements WithdrawApplicationOutputBoundary {

    static final String WITHDRAWN = "Your application for %s was withdrawn.";

    private final TrackApplicationsViewModel trackApplicationsViewModel;

    /**
     * Creates the presenter.
     * @param trackApplicationsViewModel the My Applications view model to update
     */
    public WithdrawApplicationPresenter(TrackApplicationsViewModel trackApplicationsViewModel) {
        this.trackApplicationsViewModel = trackApplicationsViewModel;
    }

    @Override
    public void prepareSuccessView(WithdrawApplicationOutputData outputData) {
        final TrackApplicationsState state = trackApplicationsViewModel.getState();
        final List<ApplicationRow> rows = new ArrayList<>();
        String petName = "this pet";
        for (ApplicationRow row : state.getRows()) {
            if (row.getApplicationId().equals(outputData.getApplicationId())) {
                rows.add(row.withStatus(outputData.getStatus()));
                petName = row.getPetName();
            } else {
                rows.add(row);
            }
        }
        state.setRows(rows);
        state.setMessage(String.format(WITHDRAWN, petName));
        trackApplicationsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final TrackApplicationsState state = trackApplicationsViewModel.getState();
        state.setMessage(errorMessage);
        trackApplicationsViewModel.notifyStateChanged();
    }
}
