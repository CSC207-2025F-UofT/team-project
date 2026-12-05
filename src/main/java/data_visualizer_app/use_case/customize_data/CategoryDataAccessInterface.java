package data_visualizer_app.use_case.customize_data;

import data_visualizer_app.entity.WorkingSet;

/**
 * Where the customize data use case reads the current data, to find the categories the user can style.
 */
public interface CategoryDataAccessInterface
{
    /** Returns the current working set, or {@code null} if no dataset has been loaded. */
    WorkingSet getWorkingSet();
}
