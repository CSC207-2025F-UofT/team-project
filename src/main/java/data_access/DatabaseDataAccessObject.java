package data_access;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import entity.*;
import use_case.add_question.AddQuestionDataAccessInterface;
import use_case.load_question.LoadQuestionDataAccessInterface;
import use_case.log_input.LogInputDataAccessInterface;
import use_case.question_input.QuestionInputDataAccessInterface;
import use_case.start_game.StartGameDataAccessInterface;
import use_case.track_score.TrackScoreDataAccessInterface;

import java.util.ArrayList;

// TODO: the round record and board are still stored in memory. this is the easiest choice because they are very often
// TODO: mutated and store complicated nested data. I think we should have a choice to push everything to the database
// TODO: for permanent storage at the end of the game, rather than constantly updating it.

public class DatabaseDataAccessObject implements AddQuestionDataAccessInterface, LoadQuestionDataAccessInterface, LogInputDataAccessInterface, QuestionInputDataAccessInterface, StartGameDataAccessInterface, TrackScoreDataAccessInterface {
    MongoClient mongoClient;
    MongoDatabase database;
    MongoCollection<Document> questionCollection;
    MongoCollection<Document> teamCollection;

    private final Board currentBoard = new Board();
    private final ArrayList<RoundRecord> gameRecord = new ArrayList<>();

    String team1Name;
    String team2Name;

    public DatabaseDataAccessObject() {
        String uri = System.getenv("DATABASE_URI");

        try {
            this.mongoClient = MongoClients.create(uri);
            this.database = mongoClient.getDatabase("FamilyFeud");
            this.questionCollection = this.database.getCollection("questions");
            this.teamCollection = this.database.getCollection("teams");
        }
        catch (Exception e) {
            // TODO: figure out what to do when database connection fails.
        }
    }

    // Methods from AddQuestionDataAccessInterface
    @Override
    public boolean questionExists(String questionText) {
        return questionCollection.find(Filters.eq("question text", questionText)).first() != null;
    }

    @Override
    public void saveQuestion(Question question) {
        Document questionToSave = new Document("question text", question.getQuestionText());
        questionToSave.append("used", false);
        questionToSave.append("answer count", question.getCorrectAnswers().size());
        for (int i = 0; i < question.getCorrectAnswers().size(); i++){
            Answer answer = question.getCorrectAnswers().get(i);
            questionToSave.append("primary answer (" + i + ")", answer.getPrimaryAnswer());
            questionToSave.append("score (" + i + ")", answer.getScore());
            questionToSave.append("accepted variants (" + i + ")", answer.getAcceptedVariants());
        }
        this.questionCollection.insertOne(questionToSave);
    }


    // Methods from LoadQuestionDataAccessInterface
    @Override
    public boolean existsUnusedQuestion() {
        return questionCollection.find(Filters.eq("used", false)).first() != null;
    }

    @Override
    public Question getNextQuestion() {
        // retrieve the question
        Document nextQuestion = questionCollection.find(Filters.eq("used", false)).first();

        // update question to 'used'
        questionCollection.updateOne(Filters.eq("question text", nextQuestion.getString("question text")), Updates.set("used", true));

        // create and return question entity
        QuestionBuilder questionBuilder = new QuestionBuilder();
        questionBuilder = questionBuilder.setQuestionText(nextQuestion.getString("question text"));
        for (int i = 0; i < nextQuestion.getInteger("answer count"); i++) {
            questionBuilder = questionBuilder.addAnswer(
                    nextQuestion.getString("primary answer (" + i + ")"),
                    nextQuestion.getList("accepted variants (" + i + ")", String.class),
                    nextQuestion.getInteger("score (" + i + ")")
            );
        }
        Question question = questionBuilder.toQuestion();
        this.currentBoard.setCurrentQuestion(question);
        return question;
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
        return teamCollection.find(Filters.eq("name", teamName)).first() != null;
    }

    @Override
    public Team getTeam(String teamName) {
        // retrieve the team
        Document teamDocument = teamCollection.find(Filters.eq("name", teamName)).first();

        // create and return team entity
        Team team = new Team(teamDocument.getString("name"));
        team.addPoints(teamDocument.getInteger("score"));

        return team;
    }

    @Override
    public void setTeams(String team1, String team2) {
        // save the names of the current active teams to be accessed later
        this.team1Name = team1;
        this.team2Name = team2;

        // only initialize new teams in the database if they do not already exist
        if (!this.teamExists(team1)) {
            Document team1Document = new Document("name", this.team1Name).append("score", 0);
            this.teamCollection.insertOne(team1Document);
        }
        if (!this.teamExists(team2)) {
            Document team2Document = new Document("name", this.team2Name).append("score", 0);
            this.teamCollection.insertOne(team2Document);
        }
        this.currentBoard.setTeam1(this.getTeam(team1));
        this.currentBoard.setTeam2(this.getTeam(team2));
    }

    public Team findTeam(String teamName) {
        final Team teamOne = this.currentBoard.getTeam(1);
        final Team teamTwo = this.currentBoard.getTeam(2);

        if (teamOne != null && teamName.equals(teamOne.getName())) {
            return teamOne;
        }
        if (teamTwo != null && teamName.equals(teamTwo.getName())) {
            return teamTwo;
        }
        return null;
    }

    @Override
    public void saveTeam(Team team) {
        this.teamCollection.updateOne(
                Filters.eq("name", team.getName()),
                Updates.set("score", team.getScore())
        );
    }
}
