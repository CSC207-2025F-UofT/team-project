package use_case.open_profile;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** The output data for the Open Profile use case: the user's passport stats. */
public class OpenProfileOutputData extends ComputedStats {

    /**
     * Makes the output data from stats that were already worked out.
     *
     * @param stats the user's passport stats
     */
    public OpenProfileOutputData(ComputedStats stats) {
        this(
                stats.getUsername(),
                stats.getCountriesTried(),
                stats.getTotalCountries(),
                stats.getTriedByRegion(),
                stats.getTotalByRegion(),
                stats.getStampsByMonth(),
                stats.getTopRatedCountries(),
                stats.getDishesByCountry(),
                stats.getTotalStamps(),
                stats.getLatestNewCountry(),
                stats.getLatestNewCountryDish(),
                stats.getStampsByCountry());
    }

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
    public OpenProfileOutputData(
            String username,
            int countriesTried,
            int totalCountries,
            Map<String, Integer> triedByRegion,
            Map<String, Integer> totalByRegion,
            Map<YearMonth, Integer> stampsByMonth,
            Map<String, Double> topRatedCountries,
            Map<String, List<String>> dishesByCountry) {
        this(
                username,
                countriesTried,
                totalCountries,
                triedByRegion,
                totalByRegion,
                stampsByMonth,
                topRatedCountries,
                dishesByCountry,
                stampsByMonth.values().stream().mapToInt(Integer::intValue).sum(),
                null,
                null,
                Map.of());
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
    public OpenProfileOutputData(
            String username,
            int countriesTried,
            int totalCountries,
            Map<String, Integer> triedByRegion,
            Map<String, Integer> totalByRegion,
            Map<YearMonth, Integer> stampsByMonth,
            Map<String, Double> topRatedCountries,
            Map<String, List<String>> dishesByCountry,
            int totalStamps,
            String latestNewCountry,
            String latestNewCountryDish,
            Map<String, List<StampSummary>> stampsByCountry) {
        super(
                username,
                countriesTried,
                totalCountries,
                triedByRegion,
                totalByRegion,
                stampsByMonth,
                topRatedCountries,
                dishesByCountry,
                totalStamps,
                latestNewCountry,
                latestNewCountryDish,
                stampsByCountry);
    }
}
