package use_case.open_add_stamp;

import java.util.Map;

/**
 * What the Add Stamp screen needs when it opens.
 */
public class OpenAddStampOutputData {
    private final String userId;
    private final Map<String, String> countryNamesByCode;
    private final int totalStamps;
    private final int totalCountries;

    /**
     * Creates the output data.
     *
     * @param userId the logged-in user's id
     * @param countryNamesByCode every country, ISO code to display name
     * @param totalStamps how many stamps the user's passport has
     * @param totalCountries how many different countries those stamps cover
     */
    public OpenAddStampOutputData(String userId, Map<String, String> countryNamesByCode,
                                  int totalStamps, int totalCountries) {
        this.userId = userId;
        this.countryNamesByCode = countryNamesByCode;
        this.totalStamps = totalStamps;
        this.totalCountries = totalCountries;
    }

    public String getUserId() {
        return userId;
    }

    public Map<String, String> getCountryNamesByCode() {
        return countryNamesByCode;
    }

    public int getTotalStamps() {
        return totalStamps;
    }

    public int getTotalCountries() {
        return totalCountries;
    }
}