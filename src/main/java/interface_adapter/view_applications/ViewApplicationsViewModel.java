package interface_adapter.view_applications;

import interface_adapter.ViewModel;

/**
 * Holds the state of the admin applications view.
 */
public class ViewApplicationsViewModel
        extends ViewModel<ViewApplicationsState> {

    public static final String VIEW_NAME = "admin applications";

    public ViewApplicationsViewModel() {
        super(VIEW_NAME);
        setState(new ViewApplicationsState());
    }
}
