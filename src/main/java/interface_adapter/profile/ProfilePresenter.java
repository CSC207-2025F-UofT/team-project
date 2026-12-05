package interface_adapter.profile;

import interface_adapter.ViewManagerModel;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import use_case.view_profile.StampSummary;
import use_case.view_profile.ViewProfileOutputBoundary;
import use_case.view_profile.ViewProfileOutputData;

/**
 * The Presenter for the View Profile Use Case. Turns the stats into the lines shown on the Profile
 * screen, then shows that screen.
 */
public class ProfilePresenter implements ViewProfileOutputBoundary {

    private static final String SEPARATOR = " \u00b7 "; // middle dot (U+00B7)
    private static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter FULL_DATE =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final ViewManagerModel viewManagerModel;
    private final ProfileViewModel profileViewModel;

    /**
     * Creates the presenter for the View Profile use case.
     *
     * @param viewManagerModel switches which screen is shown
     * @param profileViewModel the Profile screen's view model
     */
    public ProfilePresenter(ViewManagerModel viewManagerModel, ProfileViewModel profileViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.profileViewModel = profileViewModel;
    }

    @Override
    public void prepareSuccessView(ViewProfileOutputData outputData) {
        final ProfileState state = profileViewModel.getState();
        state.setError(null);
        state.setUsername(outputData.getUsername());
        state.setHasStamps(outputData.hasStamps());
        state.setCountriesLine(
                outputData.getCountriesTried()
                        + " / "
                        + outputData.getTotalCountries()
                        + " countries tried");

        final List<String> continentLines = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : outputData.getTriedByRegion().entrySet()) {
            final int total = outputData.getTotalByRegion().get(entry.getKey());
            final int percent = Math.round(100f * entry.getValue() / total);
            continentLines.add(
                    entry.getKey()
                            + ": "
                            + entry.getValue()
                            + " / "
                            + total
                            + " ("
                            + percent
                            + "%)");
        }
        state.setContinentLines(continentLines);

        // newest month first
        final List<String> monthLines = new ArrayList<>();
        for (Map.Entry<YearMonth, Integer> entry : outputData.getStampsByMonth().entrySet()) {
            final int count = entry.getValue();
            monthLines.add(
                    0,
                    entry.getKey().format(MONTH_FORMAT)
                            + ": "
                            + count
                            + (count == 1 ? " stamp" : " stamps"));
        }
        state.setMonthLines(monthLines);

        // Every rated country, best first, with how many stamps its average comes from
        final List<String> topRatedLines = new ArrayList<>();
        for (Map.Entry<String, Double> entry : outputData.getTopRatedCountries().entrySet()) {
            final List<String> dishes = outputData.getDishesByCountry().get(entry.getKey());
            final int stamps = dishes == null ? 0 : dishes.size();
            String line =
                    (topRatedLines.size() + 1)
                            + ". "
                            + entry.getKey()
                            + String.format(Locale.ENGLISH, " (%.1f / 5", entry.getValue());
            if (stamps > 0) {
                line += SEPARATOR + stamps + (stamps == 1 ? " stamp" : " stamps");
            }
            topRatedLines.add(line + ")");
        }
        state.setTopRatedLines(topRatedLines);

        state.setDishesByCountry(outputData.getDishesByCountry());
        showStamps(state, outputData.getStampsByCountry());
        profileViewModel.notifyStateChanged();

        viewManagerModel.setState(ProfileViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ProfileState state = profileViewModel.getState();
        state.setError(errorMessage);
        profileViewModel.notifyStateChanged();
    }

    /** Turns each country's stamps into tree labels and detail lines for the stamp log. */
    private static void showStamps(
            ProfileState state, Map<String, List<StampSummary>> stampsByCountry) {
        final Map<String, Map<String, String>> labels = new LinkedHashMap<>();
        final Map<String, List<String>> details = new LinkedHashMap<>();
        for (Map.Entry<String, List<StampSummary>> entry : stampsByCountry.entrySet()) {
            final Map<String, String> countryLabels = new LinkedHashMap<>();
            for (StampSummary stamp : entry.getValue()) {
                countryLabels.put(
                        stamp.getStampId(),
                        stamp.getDishName() + SEPARATOR + stamp.getDate().format(SHORT_DATE));
                details.put(stamp.getStampId(), detailLines(entry.getKey(), stamp));
            }
            labels.put(entry.getKey(), countryLabels);
        }
        state.setStampLabelsByCountry(labels);
        state.setStampDetails(details);
    }

    /** The lines shown for a selected stamp: dish, country, then each field that has a value. */
    private static List<String> detailLines(String country, StampSummary stamp) {
        final List<String> lines = new ArrayList<>();
        lines.add(stamp.getDishName());
        lines.add(country);
        lines.add("Date: " + stamp.getDate().format(FULL_DATE));
        if (stamp.getPlace() != null) {
            lines.add(
                    "Place: "
                            + stamp.getPlace().charAt(0)
                            + stamp.getPlace().substring(1).toLowerCase(Locale.ENGLISH));
        }
        if (stamp.getRestaurantName() != null && !stamp.getRestaurantName().isBlank()) {
            lines.add("Restaurant: " + stamp.getRestaurantName());
        }
        lines.add("Rating: " + stamp.getRating() + " / 5");
        if (stamp.getNotes() != null && !stamp.getNotes().isBlank()) {
            lines.add("Notes: " + stamp.getNotes());
        }
        return lines;
    }
}
