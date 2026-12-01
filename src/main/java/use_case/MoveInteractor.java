package use_case;

import entity.DomainException;
import entity.DomainResult;
import entity.Game;
import java.util.Objects;
import java.util.Optional;

/** Moves forward or escapes, then publishes fresh state even when movement fails. */
public final class MoveInteractor implements MoveInputBoundary {
    private final GameContext context;
    private final GameOutputAssembler assembler;
    private final GameOutputBoundary output;

    public MoveInteractor(GameContext context, GameOutputAssembler assembler,
                          GameOutputBoundary output) {
        this.context = Objects.requireNonNull(context, "context");
        this.assembler = Objects.requireNonNull(assembler, "assembler");
        this.output = Objects.requireNonNull(output, "output");
    }

    @Override
    public void execute() {
        String message;
        try {
            DomainResult result = context.requireCurrent().move();
            message = result.resultText();
        } catch (DomainException exception) {
            message = exception.getMessage();
        }

        // Start/load can replace the game; never retain a session in this interactor.
        Optional<Game> current = context.current();
        GameOutputData data = current.isPresent()
                ? assembler.fromGame(current.get(), message, Optional.empty())
                : assembler.fromNoGame(message);
        output.present(data);
    }
}
