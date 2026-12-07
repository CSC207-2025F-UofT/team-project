package View.Questionaire;
import javax.swing.*;

public interface QuestionInterface<T> {
    String getId();
    String getPrompt();
    boolean isRequired();

    T getAnswer();
    void setAnswer(T answer);
    boolean isValid();

    // Builds and returns the Swing UI component for this specific question
    JPanel renderComponent();

    default boolean isAnswered() {
        T ans = getAnswer();
        return ans != null && !ans.toString().trim().isEmpty();
    }

    default String getValidationErrorMessage() {
        return isRequired() && !isAnswered()
                ? "Please answer: " + getPrompt()
                : "Invalid input for: " + getPrompt();
    }
}
