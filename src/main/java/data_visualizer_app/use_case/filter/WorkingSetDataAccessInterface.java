package data_visualizer_app.use_case.filter;

import data_visualizer_app.entity.WorkingSet;

public interface WorkingSetDataAccessInterface {
    /** Returns the current working set, or {@code null} if no dataset has been loaded. */
    WorkingSet getWorkingSet();

    void saveWorkingSet(WorkingSet workingSet);
}
