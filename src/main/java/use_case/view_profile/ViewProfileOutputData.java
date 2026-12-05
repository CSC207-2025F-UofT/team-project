package use_case.view_profile;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * The output data for the View Profile use case: the user's passport stats.
 */
public class ViewProfileOutputData {

    private final String username;
    private final int countriesTried;
    private final int totalCountries;
    private final Map<String, Integer> triedByRegion;
    private final Map<String, Integer> totalByRegion;
    private final Map<YearMonth, Integer> stampsByMonth;
    private final Map<String, Double> topRatedCountries;
    private final Map<String, List<String>> dishesByCountry;
    private final int totalStamps;
    private final String latestNewCountry;
    private final String latestNewCountryDish;
    private final Map<String, List<StampSummary>> stampsByCountry;

    /**
     * Makes the stats without the stats card extras: the stamp total is worked out from
     * stampsByMonth, there is no latest new country, and there are no stamp details.
     *
     * @param username the user's username
     * @param countriesTried how many different countries the user has stamped
     * @param totalCountries how many countries there are
     * @param triedByRegion countries tried per region, e.g. "Asia" to 3
     * @param totalByRegion countries per region, e.g. "Asia" to 49
     * @param stampsByMonth stamps per month, oldest month first
     * @param topRatedCountries every tried country's name with its average rating, best first
     * @param dishesByCountry each tried country's name with the dishes stamped there, A to Z
     */
    public ViewProfileOutputData(String username, int countriesTried, int totalCountries,
                                 Map<String, Integer> triedByRegion,
                                 Map<String, Integer> totalByRegion,
                                 Map<YearMonth, Integer> stampsByMonth,
                                 Map<String, Double> topRatedCountries,
                                 Map<String, List<String>> dishesByCountry) {
        this(username, countriesTried, totalCountries, triedByRegion, totalByRegion, stampsByMonth,
                topRatedCountries, dishesByCountry,
                stampsByMonth.values().stream().mapToInt(Integer::intValue).sum(),
                null, null, Map.of());
    }

    /**
     * Creates the profile stats with every field given.
     *
     * @param username the user's username
     * @param countriesTried how many different countries the user has stamped
     * @param totalCountries how many countries there are
     * @param triedByRegion countries tried per region, e.g. "Asia" to 3
     * @param totalByRegion countries per region, e.g. "Asia" to 49
     * @param stampsByMonth stamps per month, oldest month first
     * @param topRatedCountries every tried country's name with its average rating, best first
     * @param dishesByCountry each tried country's name with the dishes stamped there, A to Z
     * @param totalStamps how many dish stamps the user has
     * @param latestNewCountry the most recently tried new country, or null if none
     * @param latestNewCountryDish the first dish stamped from that country, or null if none
     * @param stampsByCountry each tried country's name with its stamps, A to Z, oldest stamp first
     */
    public ViewProfileOutputData(String username, int countriesTried, int totalCountries,
                                 Map<String, Integer> triedByRegion,
                                 Map<String, Integer> totalByRegion,
                                 Map<YearMonth, Integer> stampsByMonth,
                                 Map<String, Double> topRatedCountries,
                                 Map<String, List<String>> dishesByCountry,
                                 int totalStamps, String latestNewCountry,
                                 String latestNewCountryDish,
                                 Map<String, List<StampSummary>> stampsByCountry) {
        this.username = username;
        this.countriesTried = countriesTried;
        this.totalCountries = totalCountries;
        this.triedByRegion = triedByRegion;
        this.totalByRegion = totalByRegion;
        this.stampsByMonth = stampsByMonth;
        this.topRatedCountries = topRatedCountries;
        this.dishesByCountry = dishesByCountry;
        this.totalStamps = totalStamps;
        this.latestNewCountry = latestNewCountry;
        this.latestNewCountryDish = latestNewCountryDish;
        this.stampsByCountry = stampsByCountry;
    }

    public String getUsername() {
        return username;
    }

    public int getCountriesTried() {
        return countriesTried;
    }

    public int getTotalCountries() {
        return totalCountries;
    }

    public Map<String, Integer> getTriedByRegion() {
        return triedByRegion;
    }

    public Map<String, Integer> getTotalByRegion() {
        return totalByRegion;
    }

    public Map<YearMonth, Integer> getStampsByMonth() {
        return stampsByMonth;
    }

    public Map<String, Double> getTopRatedCountries() {
        return topRatedCountries;
    }

    public Map<String, List<String>> getDishesByCountry() {
        return dishesByCountry;
    }

    public int getTotalStamps() {
        return totalStamps;
    }

    public String getLatestNewCountry() {
        return latestNewCountry;
    }

    public String getLatestNewCountryDish() {
        return latestNewCountryDish;
    }

    public Map<String, List<StampSummary>> getStampsByCountry() {
        return stampsByCountry;
    }

    /**
     * Whether the user has stamped anything yet.
     *
     * @return true if the user has at least one stamp
     */
    public boolean hasStamps() {
        return countriesTried > 0;
    }
}