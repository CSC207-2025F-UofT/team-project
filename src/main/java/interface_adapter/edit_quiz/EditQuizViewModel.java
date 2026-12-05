package interface_adapter.edit_quiz;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * The Edit quiz screen shows: the whole draft, whether undo is possible,
 * a message (after saving) or an error.
 */
public class EditQuizViewModel {
    public static final String VIEW_NAME = "edit quiz";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    // The draft
    private String title = "";
    private List<String> libraryNames = List.of();
    private List<String> questionTexts = List.of();
    private List<List<String>> optionTexts = List.of();
    private List<List<List<Integer>>> weights = List.of();
    private int minOptions;
    private int maxOptions;
    private boolean canUndo;
    private boolean unsavedChanges;

    // Feedback for the user
    private String message;
    private String error;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /** The libraries, in the order used for every row of weights. */
    public List<String> getLibraryNames() {
        return libraryNames;
    }

    public void setLibraryNames(List<String> libraryNames) {
        this.libraryNames = libraryNames;
    }

    public int getQuestionCount() {
        return questionTexts.size();
    }

    public List<String> getQuestionTexts() {
        return questionTexts;
    }

    public void setQuestionTexts(List<String> questionTexts) {
        this.questionTexts = questionTexts;
    }

    /** optionTexts.get(q) are the options of question q. */
    public List<List<String>> getOptionTexts() {
        return optionTexts;
    }

    public void setOptionTexts(List<List<String>> optionTexts) {
        this.optionTexts = optionTexts;
    }

    /** weights.get(q).get(o).get(l) is the points option o of question q gives library l. */
    public List<List<List<Integer>>> getWeights() {
        return weights;
    }

    public void setWeights(List<List<List<Integer>>> weights) {
        this.weights = weights;
    }

    public int getMinOptions() {
        return minOptions;
    }

    public void setMinOptions(int minOptions) {
        this.minOptions = minOptions;
    }

    public int getMaxOptions() {
        return maxOptions;
    }

    public void setMaxOptions(int maxOptions) {
        this.maxOptions = maxOptions;
    }

    public boolean canUndo() {
        return canUndo;
    }

    public void setCanUndo(boolean canUndo) {
        this.canUndo = canUndo;
    }

    public boolean hasUnsavedChanges() {
        return unsavedChanges;
    }

    public void setUnsavedChanges(boolean unsavedChanges) {
        this.unsavedChanges = unsavedChanges;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    /** Tells the listening view to redraw. */
    public void firePropertyChanged() {
        support.firePropertyChange("state", null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}

