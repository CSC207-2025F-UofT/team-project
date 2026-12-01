package data_visualizer_app.data_access;

import data_visualizer_app.entity.WorkingSet;
import data_visualizer_app.use_case.filter.WorkingSetDataAccessInterface;

public class InMemoryWorkingSetDataAccessObject implements WorkingSetDataAccessInterface {
    private WorkingSet workingSet;

    @Override
    public WorkingSet getWorkingSet() {
        return workingSet;
    }

    @Override
    public void saveWorkingSet(WorkingSet workingSet) {
        this.workingSet = workingSet;
    }
}
