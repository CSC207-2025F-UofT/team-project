package use_case.view_profile;

import entities.DishStamp;
import entities.Passport;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Works out a user's passport stats. Used by View Profile and by Export Stats, so both show exactly
 * the same numbers.
 */
public final class ProfileStats {

    private ProfileStats() {}

    /**
     * Works out every stat for one user.
     *
     * @param username the user's username
     * @param passport the user's passport
     * @param names every country's name, keyed by ISO code
     * @param regions every country's region, keyed by ISO code
     * @return the stats
     */
    public static ViewProfileOutputData compute(
            String username,
            Passport passport,
            Map<String, String> names,
            Map<String, String> regions) {
        final DishStamp latest = latestFirstStamp(passport);
        return new ViewProfileOutputData(
                username,
                passport.countriesTried().size(),
                names.size(),
                triedByRegion(passport, regions),
                totalByRegion(regions),
                stampsByMonth(passport),
                topRatedCountries(passport, names),
                dishesByCountry(passport, names),
                passport.getStamps().size(),
                latest == null ? null : nameOf(latest.getCountryCode(), names),
                latest == null ? null : latest.getDish().getName(),
                stampsByCountry(passport, names));
    }

    /** Counts the countries in each region, regions A to Z. */
    private static Map<String, Integer> totalByRegion(Map<String, String> regions) {
        final Map<String, Integer> totals = new TreeMap<>();
        for (String region : regions.values()) {
            totals.merge(region, 1, Integer::sum);
        }
        return totals;
    }

    /** Counts the countries tried in each region, regions A to Z (0 if none tried). */
    private static Map<String, Integer> triedByRegion(
            Passport passport, Map<String, String> regions) {
        final Map<String, Integer> tried = new TreeMap<>();
        for (String region : regions.values()) {
            tried.put(region, 0);
        }
        for (String code : passport.countriesTried()) {
            final String region = regions.get(code);
            if (region != null) {
                tried.merge(region, 1, Integer::sum);
            }
        }
        return tried;
    }

    /** Counts the stamps in each month, oldest month first. */
    private static Map<YearMonth, Integer> stampsByMonth(Passport passport) {
        final Map<YearMonth, Integer> months = new TreeMap<>();
        for (DishStamp stamp : passport.getStamps()) {
            months.merge(YearMonth.from(stamp.getDate()), 1, Integer::sum);
        }
        return months;
    }

    /** Ranks every country the user has stamped by average rating, best first. */
    private static Map<String, Double> topRatedCountries(
            Passport passport, Map<String, String> names) {
        final Map<String, Integer> ratingTotals = new HashMap<>();
        final Map<String, Integer> stampCounts = new HashMap<>();
        for (DishStamp stamp : passport.getStamps()) {
            ratingTotals.merge(stamp.getCountryCode(), stamp.getRating(), Integer::sum);
            stampCounts.merge(stamp.getCountryCode(), 1, Integer::sum);
        }

        final List<String> codes = new ArrayList<>(ratingTotals.keySet());
        // best average first; ties go to the country with more stamps, then A to Z
        codes.sort(
                (a, b) -> {
                    final double averageA = (double) ratingTotals.get(a) / stampCounts.get(a);
                    final double averageB = (double) ratingTotals.get(b) / stampCounts.get(b);
                    if (averageA != averageB) {
                        return Double.compare(averageB, averageA);
                    }
                    if (!stampCounts.get(a).equals(stampCounts.get(b))) {
                        return Integer.compare(stampCounts.get(b), stampCounts.get(a));
                    }
                    return nameOf(a, names).compareTo(nameOf(b, names));
                });

        final Map<String, Double> topRated = new LinkedHashMap<>();
        for (String code : codes) {
            topRated.put(
                    nameOf(code, names), (double) ratingTotals.get(code) / stampCounts.get(code));
        }
        return topRated;
    }

    /** Lists each country's stamps (countries A to Z, stamps oldest first) as plain summaries. */
    private static Map<String, List<StampSummary>> stampsByCountry(
            Passport passport, Map<String, String> names) {
        final List<DishStamp> stamps = new ArrayList<>(passport.getStamps());
        stamps.sort(Comparator.comparing(DishStamp::getDate));
        final Map<String, List<StampSummary>> tree = new TreeMap<>();
        for (DishStamp stamp : stamps) {
            tree.computeIfAbsent(nameOf(stamp.getCountryCode(), names), key -> new ArrayList<>())
                    .add(
                            new StampSummary(
                                    stamp.getId(),
                                    stamp.getDish().getName(),
                                    stamp.getDate(),
                                    stamp.getPlaceType() == null
                                            ? null
                                            : stamp.getPlaceType().name(),
                                    stamp.getRestaurantName(),
                                    stamp.getRating(),
                                    stamp.getNotes()));
        }
        return tree;
    }

    /** Lists the dishes stamped in each country, countries A to Z, dishes in the order stamped. */
    private static Map<String, List<String>> dishesByCountry(
            Passport passport, Map<String, String> names) {
        final Map<String, List<String>> tree = new TreeMap<>();
        for (DishStamp stamp : passport.getStamps()) {
            tree.computeIfAbsent(nameOf(stamp.getCountryCode(), names), key -> new ArrayList<>())
                    .add(stamp.getDish().getName());
        }
        return tree;
    }

    /**
     * The stamp that first tried the most recently tried new country: for each country, its
     * earliest stamp; then the latest of those. Null if there are no stamps.
     */
    private static DishStamp latestFirstStamp(Passport passport) {
        final Map<String, DishStamp> firstByCountry = new HashMap<>();
        for (DishStamp stamp : passport.getStamps()) {
            final DishStamp first = firstByCountry.get(stamp.getCountryCode());
            if (first == null || stamp.getDate().isBefore(first.getDate())) {
                firstByCountry.put(stamp.getCountryCode(), stamp);
            }
        }
        DishStamp latest = null;
        for (DishStamp stamp : passport.getStamps()) {
            if (firstByCountry.get(stamp.getCountryCode()) == stamp
                    && (latest == null || !stamp.getDate().isBefore(latest.getDate()))) {
                latest = stamp;
            }
        }
        return latest;
    }

    /** The country's name, or its code if the name is unknown. */
    private static String nameOf(String code, Map<String, String> names) {
        return names.getOrDefault(code, code);
    }
}
