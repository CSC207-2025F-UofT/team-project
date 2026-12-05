package interface_adapter.world_map;

import use_case.open_world_map.CountryStampSummary;

import java.util.Map;

public final class WorldMapViewModel {
    public static final String VIEW_NAME = "world map";
    private Map<String, CountryStampSummary> countries = Map.of();

    public CountryStampSummary summaryFor(String countryCode) {
        return countries.getOrDefault(countryCode, CountryStampSummary.UNTRIED);
    }

    void setCountries(Map<String, CountryStampSummary> countries) {
        this.countries = Map.copyOf(countries);
    }
}
