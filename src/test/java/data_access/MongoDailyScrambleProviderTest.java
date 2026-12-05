package data_access;

import com.mongodb.client.MongoCollection;
import entity.PuzzleType;
import entity.Scramble;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DailyScrambleProvider;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MongoDailyScrambleProviderTest {

    private static final String TEST_COLLECTION = "dailyScrambles_test";
    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);

    private MongoCollection<Document> collection;
    private CountingGenerator generator;

    @BeforeEach
    void setUp() {
        String uri = System.getenv(MongoConnection.URI_ENV_VAR);
        Assumptions.assumeTrue(uri != null && !uri.isBlank(),
                "MONGODB_URI is not set; skipping Mongo tests");

        collection = MongoConnection.getDatabase().getCollection(TEST_COLLECTION);
        collection.drop();
        generator = new CountingGenerator();
    }

    @AfterEach
    void tearDown() {
        if (collection != null) {
            collection.drop();
        }
    }

    @Test
    void generatesAndStoresScrambleWhenNoneStored() {
        MongoDailyScrambleProvider provider = new MongoDailyScrambleProvider(collection, generator);

        Scramble scramble = provider.getDailyScramble(PuzzleType.THREE, DATE);

        assertEquals("moves-1", scramble.getMoves());
        assertEquals(PuzzleType.THREE, scramble.getPuzzleType());
        assertEquals(DATE, scramble.getDate());
        assertEquals(1, collection.countDocuments());
        assertEquals(1, generator.calls);
    }

    @Test
    void returnsStoredScrambleWithoutGeneratingAgain() {
        // Two providers stand in for two different users' clients.
        new MongoDailyScrambleProvider(collection, generator).getDailyScramble(PuzzleType.THREE, DATE);
        Scramble second = new MongoDailyScrambleProvider(collection, generator)
                .getDailyScramble(PuzzleType.THREE, DATE);

        assertEquals("moves-1", second.getMoves());
        assertEquals(1, generator.calls);
        assertEquals(1, collection.countDocuments());
    }

    @Test
    void differentPuzzleTypesAndDatesGetDifferentScrambles() {
        MongoDailyScrambleProvider provider = new MongoDailyScrambleProvider(collection, generator);

        Scramble three = provider.getDailyScramble(PuzzleType.THREE, DATE);
        Scramble two = provider.getDailyScramble(PuzzleType.TWO, DATE);
        Scramble tomorrow = provider.getDailyScramble(PuzzleType.THREE, DATE.plusDays(1));

        assertNotEquals(three.getMoves(), two.getMoves());
        assertNotEquals(three.getMoves(), tomorrow.getMoves());
        assertEquals(3, collection.countDocuments());
    }

    @Test
    void usesOtherClientsScrambleWhenItWasStoredFirst() {
        // While this client is generating, "another client" stores its scramble first.
        DailyScrambleProvider racingGenerator = (puzzleType, date) -> {
            collection.insertOne(new Document("date", date.toString())
                    .append("puzzleType", puzzleType.name())
                    .append("moves", "other-client-moves"));
            return new Scramble(puzzleType, date, "my-moves");
        };
        MongoDailyScrambleProvider provider = new MongoDailyScrambleProvider(collection, racingGenerator);

        Scramble scramble = provider.getDailyScramble(PuzzleType.THREE, DATE);

        assertEquals("other-client-moves", scramble.getMoves());
        assertEquals(1, collection.countDocuments());
    }

    /** Returns "moves-1", "moves-2", ... and counts how often it was asked. */
    private static class CountingGenerator implements DailyScrambleProvider {
        int calls = 0;

        @Override
        public Scramble getDailyScramble(PuzzleType puzzleType, LocalDate date) {
            calls++;
            return new Scramble(puzzleType, date, "moves-" + calls);
        }
    }

}
