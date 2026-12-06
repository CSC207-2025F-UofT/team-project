package use_case.question_input;
import entity.*;

/**
 * Question input interactor
 */
public class QuestionInputInteractor implements QuestionInputInputBoundary {
    private final QuestionInputDataAccessInterface questionInputDataAccess;
    private final QuestionInputOutputBoundary  questionInputPresenter;

    /**
     * Creates the Question Input Interactor.
     * @param questionInputDataAccess the data access object that holds the board and rounds
     * @param questionInputPresenter the presenter to send the result to
     */
    public QuestionInputInteractor(QuestionInputDataAccessInterface questionInputDataAccess,
                                   QuestionInputOutputBoundary questionInputPresenter) {
        this.questionInputDataAccess = questionInputDataAccess;
        this.questionInputPresenter = questionInputPresenter;
    }

    /**
     * Checks a guess against the current question. Fails if the team already has 3 wrong guesses,
     * the guess is null or blank, or the game is over. Otherwise awards points for a correct guess,
     * or adds a wrong guess to the count.
     * @param questionInputInputData the guess to check
     */
    @Override
    public void execute(QuestionInputInputData questionInputInputData) {
        final RoundRecord currentRound = questionInputDataAccess.getCurrentRound();
        final String guess = questionInputInputData.getGuessText();
        final Board currentBoard = questionInputDataAccess.getCurrentBoard();
        final Question currentQuestion = currentBoard.getCurrentQuestion();
        final Team currentTeam = currentBoard.getActiveTeam();
        boolean correct = false;
        int points_gained = 0;

        // Idk which will actually happen but just to be safe im also putting this cause im pretty sure it could be null
        if (guess == null) {
            questionInputPresenter.prepareFailView("Guess is null");
            return;
        }

        if (guess.isBlank()) {
            questionInputPresenter.prepareFailView("No input");
            return;
        }

        if (currentRound != null && currentRound.getRoundNumber() >= 8 && !currentRound.getQuestionText().equals(currentQuestion.getQuestionText())) {
            questionInputPresenter.prepareFailView("The game is now over");
            return;
        }

        // First guess on a new question. Otherwise log input still on previous question
        // wronng count shouldnt carry over
        if (currentRound == null || !currentRound.getQuestionText().equals(currentQuestion.getQuestionText())) {
            currentBoard.setWrongCount(0);
        }

        if (currentBoard.getWrongCount() >= 3) {
            questionInputPresenter.prepareFailView("3 wrong guesses reached, load a new question you fool!");
            return;
        }

        points_gained = currentQuestion.verifyAnswer(guess);

        if (points_gained > 0) {
            correct = true;
            currentTeam.addPoints(points_gained);
        }

        if (points_gained == 0) {
            currentBoard.setWrongCount(currentBoard.getWrongCount() + 1);

            // 3 strikes.  other team takes over.
            // I think
            if (currentBoard.getWrongCount() >= 3) {
                currentBoard.changeActiveTeam();
            }
        }

        QuestionInputOutputData questionInputOutputData = new QuestionInputOutputData(correct, points_gained,
                currentQuestion.getAnswerIndex(guess), currentTeam.getName(), currentQuestion.getQuestionText(), guess);
        questionInputPresenter.prepareSuccessView(questionInputOutputData);
    }
}
