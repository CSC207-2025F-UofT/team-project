package use_case.use_case4_edit_events;

import use_case.use_case1_manage_tasks.ManageTasksInputData;

public interface EditEventsInputBoundary {
    void viewEvent(EditEventsInputData input);
    void editEvent(EditEventsInputData input);
}
