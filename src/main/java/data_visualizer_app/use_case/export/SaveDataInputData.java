package data_visualizer_app.use_case.export;
import java.util.List;
import java.awt.image.BufferedImage;
import data_visualizer_app.entity.DataTable;

public class SaveDataInputData {
    private final ExportData exportData;
    private final String filepath;
    private final BufferedImage chartImage;
    private final ExportType exportType;

    public SaveDataInputData(ExportData exportData, String filepath, BufferedImage chartImage, ExportType exportType) {
        this.exportData = exportData;
        this.filepath = filepath;
        this.chartImage = chartImage;
        this.exportType = exportType;
    }

    public ExportData getExportData() {

        return exportData;
    }
    public String getFilepath() {
        return filepath;
    }
    public BufferedImage getChartImage() { return chartImage; }
    public ExportType getExportType() { return exportType; }
}
