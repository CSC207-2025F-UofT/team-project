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
import java.util.function.Supplier;

/**
 * Reads a user's past solves from the MongoDB "solves" collection.
 * Document format (team-agreed, see MongoSolveDataAccessObject): { username, puzzleType, date, moves, solveTime }
 */
public class MongoPastTimesDataAccessObject implements ViewPastTimesDataAccessInterface {

    private static final String USERNAME = "username";
    private static final String PUZZLE_TYPE = "puzzleType";
    private static final String DATE = "date";
    private static final String MOVES = "moves";
    private static final String SOLVE_TIME = "solveTime";

    private final MongoCollection<Document> solves;
    private final Supplier<String> currentUsername;

    /**
     * @param currentUsername returns the logged-in username, or null if nobody is logged in
     *                        (need to use the user DAO's getCurrentUsername)
     */
    public MongoPastTimesDataAccessObject(Supplier<String> currentUsername) {
        this(currentUsername, MongoConnection.getDatabase().getCollection(MongoConnection.SOLVES));
    }

    MongoPastTimesDataAccessObject(Supplier<String> currentUsername, MongoCollection<Document> solves) {
        this.currentUsername = currentUsername;
        this.solves = solves;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername.get();
    }

    @Override
    public List<Solve> getSolvesByUser(String username) {
        List<Solve> userSolves = new ArrayList<>();
        for (Document doc : solves.find(Filters.eq(USERNAME, username))) {
            Scramble scramble = new Scramble(
                    PuzzleType.valueOf(doc.getString(PUZZLE_TYPE)),
                    LocalDate.parse(doc.getString(DATE)),
                    doc.getString(MOVES));
            Number solveTime = doc.get(SOLVE_TIME, Number.class);
            userSolves.add(new Solve(doc.getString(USERNAME), scramble, solveTime.longValue()));
        }
        return userSolves;
    }
}
