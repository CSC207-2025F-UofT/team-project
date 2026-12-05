package interface_adapter.world_map;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WorldMapViewModel {
    public static final String VIEW_NAME = "world map";
    private Map<String, CountrySummary> countries = Map.of();
    private final List<Runnable> passportListeners = new ArrayList<>();

    public void addPassportListener(Runnable listener) {
        passportListeners.add(listener);
    }

    public CountrySummary summaryFor(String countryCode) {
        return countries.getOrDefault(countryCode, CountrySummary.UNTRIED);
    }

    void setCountries(Map<String, CountrySummary> countries) {
        this.countries = Map.copyOf(countries);
        passportListeners.forEach(Runnable::run);
    }
}
