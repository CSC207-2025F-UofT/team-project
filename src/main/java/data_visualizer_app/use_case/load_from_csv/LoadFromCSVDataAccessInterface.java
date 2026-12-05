package data_visualizer_app.use_case.load_from_csv;

import data_visualizer_app.entity.WorkingSet;

/**
 * Where the import use case stores the data it loaded, so the other use cases can use it.
 */
public interface LoadFromCSVDataAccessInterface
{
    void saveWorkingSet(WorkingSet workingSet);
}
