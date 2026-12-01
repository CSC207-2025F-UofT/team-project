package use_case;

import entity.DomainException;
import entity.DomainResult;
import entity.Game;
import entity.GameStatus;
import entity.ResultCode;
import entity.Trivia;
import entity.TriviaLock;
import entity.TriviaSource;

import java.util.Optional;

/** Handles opening questions and submitting answers. */
public class TriviaInteractor implements TriviaInputBoundary {

    private final GameContext context;
    private final TriviaDataAccessInterface triviaSource;
    private final GameOutputAssembler assembler;
    private final GameOutputBoundary output;

    public TriviaInteractor(
            GameContext context,
            TriviaDataAccessInterface triviaSource,
            GameOutputAssembler assembler,
            GameOutputBoundary output) {

        this.context = context;
        this.triviaSource = triviaSource;
        this.assembler = assembler;
        this.output = output;
    }

    @Override
    public void open(String lockId) {
        String message;
        Optional<String> activeLockId = Optional.empty();

        try {
            Game game = context.requireCurrent();

            // Avoid requesting a question after the game has ended.
            if (game.status() != GameStatus.ACTIVE) {
                throw new DomainException(
                        ResultCode.GAME_ESCAPED,
                        "This game has already ended.");
            }

            // Checks the current room's lock ID.
            Optional<Trivia> question = game.triviaFor(lockId);
            TriviaLock lock = game.currentRoom().exitChallenge();

            if (lock.isUnlocked()) {
                message = "The question is already passed.";
            } else {
                if (question.isEmpty()) {
                    if (lock.spec().source != TriviaSource.API) {
                        throw new DomainException(
                                ResultCode.TRIVIA_UNINITIALIZED,
                                "The authored question is missing.");
                    }

                    // Store the question only after retrieval succeeds.
                    Trivia fetched =
                            triviaSource.fetchQuestion(lock.spec());

                    game.installTrivia(lockId, fetched);
                }

                activeLockId = Optional.of(lockId);
                message = "Choose an answer.";
            }

        } catch (DomainException | DataAccessException e) {
            message = e.getMessage();
        }

        present(message, activeLockId);
    }

    @Override
    public void submit(String lockId, String answer) {
        String message;

        try {
            Game game = context.requireCurrent();

            // Answer checking belongs to the domain, not the HTTP adapter.
            DomainResult result = game.submitAnswer(lockId, answer);
            message = result.resultText();

        } catch (DomainException e) {
            message = e.getMessage();
        }

        present(message, Optional.ofNullable(lockId));
    }

    /** Presents fresh output for success, failure and unchanged results. */
    private void present(
            String message,
            Optional<String> activeLockId) {

        Optional<Game> current = context.current();

        if (current.isPresent()) {
            output.present(assembler.fromGame(
                    current.get(), message, activeLockId));
        } else {
            output.present(assembler.fromNoGame(message));
        }
    }
}