package interface_adapter.world_map;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The view model for the World Map screen: each tried country's formatted summary. */
public final class WorldMapViewModel {
    public static final String VIEW_NAME = "world map";
    private Map<String, CountrySummary> countries = Map.of();
    private final List<Runnable> passportListeners = new ArrayList<>();

    /**
     * Registers code to run when the passport data changes.
     *
     * @param listener what to run
     */
    public void addPassportListener(Runnable listener) {
        passportListeners.add(listener);
    }

    /**
     * Returns the summary for a country.
     *
     * @param countryCode the country's ISO code
     * @return its summary, or UNTRIED if it has no stamps
     */
    public CountrySummary summaryFor(String countryCode) {
        return countries.getOrDefault(countryCode, CountrySummary.UNTRIED);
    }

    void setCountries(Map<String, CountrySummary> countries) {
        this.countries = Map.copyOf(countries);
        passportListeners.forEach(Runnable::run);
    }
}
