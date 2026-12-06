package use_case.export_stats;

import entities.User;
import java.io.IOException;
import use_case.open_profile.OpenProfileCountryDataAccessInterface;
import use_case.open_profile.OpenProfileDataAccessInterface;
import use_case.open_profile.OpenProfileOutputData;
import use_case.open_profile.OpenProfileUserDataAccessInterface;
import use_case.open_profile.ProfileStats;

/**
 * The Export Stats Interactor. Works out the user's stats (the same ones the Profile shows) and
 * saves them as a PNG stats card.
 */
public class ExportStatsInteractor implements ExportStatsInputBoundary {

    private final OpenProfileUserDataAccessInterface userDataAccessObject;
    private final OpenProfileDataAccessInterface passportDataAccessObject;
    private final OpenProfileCountryDataAccessInterface countryDataAccessObject;
    private final StatsImageExporter imageExporter;
    private final ExportStatsOutputBoundary presenter;

    /**
     * Creates the Export Stats interactor.
     *
     * @param userDataAccessObject looks up the user's account
     * @param passportDataAccessObject loads the user's passport
     * @param countryDataAccessObject gives each country's name and region
     * @param imageExporter draws and saves the stats card
     * @param presenter shows the result of the export
     */
    public ExportStatsInteractor(
            OpenProfileUserDataAccessInterface userDataAccessObject,
            OpenProfileDataAccessInterface passportDataAccessObject,
            OpenProfileCountryDataAccessInterface countryDataAccessObject,
            StatsImageExporter imageExporter,
            ExportStatsOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.passportDataAccessObject = passportDataAccessObject;
        this.countryDataAccessObject = countryDataAccessObject;
        this.imageExporter = imageExporter;
        this.presenter = presenter;
    }

    @Override
    public void execute(ExportStatsInputData inputData) {
        final User user = userDataAccessObject.get(inputData.getUsername());
        if (user == null) {
            presenter.prepareFailView("Could not find your account. Please log in again.");
            return;
        }

        final OpenProfileOutputData stats =
                ProfileStats.compute(
                        user.getUserName(),
                        passportDataAccessObject.getPassport(user.getUserId()),
                        countryDataAccessObject.getCountryNamesByCode(),
                        countryDataAccessObject.getRegionByCode());
        if (!stats.hasStamps()) {
            presenter.prepareFailView("Stamp a dish first, then you can export your stats.");
            return;
        }

        String filePath = inputData.getFilePath();
        if (!filePath.toLowerCase().endsWith(".png")) {
            filePath = filePath + ".png";
        }

        try {
            imageExporter.export(toCard(stats), filePath);
            presenter.prepareSuccessView(new ExportStatsOutputData(filePath));
        } catch (IOException ex) {
            presenter.prepareFailView("Couldn't save the image. Try a different folder.");
        }
    }

    /**
     * Copies the numbers the stats card shows out of the profile stats.
     *
     * @param stats the user's profile stats
     * @return the data for the stats card
     */
    private static StatsCardData toCard(OpenProfileOutputData stats) {
        return new StatsCardData(
                stats.getUsername(),
                stats.getCountriesTried(),
                stats.getTotalCountries(),
                stats.getTotalStamps(),
                stats.getTriedByRegion(),
                stats.getTotalByRegion(),
                stats.getTopRatedCountries(),
                stats.getStampsByMonth(),
                stats.getLatestNewCountry(),
                stats.getLatestNewCountryDish());
    }
}
