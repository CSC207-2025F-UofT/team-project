package interface_adapter.save_paper;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the SavePaper View.
 */
public class SavePaperViewModel {
    public static final String VIEW_NAME = "save paper";
    private final List<SavePaperViewModelListener> listeners = new ArrayList<>();
    private SavePaperState state = new SavePaperState();

    /**
     * Receives the papers returned by user story 1. Call on the Swing event thread.
     */
    public void setSearchResults(java.util.List<entity.Paper> papers) {
        state.setPapers(papers);
        state.setMessage("");
        notifyStateChanged();
    }

    public SavePaperState getState() {
        return state;
    }

    public void setState(SavePaperState state) {
        this.state = state;
    }

    public void addListener(SavePaperViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SavePaperViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    // Retained for the existing console demos.
    public String getMessage() {
        return state.getMessage();
    }

    public void setMessage(String message) {
        state.setMessage(message);
    }
}
