package interface_adapters.flashcard_generator;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the flashcard generator use case.
 */
@SuppressWarnings("CanBeFinal")
public class FlashcardGeneratorViewModel {

    @SuppressWarnings("unused")
    public static final String VIEW_NAME = "flashcard generator";
    @SuppressWarnings("FieldMayBeFinal")
    private FlashcardGeneratorState state;
    private final List<FlashcardGeneratorViewModelListener> listeners;

    public FlashcardGeneratorViewModel(){
        this.state = new FlashcardGeneratorState("", false);
        this.listeners = new ArrayList<>();

    }

// --Commented out by Inspection START (2026-11-30, 10:42 a.m.):
//    /**
//     * Sets the state for view model in flashcard generator use case
//     * @param state the state we set view model to
//     */
//    public void setState(FlashcardGeneratorState state){
//        this.state = state;
//
//    }
// --Commented out by Inspection STOP (2026-11-30, 10:42 a.m.)

    /**
     * Returns the state for view model in flashcard generator use case
     */
    public FlashcardGeneratorState getState(){
        return this.state;
    }

    /**
     * Add new listener to listeners in ViewModel
     */
    public void addListener(FlashcardGeneratorViewModelListener listener){
        listeners.add(listener);
    }

    /**
     * Notifies ViewModel that state changed
     */
    public void notifyStateChanged(){
        for (FlashcardGeneratorViewModelListener listener: listeners) {
            listener.stateChanged();
        }

    }
}
