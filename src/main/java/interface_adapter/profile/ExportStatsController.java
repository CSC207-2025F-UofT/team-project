package interface_adapter.profile;

import use_case.export_stats.ExportStatsInputBoundary;
import use_case.export_stats.ExportStatsInputData;

/**
 * The controller for the Export Stats Use Case.
 */
public class ExportStatsController {

    private final ExportStatsInputBoundary exportStatsInteractor;

    /**
     * Creates the controller for the Export Stats use case.
     *
     * @param exportStatsInteractor the Export Stats use case
     */
    public ExportStatsController(ExportStatsInputBoundary exportStatsInteractor) {
        this.exportStatsInteractor = exportStatsInteractor;
    }

    /**
     * Saves the user's stats card as a PNG image.
     *
     * @param username the logged-in user's username
     * @param filePath where the user chose to save the image
     */
    public void execute(String username, String filePath) {
        exportStatsInteractor.execute(new ExportStatsInputData(username, filePath));
    }
}
