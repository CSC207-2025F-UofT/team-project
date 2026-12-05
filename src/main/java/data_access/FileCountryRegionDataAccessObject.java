package data_access;

import use_case.view_profile.ViewProfileCountryDataAccessInterface;

import java.util.Map;

/**
 * Gives the View Profile use case the country names and regions from the shared
 * country_mapping.json, by reading it through {@link CountryMapping}.
 */
public class FileCountryRegionDataAccessObject implements ViewProfileCountryDataAccessInterface {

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