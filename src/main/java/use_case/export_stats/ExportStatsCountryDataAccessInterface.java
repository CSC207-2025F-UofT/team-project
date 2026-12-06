package use_case.export_stats;

import java.util.Map;

/** The country data the Export Stats use case needs. */
public interface ExportStatsCountryDataAccessInterface {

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
