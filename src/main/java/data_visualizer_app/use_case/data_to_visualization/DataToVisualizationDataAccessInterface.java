package data_visualizer_app.use_case.data_to_visualization;

import data_visualizer_app.entity.WorkingSet;

/**
 * Where this use case reads the data to plot from.
 */
public interface DataToVisualizationDataAccessInterface {

    /** Returns the current working set, or {@code null} if no dataset has been loaded. */
    WorkingSet getWorkingSet();
}
