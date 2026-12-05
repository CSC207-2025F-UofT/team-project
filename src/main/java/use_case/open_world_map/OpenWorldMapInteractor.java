package use_case.open_world_map;

import entities.DishStamp;
import entities.Passport;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Interactor for the Open World Map use case: groups the signed-in user's stamps by country. */
public final class OpenWorldMapInteractor implements OpenWorldMapInputBoundary {
    private final WorldMapPassportDataAccessInterface passports;
    private final OpenWorldMapOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param passports loads the signed-in user's passport
     * @param presenter shows the map
     */
    public OpenWorldMapInteractor(
            WorldMapPassportDataAccessInterface passports, OpenWorldMapOutputBoundary presenter) {
        this.passports = passports;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        Optional<Passport> passport = passports.getCurrentPassport();
        if (passport.isEmpty()) {
            presenter.requireLogin();
            return;
        }
        Map<String, CountryStampSummary> countries =
                passport.get().getStamps().stream()
                        .collect(
                                Collectors.groupingBy(
                                        DishStamp::getCountryCode,
                                        Collectors.collectingAndThen(
                                                Collectors.toList(), CountryStampSummary::new)));
        presenter.openMap(countries);
    }
}
