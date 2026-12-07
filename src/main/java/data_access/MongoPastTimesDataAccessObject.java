package data_access;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import org.bson.Document;
import use_case.view_past_times.ViewPastTimesDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Reads a user's past solves from the solves collection. */
public class MongoPastTimesDataAccessObject implements ViewPastTimesDataAccessInterface {

    private String currentUsername;

    /** Set the logged-in user */
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public List<Solve> getSolvesByUser(String username) {
        List<Solve> userSolves = new ArrayList<>();

        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(MongoConnection.SOLVES);

        for (Document document : collection.find(Filters.eq("username", username))) {
            Document scrambleDocument = document.get("scramble", Document.class);

            PuzzleType puzzleType = PuzzleType.valueOf(scrambleDocument.getString("puzzleType"));
            LocalDate date = LocalDate.parse(scrambleDocument.getString("date"));
            String moves = scrambleDocument.getString("moves");
            Number solveTime = document.get("solveTime", Number.class);

            Scramble scramble = new Scramble(puzzleType, date, moves);
            userSolves.add(new Solve(username, scramble, solveTime.longValue()));
        }

        return userSolves;
    }
}
