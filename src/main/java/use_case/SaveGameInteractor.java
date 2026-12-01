package use_case;

import entity.Game;
import java.util.Objects;
import java.util.Optional;

/** Saves the game currently held by the shared session. */
public final class SaveGameInteractor implements SaveGameInputBoundary {
    private final GameContext context;
    private final GameSaveDataAccessInterface saves;
    private final GameOutputAssembler assembler;
    private final GameOutputBoundary output;

    public SaveGameInteractor(GameContext context, GameSaveDataAccessInterface saves,
                              GameOutputAssembler assembler, GameOutputBoundary output) {
        this.context = Objects.requireNonNull(context);
        this.saves = Objects.requireNonNull(saves);
        this.assembler = Objects.requireNonNull(assembler);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void save() {
        Optional<Game> current = context.current();
        if (current.isEmpty()) {
            output.present(assembler.fromNoGame("Start or load a game before saving."));
            return;
        }

        Game game = current.get();
        String message;
        try {
            saves.save(game.snapshot());
            message = "Game saved.";
        } catch (RuntimeException failure) {
            message = "Save failed: " + failure.getMessage();
        }
        output.present(assembler.fromGame(game, message, Optional.empty()));
    }
}
