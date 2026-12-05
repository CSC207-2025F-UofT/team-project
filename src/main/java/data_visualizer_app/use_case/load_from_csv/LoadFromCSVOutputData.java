package data_visualizer_app.use_case.load_from_csv;

import java.util.List;

public class LoadFromCSVOutputData
{
    private final List<String> columnNames;
    private final int rowCount;

    public LoadFromCSVOutputData(List<String> columnNames, int rowCount)
    {
        this.columnNames = columnNames;
        this.rowCount = rowCount;
    }

    public List<String> getColumnNames()
    {
        return this.columnNames;
    }

    public int getRowCount()
    {
        return this.rowCount;
    }
}
