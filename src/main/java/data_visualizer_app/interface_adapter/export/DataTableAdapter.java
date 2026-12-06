package data_visualizer_app.interface_adapter.export;

import data_visualizer_app.use_case.export.ExportData;

import javax.swing.table.AbstractTableModel;

/**
 * Adapter to bridge ExportData with Swing's JTable.
 * Converts the pure data container into a format that the UI can render.
 */
public class DataTableAdapter extends AbstractTableModel {

    /** The data container to be displayed. */
    private final ExportData data;

    /**
     * Constructs the table adapter.
     *
     * @param data the export data container
     */
    public DataTableAdapter(ExportData data) {
        this.data = data;
    }

    /**
     * Gets the number of rows in the table.
     *
     * @return the row count
     */
    @Override
    public int getRowCount() {
        if (data == null || data.getDataTable() == null || data.getDataTable().getRows() == null) {
            return 0;
        }
        return data.getDataTable().getRows().size();
    }

    /**
     * Gets the number of columns in the table.
     *
     * @return the column count
     */
    @Override
    public int getColumnCount() {
        if (data == null || data.getDataTable() == null || data.getDataTable().getColumnNames() == null) {
            return 0;
        }
        return data.getDataTable().getColumnNames().size();
    }

    /**
     * Gets the value at the specified cell.
     *
     * @param rowIndex    the row index
     * @param columnIndex the column index
     * @return the cell value as a String
     */
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return String.valueOf(data.getDataTable().getRows().get(rowIndex).get(columnIndex));
    }

    /**
     * Gets the name of the specified column.
     *
     * @param column the column index
     * @return the column name
     */
    @Override
    public String getColumnName(int column) {
        return data.getDataTable().getColumnNames().get(column);
    }
}
