package interface_adapter.world_map;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import java.util.Map;
import use_case.open_world_map.CountryStampSummary;
import use_case.open_world_map.OpenWorldMapOutputBoundary;

/** Presenter for the Open World Map use case. */
public final class OpenWorldMapPresenter implements OpenWorldMapOutputBoundary {
    private final WorldMapViewModel model;
    private final ViewManagerModel navigation;

    /**
     * Creates the presenter.
     *
     * @param model the World Map view model
     * @param navigation switches which screen is shown
     */
    public OpenWorldMapPresenter(WorldMapViewModel model, ViewManagerModel navigation) {
        this.model = model;
        this.navigation = navigation;
    }

    @Override
    public void openMap(Map<String, CountryStampSummary> countries) {
        model.setCountries(countries);
        show(WorldMapViewModel.VIEW_NAME);
    }

    @Override
    public void requireLogin() {
        model.setCountries(Map.of());
        show(LoginViewModel.VIEW_NAME);
    }

    private void show(String screen) {
        navigation.setState(screen);
        navigation.notifyViewChanged();
    }
}
