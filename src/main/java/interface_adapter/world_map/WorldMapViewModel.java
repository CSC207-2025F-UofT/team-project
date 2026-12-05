package interface_adapter.world_map;

import use_case.open_world_map.CountryStampSummary;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public final class WorldMapViewModel {
    public static final String VIEW_NAME = "world map";
    private Map<String, CountryStampSummary> countries = Map.of();
    private final List<Runnable> passportListeners = new ArrayList<>();

    public void addPassportListener(Runnable listener) {
        passportListeners.add(listener);
    }

    public CountryStampSummary summaryFor(String countryCode) {
        return countries.getOrDefault(countryCode, CountryStampSummary.UNTRIED);
    }

    void setCountries(Map<String, CountryStampSummary> countries) {
        this.countries = Map.copyOf(countries);
        passportListeners.forEach(Runnable::run);
    }
}
