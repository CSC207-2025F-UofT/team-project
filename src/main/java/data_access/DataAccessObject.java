//package data_access;
//
//import entity.*;
//import use_case.add_question.AddQuestionDataAccessInterface;
//import use_case.load_question.LoadQuestionDataAccessInterface;
//import use_case.log_input.LogInputDataAccessInterface;
//import use_case.question_input.QuestionInputDataAccessInterface;
//import use_case.start_game.StartGameDataAccessInterface;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class DataAccessObject implements LoadQuestionDataAccessInterface, StartGameDataAccessInterface, QuestionInputDataAccessInterface, LogInputDataAccessInterface, AddQuestionDataAccessInterface {
//    // TRUE IMPLEMENTATION NOT ABLE TO BE USED YET
//    // private Board currentBoard
//
//    // TEMPORARY IMPLEMENTATION FOR TESTING PURPOSES
//    private Board currentBoard = new Board(getNextQuestion(), new Team("Team 1"), new Team("Team 2"));
//
//    private RoundRecord roundRecord = null;
//    // TODO: gameRecord is null and nothing is ever added to it, so every old round is lost when a new one starts.
//    //  Initialise it to new ArrayList<>() and add the new round to it inside setCurrentRoundRecord
//    private ArrayList gameRecord = new ArrayList();
//
//    // TEMPORARY IMPLEMENTATION FOR TESTING PURPOSES
//    @Override
//    public boolean existsUnusedQuestion() {
//        return false;
//    }
//
//    // TEMPORARY IMPLEMENTATION FOR TESTING PURPOSES
//    @Override
//    public Question getNextQuestion() {
//        List<Answer> answers = new ArrayList<>();
//        answers.add(new Answer("Balloon", null, 44));
//        answers.add(new Answer("Tire", null, 25));
//        answers.add(new Answer("Beach ball", null, 10));
//        answers.add(new Answer("Ego", null, 7));
//        answers.add(new Answer("Raft", null, 5));
//        return new Question("Name something that can be inflated or deflated", answers);
//    }
//
//    // TODO: Implement StartGame use case functions
//    @Override
//    public boolean teamExists(String teamName){
//        return false;
//    }
//
//    @Override
//    public Team getTeam(String teamName){
//        return new Team("TEMP.");
//    }
//
//    @Override
//    public Board getCurrentBoard() {
//        return currentBoard;
//    }
//
//    @Override
//    public void setCurrentRoundRecord(RoundRecord roundRecord) {
//        this.roundRecord = roundRecord;
//        this.gameRecord.add(roundRecord);
//    }
//
//    @Override
//    public RoundRecord getCurrentRoundRecord() {
//        return roundRecord;
//    }
//    //TODO: Implement AddQuestion use case functions
//    @Override
//    public boolean questionExists(String questionText) {
//        return false;
//    }
//
//    @Override
//    public void saveQuestion(Question question) {
//    }
//}
