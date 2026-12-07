package use_case.add_question;

import entity.Answer;
import entity.Question;
import java.util.ArrayList;
import java.util.List;

/**
 * Interactor for the Add Question Use Case.
 */
public class AddQuestionInteractor implements AddQuestionInputBoundary {
    private final AddQuestionDataAccessInterface dataAccess;
    private final AddQuestionOutputBoundary presenter;

    private static final int MAX_QUESTIONS = 8;
    private static final int REQUIRED_ANSWERS = 8;
    private int questionsAdded = 0;

    /**
     * Constructs an AddQuestionInteractor with the given data access and presenter.
     *
     * @param dataAccess the data access interface for saving and checking questions.
     * @param presenter the output boundary for presenting results.
     */
    public AddQuestionInteractor(AddQuestionDataAccessInterface dataAccess,
                                 AddQuestionOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(AddQuestionInputData inputData) {
        final String questionText = inputData.getQuestionText();
        final List<String> primaryAnswers = inputData.getPrimaryAnswers();
        final List<Integer> scores = inputData.getScores();
        final List<List<String>> variants = inputData.getAcceptedVariants();
        final List<Answer> answersList = new ArrayList<>();

        // Enforce maximum number of questions per game
        if (questionsAdded >= MAX_QUESTIONS) {
            presenter.prepareFailView("Maximum limit of " + MAX_QUESTIONS + " questions reached.");
            return;
        }

        // Ensure question text is non-null and non-blank
        if (questionText == null || questionText.trim().isEmpty()) {
            presenter.prepareFailView("Question text cannot be empty.");
            return;
        }

        if (primaryAnswers == null || primaryAnswers.size() != REQUIRED_ANSWERS) {
            presenter.prepareFailView("Exactly " + REQUIRED_ANSWERS + " answers must be provided.");
            return;
            }

            // Ensure all input lists align in length
            if (primaryAnswers.size() != scores.size() || primaryAnswers.size() != variants.size()) {
                presenter.prepareFailView("Answer lists, scores, and variants must have matching sizes.");
                return;
            }

            // Prevent duplicate questions from being added to the databse.
            if (dataAccess.questionExists(questionText.trim())) {
                presenter.prepareFailView("This question already exists in the question bank.");
                return;
            }

            // Validate each answer and construct Answer entities
            int totalScore = 0;
            final List<String> seenTerms = new ArrayList<>();

            for (int i = 0; i < primaryAnswers.size(); i++) {
                String ansText = primaryAnswers.get(i);
                int score = scores.get(i);

                if (ansText == null || ansText.trim().isEmpty()) {
                    presenter.prepareFailView("Answer text cannot be empty.");
                    return;
                }
                if (score <= 0) {
                    presenter.prepareFailView("Each answer must have a positive score.");
                    return;
                }

                List<String> varList = variants.get(i);

                String normalizedPrimary = ansText.trim().toLowerCase();
                if (seenTerms.contains(normalizedPrimary)) {
                    presenter.prepareFailView("Duplicate answer or variant conflict: \""
                            + ansText.trim() + "\" is already used.");
                    return;
                }
                seenTerms.add(normalizedPrimary);

                if (varList != null) {
                    for (String var : varList) {
                        if (var != null && !var.trim().isEmpty()) {
                            String normalizedVar = var.trim().toLowerCase();
                            if (seenTerms.contains(normalizedVar)) {
                                presenter.prepareFailView("Duplicate answer or variant conflict: \""
                                        + var.trim() + "\" is already used.");
                                return;
                            }
                            seenTerms.add(normalizedVar);
                        }
                    }
                }

                totalScore += score;
                answersList.add(new Answer(ansText.trim(), varList, score));
            }

            // Create the Question entity and update the count
            if (totalScore != 100) {
                presenter.prepareFailView("Total points for all answers must equal 100. Current total: " + totalScore);
                return;
            }

            final Question newQuestion = new Question(questionText.trim(), answersList);
            dataAccess.saveQuestion(newQuestion);
            questionsAdded++;

            final AddQuestionOutputData outputData = new AddQuestionOutputData(
                    newQuestion.getQuestionText(),
                    answersList.size(),
                    "Question successfully added and saved!",
                    questionsAdded
            );
            presenter.prepareSuccessView(outputData);
    }
}