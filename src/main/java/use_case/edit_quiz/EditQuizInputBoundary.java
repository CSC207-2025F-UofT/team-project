package use_case.edit_quiz;

/**
 *Changes are made to a draft, nothing reaches Take quiz until save() is called.
 */

public interface EditQuizInputBoundary {

    void loadQuiz();

    /** Replaces one question (its text, options and weights) with the given content. */
    void updateQuestion(EditQuizInputData inputData);

    /** Adds a blank question with two options after the given question. */
    void addQuestionAfter(int questionIndex);

    void removeQuestion(int questionIndex);

    void undo();

    void save();
}
