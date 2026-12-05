package data_visualizer_app.use_case.data_to_visualization;

import data_visualizer_app.entity.StyleMapping;

/**
 * Where this use case reads the colours and shapes the user chose for a category column.
 */
public interface ChartStyleDataAccessInterface {

    /** Returns the styles saved for the column, or {@code null} if there are none. */
    StyleMapping load(String columnName);
}
