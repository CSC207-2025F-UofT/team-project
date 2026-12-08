package data_access;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import entity.PuzzleType;
import entity.Scramble;
import org.bson.Document;
import org.bson.conversions.Bson;
import use_case.DailyScrambleProvider;

import java.time.LocalDate;


/**
 * Supplies the daily scramble from the MongoDB "dailyScrambles" collection, so every user
 * gets the same scramble for a given puzzle on a given day.
 *
 * If no scramble is stored yet, the first client to ask generates one with the wrapped
 * generator (e.g. TNoodleScrambleProvider) and stores it.
 *
 * Document format (team-agreed): { date, puzzleType, moves }
 * - date: "yyyy-MM-dd" string
 * - puzzleType: the PuzzleType enum's name(), e.g. "THREE"
 * Unique index on (date, puzzleType).
 */
public class MongoDailyScrambleProvider implements DailyScrambleProvider {
    private static final String DATE = "date";
    private static final String PUZZLE_TYPE = "puzzleType";
    private static final String MOVES = "moves";

    private final MongoCollection<Document> dailyScrambles;
    private final DailyScrambleProvider generator;

    /**
     * @param generator creates a new scramble when none is stored yet for that day
     */
    public MongoDailyScrambleProvider(DailyScrambleProvider generator) {
        this(MongoConnection.getDatabase().getCollection(MongoConnection.DAILY_SCRAMBLES), generator);
    }

    MongoDailyScrambleProvider(MongoCollection<Document> dailyScrambles, DailyScrambleProvider generator) {
        this.dailyScrambles = dailyScrambles;
        this.generator = generator;

        dailyScrambles.createIndex(
                Indexes.ascending(DATE, PUZZLE_TYPE),
                new IndexOptions().unique(true));
    }

    @Override
    public Scramble getDailyScramble(PuzzleType puzzleType, LocalDate date) {
        Scramble stored = find(puzzleType, date);
        if (stored != null) {
            return stored;
        }

        Scramble generated = generator.getDailyScramble(puzzleType, date);
        if (generated == null) {
            throw new IllegalStateException(
                    "Scramble generator returned no scramble for " + puzzleType + " on " + date);
        }

        Document doc = new Document(DATE, date.toString())
                .append(PUZZLE_TYPE, puzzleType.name())
                .append(MOVES, generated.getMoves());
        try {
            dailyScrambles.insertOne(doc);
            return new Scramble(puzzleType, date, generated.getMoves());
        } catch (MongoWriteException e) {
            if (e.getError().getCategory() != ErrorCategory.DUPLICATE_KEY) {
                throw e;
            }
            // Another client stored today's scramble first: use theirs so everyone matches.
            return find(puzzleType, date);
        }
    }

    /** @return the stored scramble for that puzzle and date, or null if there is none */
    private Scramble find(PuzzleType puzzleType, LocalDate date) {
        Bson filter = Filters.and(
                Filters.eq(DATE, date.toString()),   // yyyy-MM-dd
                Filters.eq(PUZZLE_TYPE, puzzleType.name()));

        Document doc = dailyScrambles.find(filter).first();
        if (doc == null) {
            return null;
        }
        return new Scramble(puzzleType, date, doc.getString(MOVES));
    }

}
