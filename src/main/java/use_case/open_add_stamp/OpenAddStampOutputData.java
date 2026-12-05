package use_case.open_add_stamp;

import java.util.Map;

/** What the Add Stamp screen needs when it opens. */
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
    public OpenAddStampOutputData(
            String userId,
            Map<String, String> countryNamesByCode,
            int totalStamps,
            int totalCountries) {
        this.userId = userId;
        this.countryNamesByCode = countryNamesByCode;
        this.totalStamps = totalStamps;
        this.totalCountries = totalCountries;
    }

    /**
     * Returns the logged-in user's id.
     *
     * @return the logged-in user's id
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Returns every country the user can pick.
     *
     * @return every country, ISO code to display name
     */
    public Map<String, String> getCountryNamesByCode() {
        return countryNamesByCode;
    }

    /**
     * Returns how many stamps the user's passport has.
     *
     * @return how many stamps the user's passport has
     */
    public int getTotalStamps() {
        return totalStamps;
    }

    /**
     * Returns how many different countries the user's stamps cover.
     *
     * @return how many different countries the user's stamps cover
     */
    public int getTotalCountries() {
        return totalCountries;
    }
}
