package interface_adapter.midterm;

import interface_adapter.ViewModel;

/**
 * The view model behind the midterm screen. The MidtermPresenter changes
 * its state and the MidtermView listens for the changes.
 */
public class MidtermViewModel extends ViewModel<MidtermState> {

    public static final String VIEW_NAME = "midterm";

    public MidtermViewModel() {
        super(VIEW_NAME);
        setState(new MidtermState());
    }
}
