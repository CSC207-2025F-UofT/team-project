package interface_adapter.review_application;

import interface_adapter.ViewModel;

/**
 * Holds the state of the application review result.
 */
public class ReviewApplicationViewModel extends ViewModel<ReviewApplicationState> {

    public ReviewApplicationViewModel() {
        super("review application");
        setState(new ReviewApplicationState());
    }
}