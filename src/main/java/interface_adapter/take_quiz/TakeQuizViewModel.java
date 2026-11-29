package interface_adapter.take_quiz;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class TakeQuizViewModel {
    public static final String VIEW_NAME = "take quiz";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    // Answers given so far
    private List<Integer> chosenIndices = List.of();

    // Question Screen
    private String progressText = "";
    private int answeredCount;
    private int totalQuestions;
    private String questionText = "";
    private List<String> optionTexts = List.of();
    private boolean lastQuestion;

    // Result screen
    private boolean showingResult;
    private String matchedLibraryId;
    private String matchedLibraryName = "";
    private String matchedLibraryDescription = "";


    private String error;

    public List<Integer> getChosenIndices() {
        return chosenIndices;
    }

    public void setChosenIndices(List<Integer> chosenIndices) {
        this.chosenIndices = chosenIndices;
    }

    public String getProgressText() {
        return progressText;
    }

    public void setProgressText(String progressText) {
        this.progressText = progressText;
    }

    public int getAnsweredCount() {
        return answeredCount;
    }

    public void setAnsweredCount(int answeredCount) {
        this.answeredCount = answeredCount;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public List<String> getOptionTexts() {
        return optionTexts;
    }

    public void setOptionTexts(List<String> optionTexts) {
        this.optionTexts = optionTexts;
    }

    public boolean isLastQuestion() {
        return lastQuestion;
    }

    public void setLastQuestion(boolean lastQuestion) {
        this.lastQuestion = lastQuestion;
    }

    public boolean isShowingResult() {
        return showingResult;
    }

    public void setShowingResult(boolean showingResult) {
        this.showingResult = showingResult;
    }

    /** The library's name. */
    public String getMatchedLibraryId() {
        return matchedLibraryId;
    }

    public void setMatchedLibraryId(String matchedLibraryId) {
        this.matchedLibraryId = matchedLibraryId;
    }

    /** The library's display name.*/
    public String getMatchedLibraryName() {
        return matchedLibraryName;
    }

    public void setMatchedLibraryName(String matchedLibraryName) {
        this.matchedLibraryName = matchedLibraryName;
    }

    public String getMatchedLibraryDescription() {
        return matchedLibraryDescription;
    }

    public void setMatchedLibraryDescription(String matchedLibraryDescription) {
        this.matchedLibraryDescription = matchedLibraryDescription;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    /** Listening view. */
    public void firePropertyChanged() {
        support.firePropertyChange("state", null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
