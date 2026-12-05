package interface_adapter.world_map;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import use_case.open_world_map.CountryStampSummary;
import use_case.open_world_map.OpenWorldMapOutputBoundary;

/** Presenter for the Open World Map use case: formats each country's stamps for the map. */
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
        Map<String, CountrySummary> shown = new HashMap<>();
        countries.forEach((code, summary) -> shown.put(code, toView(summary)));
        model.setCountries(shown);
        show(WorldMapViewModel.VIEW_NAME);
    }

    @Override
    public void requireLogin() {
        model.setCountries(Map.of());
        show(LoginViewModel.VIEW_NAME);
    }

    /**
     * Formats one country's summary as text for the view, so the view never sees a use-case class.
     */
    private static CountrySummary toView(CountryStampSummary summary) {
        if (summary.stamps.isEmpty()) {
            return CountrySummary.UNTRIED;
        }
        List<CountrySummary.StampLine> lines =
                summary.stamps.stream()
                        .map(
                                stamp -> {
                                    String place = stamp.placeType.name();
                                    return new CountrySummary.StampLine(
                                            stamp.dish.name,
                                            stamp.date.toString(),
                                            stamp.rating + "/5",
                                            place.charAt(0)
                                                    + place.substring(1).toLowerCase(Locale.ROOT),
                                            stamp.restaurantName == null
                                                    ? ""
                                                    : stamp.restaurantName,
                                            stamp.notes == null ? "" : stamp.notes);
                                })
                        .collect(Collectors.toList());
        return new CountrySummary(
                lines,
                String.format(Locale.ROOT, "%.2f / 5", summary.averageRating.orElseThrow()),
                summary.firstTriedDate.orElseThrow().toString(),
                summary.lastTriedDate.orElseThrow().toString());
    }

    private void show(String screen) {
        navigation.setState(screen);
        navigation.notifyViewChanged();
    }
}
