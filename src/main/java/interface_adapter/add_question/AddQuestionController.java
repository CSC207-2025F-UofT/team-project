package interface_adapter.add_question;

import use_case.add_question.AddQuestionInputBoundary;
import use_case.add_question.AddQuestionInputData;

import java.util.List;

public class AddQuestionController {
    private final AddQuestionInputBoundary addQuestionInteractor;

    public AddQuestionController(AddQuestionInputBoundary addQuestionInteractor) {
        this.addQuestionInteractor = addQuestionInteractor;
    }

    /**
     * Executes the Add Question use case with the provided data
     * @param questionText the main text of the question
     * @param primaryAnswers the list of primary answer strings
     * @param scores the list of point values corresponding to each answer
     * @param acceptedVariants the list of accepted variants for each answer
     */
    public void execute(String questionText,
                        List<String> primaryAnswers,
                        List<Integer> scores,
                        List<List<String>> acceptedVariants) {
        final AddQuestionInputData inputData = new AddQuestionInputData(questionText, primaryAnswers, scores, acceptedVariants);
        addQuestionInteractor.execute(inputData);
    }

}
