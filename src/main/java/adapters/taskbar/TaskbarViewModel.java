package adapters.taskbar;

import adapters.ViewModel;

/** The taskbar shown after login; shared by the save-user and logout features. */
public final class TaskbarViewModel extends ViewModel<TaskbarState> {
    public static final String VIEW_NAME = "taskbar";
    public static final String SAVE_BUTTON_LABEL = "Save";
    public static final String LOGOUT_BUTTON_LABEL = "Log out";

    public TaskbarViewModel() {
        super(VIEW_NAME, TaskbarState.empty());
    }
}
