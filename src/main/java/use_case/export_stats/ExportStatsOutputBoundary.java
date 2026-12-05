package use_case.export_stats;

/**
 * The output boundary for the Export Stats use case.
 */
public interface ExportStatsOutputBoundary {

    /**
     * Prepares the success view: the image was saved.
     *
     * @param outputData where the image was saved
     */
    void prepareSuccessView(ExportStatsOutputData outputData);

    /**
     * Prepares the failure view for the Export Stats use case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
