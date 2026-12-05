package interface_adapter.world_map;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import use_case.open_world_map.CountryStampSummary;

/** The view model for the World Map screen: each tried country's stamp summary. */
public final class WorldMapViewModel {
    public static final String VIEW_NAME = "world map";
    private Map<String, CountryStampSummary> countries = Map.of();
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
     * Returns the stamp summary for a country.
     *
     * @param countryCode the country's ISO code
     * @return its summary, or UNTRIED if it has no stamps
     */
    public CountryStampSummary summaryFor(String countryCode) {
        return countries.getOrDefault(countryCode, CountryStampSummary.UNTRIED);
    }

    void setCountries(Map<String, CountryStampSummary> countries) {
        this.countries = Map.copyOf(countries);
        passportListeners.forEach(Runnable::run);
    }
}
