package data_visualizer_app.entity.operation;

import data_visualizer_app.entity.DataTable;

/**
 * An operation on a data table. Implementations must not modify the input;
 * they return a new table instead.
 */
public interface DataOperation {
    /**
     * @throws data_visualizer_app.entity.InvalidOperationException if the operation cannot be applied
     */
    DataTable apply(DataTable input);
}
