package interface_adapter.intro;

import interface_adapter.ViewModel;

/**
 * The view model behind the intro screen. The ViewIntroPresenter changes
 * its state and the IntroView listens for the changes.
 */
public class IntroViewModel extends ViewModel<IntroState> {

    public static final String VIEW_NAME = "intro";

    public IntroViewModel() {
        super(VIEW_NAME);
        setState(new IntroState());
    }
}
