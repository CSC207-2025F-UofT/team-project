package use_case;

import entity.DomainException;
import entity.DomainResult;
import entity.Game;

import java.util.Optional;

public class UseItemInteractor implements UseItemInputBoundary {

    private final GameContext context;
    private final GameOutputAssembler assembler;
    private final GameOutputBoundary output;

    public UseItemInteractor(
            GameContext context,
            GameOutputAssembler assembler,
            GameOutputBoundary output) {

        this.context = context;
        this.assembler = assembler;
        this.output = output;
    }

    @Override
    public void execute(String lockId) {
        String message;

        try {
            Game game = context.requireCurrent();
            // Check the inventory and update the lock.
            DomainResult result = game.useItems(lockId);
            message = result.resultText();

        } catch (DomainException e) {
            message = e.getMessage();
        }

        Optional<Game> current = context.current();

        if (current.isPresent()) {
            output.present(assembler.fromGame(
                    current.get(), message, Optional.empty()));
        } else {
            output.present(assembler.fromNoGame(message));
        }
    }
}