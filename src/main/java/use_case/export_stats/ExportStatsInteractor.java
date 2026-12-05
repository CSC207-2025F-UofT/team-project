package use_case.export_stats;

import entities.User;
import use_case.view_profile.ProfileStats;
import use_case.view_profile.ViewProfileCountryDataAccessInterface;
import use_case.view_profile.ViewProfileDataAccessInterface;
import use_case.view_profile.ViewProfileOutputData;
import use_case.view_profile.ViewProfileUserDataAccessInterface;

import java.io.IOException;

/**
 * The Export Stats Interactor. Works out the user's stats (the same ones the
 * Profile shows) and saves them as a PNG stats card.
 */
public class ExportStatsInteractor implements ExportStatsInputBoundary {

    private final ViewProfileUserDataAccessInterface userDataAccessObject;
    private final ViewProfileDataAccessInterface passportDataAccessObject;
    private final ViewProfileCountryDataAccessInterface countryDataAccessObject;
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
    public ExportStatsInteractor(ViewProfileUserDataAccessInterface userDataAccessObject,
                                 ViewProfileDataAccessInterface passportDataAccessObject,
                                 ViewProfileCountryDataAccessInterface countryDataAccessObject,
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

        final ViewProfileOutputData stats = ProfileStats.compute(user.getUserName(),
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
            imageExporter.export(stats, filePath);
            presenter.prepareSuccessView(new ExportStatsOutputData(filePath));
        }
        catch (IOException ex) {
            presenter.prepareFailView("Couldn't save the image. Try a different folder.");
        }
    }
}
