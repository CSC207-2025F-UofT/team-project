package data_visualizer_app.use_case.export;
import java.util.List;
import java.awt.image.BufferedImage;

public class SaveDataInputData {
    private final List<List<String>> cleanedData;
    private final String filepath;
    private final BufferedImage chartImage;
    private final ExportType exportType;

    public SaveDataInputData(List<List<String>> cleanedData, String filepath, BufferedImage chartImage, ExportType exportType) {
        this.cleanedData = cleanedData;
        this.filepath = filepath;
        this.chartImage = chartImage;
        this.exportType = exportType;
    }

    public List<List<String>> getCleanedData() {

        return cleanedData;
    }
    public String getFilepath() {
        return filepath;
    }
    public BufferedImage getChartImage() { return chartImage; }
    public ExportType getExportType() { return exportType; }
}
