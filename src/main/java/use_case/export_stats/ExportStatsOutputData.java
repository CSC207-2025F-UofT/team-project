package use_case.export_stats;

/**
 * The output data for the Export Stats use case.
 */
public class ExportStatsOutputData {

    private final String filePath;

    /**
     * Creates the output of a successful export.
     *
     * @param filePath where the PNG was saved
     */
    public ExportStatsOutputData(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}
