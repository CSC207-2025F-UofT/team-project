package use_case.view_profile;

import java.util.Map;

/**
 * The country data the View Profile use case needs.
 */
public interface ViewProfileCountryDataAccessInterface {

    /**
     * Returns every country's name, keyed by ISO alpha-3 code.
     *
     * @return a map from ISO code (e.g. "JPN") to name (e.g. "Japan")
     */
    Map<String, String> getCountryNamesByCode();

    /**
     * Returns every country's region (continent), keyed by ISO alpha-3 code.
     *
     * @return a map from ISO code (e.g. "JPN") to region (e.g. "Asia")
     */
    Map<String, String> getRegionByCode();
}