package adapters.taskbar;

import adapters.ViewModel;

/**
 * The taskbar shown after login. Login and signup fill in the user's name; save-user and logout
 * report their progress on it.
 */
public final class TaskbarViewModel extends ViewModel<TaskbarState> {
    public static final String VIEW_NAME = "taskbar";
    public static final String SAVE_BUTTON_LABEL = "Save";
    public static final String LOGOUT_BUTTON_LABEL = "Log out";
    public static final String SIGNED_IN_LABEL = "Signed in as ";

    public TaskbarViewModel() {
        super(VIEW_NAME, TaskbarState.empty());
    }
}
