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

    /**
     * @param username the user's username
     * @param countriesTried how many different countries the user has stamped
     * @param totalCountries how many countries there are
     * @param triedByRegion countries tried per region, e.g. "Asia" to 3
     * @param totalByRegion countries per region, e.g. "Asia" to 49
     * @param stampsByMonth stamps per month, oldest month first
     * @param topRatedCountries up to 3 country names with their average rating, best first
     * @param dishesByCountry each tried country's name with the dishes stamped there, A to Z
     */
    public ViewProfileOutputData(String username, int countriesTried, int totalCountries,
                                 Map<String, Integer> triedByRegion, Map<String, Integer> totalByRegion,
                                 Map<YearMonth, Integer> stampsByMonth,
                                 Map<String, Double> topRatedCountries,
                                 Map<String, List<String>> dishesByCountry) {
        this.username = username;
        this.countriesTried = countriesTried;
        this.totalCountries = totalCountries;
        this.triedByRegion = triedByRegion;
        this.totalByRegion = totalByRegion;
        this.stampsByMonth = stampsByMonth;
        this.topRatedCountries = topRatedCountries;
        this.dishesByCountry = dishesByCountry;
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

    /**
     * Whether the user has stamped anything yet.
     * @return true if the user has at least one stamp
     */
    public boolean hasStamps() {
        return countriesTried > 0;
    }
}