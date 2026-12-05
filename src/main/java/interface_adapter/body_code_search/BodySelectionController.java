package interface_adapter.body_code_search;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.SelectedBody;

import java.util.Objects;

/** Commits a selected search result to the main logged-in view model. */
public class BodySelectionController {
    private final LoggedInViewModel mainViewModel;

    /** Creates a controller for the main view model that owns the committed selection. */
    public BodySelectionController(LoggedInViewModel mainViewModel) {
        this.mainViewModel = Objects.requireNonNull(mainViewModel, "mainViewModel must not be null");
    }

    /** Stores a body's ID and display name, preserving the rest of the main view state. */
    public void confirmSelection(String id, String nameOrDesignation) {
        LoggedInState updatedState = new LoggedInState(mainViewModel.getState());
        updatedState.setSelectedBody(new SelectedBody(id, nameOrDesignation));
        mainViewModel.setState(updatedState);
        mainViewModel.notifyStateChanged();
    }
}