package data_access;

import com.mongodb.client.MongoCollection;
import entity.PuzzleType;
import entity.Solve;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MongoPastTimesDataAccessObjectTest {

    private static final String TEST_COLLECTION = "solves_test";

    private MongoCollection<Document> collection;

    @BeforeEach
    void setUp() {
        String uri = System.getenv(MongoConnection.URI_ENV_VAR);
        Assumptions.assumeTrue(uri != null && !uri.isBlank(),
                "MONGODB_URI is not set; skipping Mongo tests");

        collection = MongoConnection.getDatabase().getCollection(TEST_COLLECTION);
        collection.drop();
    }

    @AfterEach
    void tearDown() {
        if (collection != null) {
            collection.drop();
        }
    }

    private static Document solveDocument(String username, PuzzleType puzzleType, String date, long solveTime) {
        return new Document("username", username)
                .append("puzzleType", puzzleType.name())
                .append("date", date)
                .append("moves", "R U R' U'")
                .append("solveTime", solveTime);
    }

    @Test
    void returnsOnlyThatUsersSolves() {
        collection.insertOne(solveDocument("jae", PuzzleType.THREE, "2026-12-01", 14230));
        collection.insertOne(solveDocument("jae", PuzzleType.TWO, "2026-12-02", 3000));
        collection.insertOne(solveDocument("tanish", PuzzleType.THREE, "2026-12-01", 9000));

        List<Solve> solves = new MongoPastTimesDataAccessObject(() -> "jae", collection).getSolvesByUser("jae");

        assertEquals(2, solves.size());
        for (Solve solve : solves) {
            assertEquals("jae", solve.getUsername());
        }
    }

    @Test
    void parsesEveryField() {
        collection.insertOne(solveDocument("jae", PuzzleType.FOUR, "2026-12-01", 83456));

        Solve solve = new MongoPastTimesDataAccessObject(() -> "jae", collection).getSolvesByUser("jae").get(0);

        assertEquals(PuzzleType.FOUR, solve.getScramble().getPuzzleType());
        assertEquals(LocalDate.of(2026, 12, 1), solve.getScramble().getDate());
        assertEquals("R U R' U'", solve.getScramble().getMoves());
        assertEquals(83456, solve.getSolveTime());
    }

    @Test
    void noSolves_returnsEmptyList() {
        assertTrue(new MongoPastTimesDataAccessObject(() -> "jae", collection).getSolvesByUser("jae").isEmpty());
    }

    @Test
    void getCurrentUsername_usesSupplier() {
        assertEquals("jae", new MongoPastTimesDataAccessObject(() -> "jae", collection).getCurrentUsername());
        assertNull(new MongoPastTimesDataAccessObject(() -> null, collection).getCurrentUsername());
    }
}
