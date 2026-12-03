package use_case.export_stats;

/**
 * The input data for the Export Stats use case.
 */
public class ExportStatsInputData {

    private final String username;
    private final String filePath;

    public ExportStatsInputData(String username, String filePath) {
        this.username = username;
        this.filePath = filePath;
    }

    public String getUsername() {
        return username;
    }

    public String getFilePath() {
        return filePath;
    }
}
