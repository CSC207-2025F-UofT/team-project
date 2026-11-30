package use_case.view_profile;

import entities.DishStamp;
import entities.Passport;
import entities.User;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The View Profile Interactor. Works out the stats shown on the Profile screen
 * from the user's passport.
 */
public class ViewProfileInteractor implements ViewProfileInputBoundary {

    private static final int TOP_RATED_COUNT = 3;

    private final ViewProfileUserDataAccessInterface userDataAccessObject;
    private final ViewProfileDataAccessInterface passportDataAccessObject;
    private final ViewProfileCountryDataAccessInterface countryDataAccessObject;
    private final ViewProfileOutputBoundary presenter;

    public ViewProfileInteractor(ViewProfileUserDataAccessInterface userDataAccessObject,
                                 ViewProfileDataAccessInterface passportDataAccessObject,
                                 ViewProfileCountryDataAccessInterface countryDataAccessObject,
                                 ViewProfileOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.passportDataAccessObject = passportDataAccessObject;
        this.countryDataAccessObject = countryDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewProfileInputData inputData) {
        final User user = userDataAccessObject.get(inputData.getUsername());
        if (user == null) {
            presenter.prepareFailView("Could not find your account. Please log in again.");
            return;
        }

        final Passport passport = passportDataAccessObject.getPassport(user.getUserId());
        final Map<String, String> names = countryDataAccessObject.getCountryNamesByCode();
        final Map<String, String> regions = countryDataAccessObject.getRegionByCode();

        presenter.prepareSuccessView(new ViewProfileOutputData(
                user.getUserName(),
                passport.countriesTried().size(),
                names.size(),
                triedByRegion(passport, regions),
                totalByRegion(regions),
                stampsByMonth(passport),
                topRatedCountries(passport, names),
                dishesByCountry(passport, names)));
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
    private static Map<String, Integer> triedByRegion(Passport passport, Map<String, String> regions) {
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

    /** Finds the countries with the best average rating (up to 3), best first. */
    private static Map<String, Double> topRatedCountries(Passport passport, Map<String, String> names) {
        final Map<String, Integer> ratingTotals = new HashMap<>();
        final Map<String, Integer> stampCounts = new HashMap<>();
        for (DishStamp stamp : passport.getStamps()) {
            ratingTotals.merge(stamp.getCountryCode(), stamp.getRating(), Integer::sum);
            stampCounts.merge(stamp.getCountryCode(), 1, Integer::sum);
        }

        final List<String> codes = new ArrayList<>(ratingTotals.keySet());
        // best average first; ties go to the country with more stamps, then A to Z
        codes.sort((a, b) -> {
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
        for (String code : codes.subList(0, Math.min(TOP_RATED_COUNT, codes.size()))) {
            topRated.put(nameOf(code, names), (double) ratingTotals.get(code) / stampCounts.get(code));
        }
        return topRated;
    }

    /** Lists the dishes stamped in each country, countries A to Z, dishes in the order stamped. */
    private static Map<String, List<String>> dishesByCountry(Passport passport, Map<String, String> names) {
        final Map<String, List<String>> tree = new TreeMap<>();
        for (DishStamp stamp : passport.getStamps()) {
            tree.computeIfAbsent(nameOf(stamp.getCountryCode(), names), key -> new ArrayList<>())
                    .add(stamp.getDish().getName());
        }
        return tree;
    }

    /** The country's name, or its code if the name is unknown. */
    private static String nameOf(String code, Map<String, String> names) {
        return names.getOrDefault(code, code);
    }
}