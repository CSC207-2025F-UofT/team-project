package interface_adapter.associate_pdf_to_paper;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the AssociatePdfToPaper View.
 */
public class AssociatePdfToPaperViewModel {
    public static final String VIEW_NAME = "attach pdf";
    private final List<AssociatePdfToPaperViewModelListener> listeners = new ArrayList<>();
    private AssociatePdfToPaperState state = new AssociatePdfToPaperState();

    public AssociatePdfToPaperState getState() {
        return state;
    }

    public void setState(AssociatePdfToPaperState state) {
        this.state = state;
    }

    public void addListener(AssociatePdfToPaperViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (AssociatePdfToPaperViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}