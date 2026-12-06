package use_case.export_stats;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * The numbers drawn on the stats card. The Export Stats use case fills this in, so the image
 * exporter only needs to know about Export Stats, not about the Profile screen.
 */
public class StatsCardData {

    private final String username;
    private final int countriesTried;
    private final int totalCountries;
    private final int totalStamps;
    private final Map<String, Integer> triedByRegion;
    private final Map<String, Integer> totalByRegion;
    private final Map<String, Double> topRatedCountries;
    private final Map<YearMonth, Integer> stampsByMonth;
    private final String latestNewCountry;
    private final String latestNewCountryDish;

    /**
     * Creates the data for one stats card.
     *
     * @param username the user's username
     * @param countriesTried how many different countries the user has stamped
     * @param totalCountries how many countries there are
     * @param totalStamps how many dish stamps the user has
     * @param triedByRegion countries tried per region, e.g. "Asia" to 3
     * @param totalByRegion countries per region, e.g. "Asia" to 49
     * @param topRatedCountries every tried country's name with its average rating, best first
     * @param stampsByMonth stamps per month, oldest month first
     * @param latestNewCountry the most recently tried new country, or null if none
     * @param latestNewCountryDish the first dish stamped from that country, or null if none
     */
    public StatsCardData(
            String username,
            int countriesTried,
            int totalCountries,
            int totalStamps,
            Map<String, Integer> triedByRegion,
            Map<String, Integer> totalByRegion,
            Map<String, Double> topRatedCountries,
            Map<YearMonth, Integer> stampsByMonth,
            String latestNewCountry,
            String latestNewCountryDish) {
        this.username = username;
        this.countriesTried = countriesTried;
        this.totalCountries = totalCountries;
        this.totalStamps = totalStamps;
        this.triedByRegion = triedByRegion;
        this.totalByRegion = totalByRegion;
        this.topRatedCountries = topRatedCountries;
        this.stampsByMonth = stampsByMonth;
        this.latestNewCountry = latestNewCountry;
        this.latestNewCountryDish = latestNewCountryDish;
    }

    /**
     * Returns the user's username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns how many different countries the user has stamped.
     *
     * @return the number of countries tried
     */
    public int getCountriesTried() {
        return countriesTried;
    }

    /**
     * Returns how many countries there are.
     *
     * @return the total number of countries
     */
    public int getTotalCountries() {
        return totalCountries;
    }

    /**
     * Returns how many dish stamps the user has.
     *
     * @return the number of stamps
     */
    public int getTotalStamps() {
        return totalStamps;
    }

    /**
     * Returns the countries tried per region.
     *
     * @return each region with how many of its countries were tried
     */
    public Map<String, Integer> getTriedByRegion() {
        return triedByRegion;
    }

    /**
     * Returns the number of countries per region.
     *
     * @return each region with how many countries it has
     */
    public Map<String, Integer> getTotalByRegion() {
        return totalByRegion;
    }

    /**
     * Returns every tried country with its average rating.
     *
     * @return country names with their average rating, best first
     */
    public Map<String, Double> getTopRatedCountries() {
        return topRatedCountries;
    }

    /**
     * Returns the number of stamps per month.
     *
     * @return each month with its stamp count, oldest first
     */
    public Map<YearMonth, Integer> getStampsByMonth() {
        return stampsByMonth;
    }

    /**
     * Returns the most recently tried new country.
     *
     * @return the country's name, or null if none
     */
    public String getLatestNewCountry() {
        return latestNewCountry;
    }

    /**
     * Returns the first dish stamped from the latest new country.
     *
     * @return the dish's name, or null if none
     */
    public String getLatestNewCountryDish() {
        return latestNewCountryDish;
    }
}
