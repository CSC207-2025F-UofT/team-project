package use_case.export_stats;

/**
 * The input boundary for the Export Stats use case.
 */
public interface ExportStatsInputBoundary {

    /**
     * Saves the user's stats card as a PNG image.
     *
     * @param exportStatsInputData the input data
     */
    void execute(ExportStatsInputData exportStatsInputData);
}
