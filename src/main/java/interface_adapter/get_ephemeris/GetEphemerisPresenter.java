package interface_adapter.get_ephemeris;

import use_case.get_ephemeris.GetEphemerisOutputBoundary;
import use_case.get_ephemeris.GetEphemerisOutputData;

/**
 * The Presenter for the Get Ephemeris Use Case.
 */
public class GetEphemerisPresenter implements GetEphemerisOutputBoundary {

    private final GetEphemerisViewModel ephemerisViewModel;

    public GetEphemerisPresenter(GetEphemerisViewModel ephemerisViewModel) {
        this.ephemerisViewModel = ephemerisViewModel;
    }

    @Override
    public void prepareSuccessView(GetEphemerisOutputData response) {
        final GetEphemerisState state = ephemerisViewModel.getState();

        state.setEphemerisData(response.getEphemerisData());
        state.setEphemerisError(null);

        ephemerisViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final GetEphemerisState state = ephemerisViewModel.getState();

        state.setEphemerisError(error);
        state.setEphemerisData(java.util.List.of());

        ephemerisViewModel.notifyStateChanged();
    }
}
