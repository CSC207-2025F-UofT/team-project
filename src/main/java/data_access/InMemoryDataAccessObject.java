package data_access;

import entity.*;
import use_case.add_question.AddQuestionDataAccessInterface;
import use_case.load_question.LoadQuestionDataAccessInterface;
import use_case.log_input.LogInputDataAccessInterface;
import use_case.question_input.QuestionInputDataAccessInterface;
import use_case.start_game.StartGameDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory implementation of the DAO for storing question data. This implementation is for testing purposes.
 */
public class InMemoryDataAccessObject implements AddQuestionDataAccessInterface, LoadQuestionDataAccessInterface, LogInputDataAccessInterface, QuestionInputDataAccessInterface, StartGameDataAccessInterface {
    private final List<Question> questions = new ArrayList<>();
    private final List<Boolean> questionUsed = new ArrayList<>();

    private final Board currentBoard = new Board();
    private final ArrayList<RoundRecord> gameRecord = new ArrayList<>();

    private Team team1 = null;
    private Team team2 = null;

    // Methods from AddQuestionDataAccessInterface
    @Override
    public boolean questionExists(String questionText) {
        for (Question question : questions) {
            if (question.getQuestionText().equals(questionText)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void saveQuestion(Question question) {
        this.questions.add(question);
        this.questionUsed.add(false);
    }


    // Methods from LoadQuestionDataAccessInterface
    @Override
    public boolean existsUnusedQuestion() {
        for (Boolean used : questionUsed) {
            if (!used) {
                // there is a question that has not been used
                return true;
            }
        }
        // all questions have been used
        return false;
    }

    @Override
    public Question getNextQuestion() {
        for (int i = 0; i < questionUsed.size(); i++) {
            if (!questionUsed.get(i)) {
                this.currentBoard.setCurrentQuestion(questions.get(i));

                questionUsed.set(i, true);
                return questions.get(i); // TODO: should this return a copy of the question instead?
            }
        }
        // program should never reach this point
        return null;
    }


    // Methods from LogInputDataAccessInterface
    @Override
    public RoundRecord getCurrentRoundRecord() {
        if (this.gameRecord.isEmpty()) {
            return null;
        }
        // return the latest round record in the game record.
        return this.gameRecord.get(this.gameRecord.size() - 1);
    }

    // SRP example here
    @Override
    public RoundRecord getCurrentRound() {
        if (this.gameRecord.isEmpty()) {
            return null;
        }
        // return the latest round record in the game record.
        return this.gameRecord.get(this.gameRecord.size() - 1);
    }

    @Override
    public void setCurrentRoundRecord(RoundRecord roundRecord) {
        this.gameRecord.add(roundRecord);
    }


    // Methods from QuestionInputDataAccessInterface
    @Override
    public Board getCurrentBoard() {
        return this.currentBoard;
    }


    // Methods from StartGameDataAccessInterface
    @Override
    public boolean teamExists(String teamName) {
        if (this.team1 != null && this.team1.getName().equals(teamName)) {
            return true;
        }
        if (this.team2 != null && this.team2.getName().equals(teamName)) {
            return true;
        }
        return false;
    }

    @Override
    public Team getTeam(String teamName) {
        if (this.team1 != null && this.team1.getName().equals(teamName)) {
            return this.team1;
        }
        if (this.team2 != null && this.team2.getName().equals(teamName)) {
            return this.team2;
        }
        // This should never happen, getTeam is only called when teamExists is true
        return null;
    }

    @Override
    public void setTeams(String team1, String team2) {
        this.team1 = new Team(team1);
        this.team2 = new Team(team2);
        this.currentBoard.setTeam1(this.team1);
        this.currentBoard.setTeam2(this.team2);
    }
}
