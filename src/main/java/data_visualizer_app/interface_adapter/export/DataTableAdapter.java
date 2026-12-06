package data_visualizer_app.interface_adapter.export;

import data_visualizer_app.use_case.export.ExportData;

import javax.swing.table.AbstractTableModel;

public class DataTableAdapter extends AbstractTableModel {
    private final ExportData data;

    public DataTableAdapter(ExportData data) {
        this.data = data;
    }

    @Override
    public int getRowCount() {
        return data == null || data.getRows() == null ? 0 : data.getRows().size();
    }

    @Override
    public int getColumnCount() {
        return data == null || data.getColumnNames() == null ? 0 : data.getColumnNames().size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return String.valueOf(data.getRows().get(rowIndex).get(columnIndex));
    }

    @Override
    public String getColumnName(int column) {
       return data.getColumnNames().get(column);
    }
}
