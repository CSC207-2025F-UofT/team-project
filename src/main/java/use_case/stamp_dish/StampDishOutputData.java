package use_case.stamp_dish;

/** The result of a saved stamp, passed from the interactor to the presenter. */
public class StampDishOutputData {
    private final String dishName;
    private final String country;
    private final boolean newCountry;
    private final int totalStamps;
    private final int totalCountries;

    /**
     * Creates the output data.
     *
     * @param dishName the stamped dish's name
     * @param country the country's display name
     * @param newCountry true if this is the user's first stamp from that country
     * @param totalStamps how many stamps the passport has now
     * @param totalCountries how many different countries those stamps cover now
     */
    public StampDishOutputData(
            String dishName,
            String country,
            boolean newCountry,
            int totalStamps,
            int totalCountries) {
        this.dishName = dishName;
        this.country = country;
        this.newCountry = newCountry;
        this.totalStamps = totalStamps;
        this.totalCountries = totalCountries;
    }

    /**
     * Returns the stamped dish's name.
     *
     * @return the stamped dish's name
     */
    public String getDishName() {
        return dishName;
    }

    /**
     * Returns the country's display name.
     *
     * @return the country's display name, e.g. "Thailand"
     */
    public String getCountry() {
        return country;
    }

    /**
     * Returns whether this is the user's first stamp from that country.
     *
     * @return true if this is the user's first stamp from that country
     */
    public boolean isNewCountry() {
        return newCountry;
    }

    /**
     * Returns how many stamps the passport has now.
     *
     * @return how many stamps the passport has now
     */
    public int getTotalStamps() {
        return totalStamps;
    }

    /**
     * Returns how many different countries the stamps cover now.
     *
     * @return how many different countries the stamps cover now
     */
    public int getTotalCountries() {
        return totalCountries;
    }
}
