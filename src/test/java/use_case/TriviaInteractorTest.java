package use_case;

import entity.Collectable;
import entity.Game;
import entity.ItemLock;
import entity.Room;
import entity.Trivia;
import entity.TriviaLock;
import entity.TriviaSpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TriviaInteractorTest {

    private Game game;
    private FakeTriviaSource source;
    private TriviaInteractor interactor;
    private GameOutputData output;

    @BeforeEach
    void setUp() {
        source = new FakeTriviaSource();

        // Create an API question lock
        TriviaLock questionLock = new TriviaLock(
                "question",
                "Test question",
                "Correct!",
                Optional.empty());

        ItemLock doorLock = new ItemLock(
                "door",
                "Test door",
                "Open!",
                Set.of("item"));

        Collectable item = new Collectable(
                "item", "Test item", "Test item.", false);

        Room room = new Room(
                "room", "Test room", "Test.",
                questionLock, doorLock,
                Optional.empty(),
                Map.of(),
                Map.of("item", item));

        game = new Game(
                "Test game", "Test.",
                Map.of("room", room), "room");

        interactor = new TriviaInteractor(
                new GameContext(game),
                source,
                new GameOutputAssembler(),
                data -> output = data);
    }

    @Test
    void testOpenTwice() {
        interactor.open("question");

        Trivia firstQuestion =
                game.triviaFor("question").orElseThrow();

        interactor.open("question");

        assertEquals(1, source.calls);
        assertSame(
                firstQuestion,
                game.triviaFor("question").orElseThrow());

        assertEquals(
                "Test",
                output.activeTrivia().orElseThrow().prompt());
    }

    @Test
    void testAnswers() {
        interactor.open("question");

        interactor.submit("question", "This is incorrect");

        assertFalse(game.currentRoom().exitChallenge().isUnlocked());
        assertEquals("That answer is incorrect.", output.message());
        assertEquals(
                "Test",
                output.activeTrivia().orElseThrow().prompt());

        // A correct answer should unlock the question.
        interactor.submit("question", "This is correct");

        assertTrue(game.currentRoom().exitChallenge().isUnlocked());
        assertEquals("Correct!", output.message());

        // Neither submission should fetch another question.
        assertEquals(1, source.calls);
    }

    @Test
    void testRetry() {
        source.failNextRequest = true;

        interactor.open("question");

        assertTrue(game.triviaFor("question").isEmpty());
        assertTrue(output.activeTrivia().isEmpty());
        assertEquals("Test request failed.", output.message());

        // Opening again should retry successfully.
        interactor.open("question");

        assertEquals(2, source.calls);
        assertTrue(game.triviaFor("question").isPresent());
        assertTrue(output.activeTrivia().isPresent());
    }

    @Test
    void testSubmitBeforeOpen() {
        interactor.submit("question", "This is correct");
        assertEquals(0, source.calls);
        assertTrue(game.triviaFor("question").isEmpty());
        assertTrue(output.activeTrivia().isEmpty());
        assertFalse(game.currentRoom().exitChallenge().isUnlocked());

        assertEquals(
                "Open the question before answering.",
                output.message());
    }

    /** Provides a fixed question without calling API. */
    private static class FakeTriviaSource
            implements TriviaDataAccessInterface {

        private int calls;
        private boolean failNextRequest;

        @Override
        public Trivia fetchQuestion(TriviaSpec spec) {
            calls++;

            if (failNextRequest) {
                failNextRequest = false;
                throw new DataAccessException("Test request failed.");
            }

            return new Trivia(
                    "Test",
                    List.of("This is correct", "This is incorrect"),
                    "This is correct");
        }
    }
}