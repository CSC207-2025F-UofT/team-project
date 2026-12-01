package usecase.castspell;

import app.demo.CastDemoGame;
import entity.Game;
import entity.board.Direction;
import frameworks.GameCastDataAccess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import yuhangusecase.castspell.CastInputData;
import yuhangusecase.castspell.CastInteractor;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class CastSharedGameIntegrationTest {
    private Game game;
    private CastInteractor cast;
    private RecordingCastOutput output;

    @BeforeEach void setUp() {
        game = CastDemoGame.create();
        output = new RecordingCastOutput();
        cast = new CastInteractor(new GameCastDataAccess(game), output);
    }

    private CastInputData request() {
        return new CastInputData("Player 1", 2, 3, 0, Direction.RIGHT, 0);
    }

    @Test void castBlocksOrdinaryPlayUntilResolutionAndRetainsTheActionRecord() {
        assertTrue(game.isOrdinaryCardPlayAllowed());
        cast.execute(request());
        assertFalse(game.isOrdinaryCardPlayAllowed());
        var character = game.getBoard().getTile(2, 3).getCharacterCard();
        assertTrue(character.hasCastThisTurn());
        assertThrows(IllegalStateException.class, character::recordMove);
        game.clearPendingCast();
        assertTrue(game.isOrdinaryCardPlayAllowed());
        assertTrue(character.hasCastThisTurn());
    }

    @Test void resolvingCastPreservesAnIndependentPhaseRestriction() {
        game.setOrdinaryCardPlayAllowed(false);
        cast.execute(request());
        game.clearPendingCast();
        game.clearPendingCast();
        assertFalse(game.isOrdinaryCardPlayAllowed());
        game.setOrdinaryCardPlayAllowed(true);
        assertTrue(game.isOrdinaryCardPlayAllowed());
    }

    @Test void phaseHookCannotEnableOrdinaryPlayWhileACastIsPending() {
        cast.execute(request());
        game.setOrdinaryCardPlayAllowed(true);
        assertFalse(game.isOrdinaryCardPlayAllowed());
        game.clearPendingCast();
        assertTrue(game.isOrdinaryCardPlayAllowed());
    }

    @Test void movingBeforeCastingRetainsBothActionFlags() {
        var character = game.getBoard().getTile(2, 3).getCharacterCard();
        game.getBoard().moveTile(2, 3, 2, 4);
        character.recordMove();
        cast.execute(new CastInputData("Player 1", 2, 4, 0, Direction.RIGHT, 0));
        assertSame(character, game.getPendingCast().getCharacter());
        assertTrue(character.hasMovedThisTurn());
        assertTrue(character.hasCastThisTurn());
    }

    @Test void castWaitsForTheSameLockUsedByOtherGameActions() throws Exception {
        try (var worker = Executors.newSingleThreadExecutor()) {
            CountDownLatch started = new CountDownLatch(1);
            java.util.concurrent.Future<?> result;
            synchronized (game) {
                result = worker.submit(() -> {
                    started.countDown();
                    cast.execute(request());
                });
                assertTrue(started.await(3, TimeUnit.SECONDS));
                assertThrows(TimeoutException.class, () -> result.get(150, TimeUnit.MILLISECONDS));
                assertNull(game.getPendingCast());
            }
            result.get(3, TimeUnit.SECONDS);
            assertNotNull(game.getPendingCast());
        }
    }

    @Test void concurrentCastsSaveAndNotifyOnlyOnce() throws Exception {
        try (var workers = Executors.newFixedThreadPool(2)) {
            CountDownLatch start = new CountDownLatch(1);
            java.util.concurrent.Callable<Boolean> attempt = () -> {
                start.await();
                try {
                    cast.execute(request());
                    return true;
                } catch (IllegalStateException rejected) {
                    return false;
                }
            };
            var first = workers.submit(attempt);
            var second = workers.submit(attempt);
            start.countDown();
            assertNotEquals(first.get(3, TimeUnit.SECONDS), second.get(3, TimeUnit.SECONDS));
            assertEquals(1, output.getSendCount());
        }
    }

    @Test void standaloneCastReleasesItsLockBeforeInvokingTheOutputPort() {
        AtomicBoolean held = new AtomicBoolean(true);
        new CastInteractor(new GameCastDataAccess(game), result -> held.set(Thread.holdsLock(game)))
                .execute(request());
        assertFalse(held.get());
    }
}
