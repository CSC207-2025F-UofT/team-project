package data_visualizer_app.use_case.export;

import data_visualizer_app.entity.DataTable;

/**
 * A data container used to pass the Entity across application layers.
 */
public class ExportData {

    /** The underlying DataTable Entity. */
    private final DataTable dataTable;

    public ExportData(DataTable dataTable) {
        this.dataTable = dataTable;
    }

    public DataTable getDataTable() {
        return dataTable;
    }
}

