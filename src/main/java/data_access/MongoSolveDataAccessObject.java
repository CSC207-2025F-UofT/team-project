package data_access;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import org.bson.Document;
import org.bson.conversions.Bson;
import use_case.load_scramble.LoadScrambleDataAccessInterface;
import use_case.submit_solve.SubmitSolveDataAccessInterface;

import java.time.LocalDate;
import java.util.function.Supplier;

/**
 * Stores solves in the MongoDB "solves" collection.
 * Document format (team-agreed): { username, puzzleType, date, moves, solveTime }
 * - puzzleType: the PuzzleType enum's name(), e.g. "THREE"
 * - date: "yyyy-MM-dd" string
 * - solveTime: long, in milliseconds
 */
public class MongoSolveDataAccessObject
        implements LoadScrambleDataAccessInterface, SubmitSolveDataAccessInterface {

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
    public MongoSolveDataAccessObject(Supplier<String> currentUsername) {
        this.currentUsername = currentUsername;
        this.solves = MongoConnection.getDatabase().getCollection(MongoConnection.SOLVES);

        solves.createIndex(
                Indexes.ascending(USERNAME, PUZZLE_TYPE, DATE),
                new IndexOptions().unique(true));
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername.get();
    }

    @Override
    public Solve getSolve(String username, PuzzleType puzzleType, LocalDate date) {
        Bson filter = Filters.and(
                Filters.eq(USERNAME, username),
                Filters.eq(PUZZLE_TYPE, puzzleType.name()),
                Filters.eq(DATE, date.toString()));   // yyyy-MM-dd

        Document doc = solves.find(filter).first();
        if (doc == null) {
            return null;
        }
        Scramble scramble = new Scramble(
                PuzzleType.valueOf(doc.getString(PUZZLE_TYPE)),
                LocalDate.parse(doc.getString(DATE)),
                doc.getString(MOVES));
        return new Solve(doc.getString(USERNAME), scramble, doc.getLong(SOLVE_TIME));
    }

    @Override
    public void save(Solve solve) {
        Scramble scramble = solve.getScramble();
        Document doc = new Document(USERNAME, solve.getUsername())
                .append(PUZZLE_TYPE, scramble.getPuzzleType().name())
                .append(DATE, scramble.getDate().toString())
                .append(MOVES, scramble.getMoves())
                .append(SOLVE_TIME, solve.getSolveTime());
        solves.insertOne(doc);
    }
}