package use_case.load_question;

import entity.Question;

/**
 * The Interactor for the LoadQuestion use case which carries out the primary logic for the use case
 */
public class LoadQuestionInteractor implements LoadQuestionInputBoundary {
    private final LoadQuestionDataAccessInterface questionDataAccessObject;
    private final LoadQuestionOutputBoundary loadQuestionPresenter;

    public LoadQuestionInteractor(LoadQuestionDataAccessInterface loadQuestionDataAccessInterface,
                                  LoadQuestionOutputBoundary loadQuestionOutputBoundary){
        this.questionDataAccessObject = loadQuestionDataAccessInterface;
        this.loadQuestionPresenter = loadQuestionOutputBoundary;
    }

    /**
     * Execute the use case
     */
    @Override
    public void execute() {
        // Check whether there is an available question that has not been used yet
        if (!questionDataAccessObject.existsUnusedQuestion()) {
            // No question is available, so exit the use case with an error message
            loadQuestionPresenter.prepareFailView("No unused questions available");
        }
        else {
            // There is an available question, so load it and successfully exit the use case
            final Question nextQuestion = questionDataAccessObject.getNextQuestion();

            final LoadQuestionOutputData outputData = new LoadQuestionOutputData(
                    nextQuestion.getQuestionText(), nextQuestion.getAnswerCount(), nextQuestion.getAnswerPoints());
            this.loadQuestionPresenter.prepareSuccessView(outputData);
        }
    }
}
