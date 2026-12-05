package data_visualizer_app.interface_adapter.export;

import data_visualizer_app.entity.DataTable;
import javax.swing.table.AbstractTableModel;

public class DataTableAdapter extends AbstractTableModel {
    private final DataTable dataTable;

    public DataTableAdapter(DataTable dataTable) {
        this.dataTable = dataTable;
    }

    @Override
    public int getRowCount() {
        return dataTable == null ? 0 : dataTable.getRowCount();
    }

    @Override
    public int getColumnCount() {
        return dataTable == null ? 0 : dataTable.getColumnNames().size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return String.valueOf(dataTable.getRows().get(rowIndex).get(columnIndex));
    }

    @Override
    public String getColumnName(int column) {
        return dataTable.getColumnNames().get(column);
    }
}
