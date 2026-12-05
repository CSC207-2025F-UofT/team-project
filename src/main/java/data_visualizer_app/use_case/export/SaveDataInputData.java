package data_visualizer_app.use_case.export;
import java.util.List;
import java.awt.image.BufferedImage;
import data_visualizer_app.entity.DataTable;

public class SaveDataInputData {
    private final DataTable dataTable;
    private final String filepath;
    private final BufferedImage chartImage;
    private final ExportType exportType;

    public SaveDataInputData(DataTable dataTable, String filepath, BufferedImage chartImage, ExportType exportType) {
        this.dataTable = dataTable;
        this.filepath = filepath;
        this.chartImage = chartImage;
        this.exportType = exportType;
    }

    public DataTable getDataTable() {

        return dataTable;
    }
    public String getFilepath() {
        return filepath;
    }
    public BufferedImage getChartImage() { return chartImage; }
    public ExportType getExportType() { return exportType; }
}
