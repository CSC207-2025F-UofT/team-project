package data_access;

import java.util.Map;
import use_case.export_stats.ExportStatsCountryDataAccessInterface;
import use_case.open_profile.OpenProfileCountryDataAccessInterface;

/**
 * Gives the Open Profile and Export Stats use cases the country names and regions from the shared
 * country_mapping.json, by reading it through {@link CountryMapping}.
 */
public class FileCountryRegionDataAccessObject
        implements OpenProfileCountryDataAccessInterface, ExportStatsCountryDataAccessInterface {

    private final CountryMapping countryMapping;

    /**
     * Creates the data access object that looks up country names and regions.
     *
     * @param countryMapping the shared country mapping
     */
    public FileCountryRegionDataAccessObject(CountryMapping countryMapping) {
        this.countryMapping = countryMapping;
    }

    @Override
    public Map<String, String> getCountryNamesByCode() {
        return countryMapping.getCountryNamesByCode();
    }

    @Override
    public Map<String, String> getRegionByCode() {
        return countryMapping.getRegionByCode();
    }
}
