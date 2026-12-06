package data_visualizer_app.use_case.export;

import java.util.List;

public class ExportData {
    private final List<String> columnNames;
    private final List<List<Double>> rows;

    public ExportData(List<String> columnNames, List<List<Double>> rows) {
        this.columnNames = columnNames;
        this.rows = rows;
    }

    public List<String> getColumnNames() { return columnNames; }
    public List<List<Double>> getRows() { return rows; }
}

