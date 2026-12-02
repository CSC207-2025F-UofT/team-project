package use_case;

import entity.Game;
import entity.StoryTemplate;
import entity.state.GameSnapshot;
import java.util.Objects;
import java.util.Optional;

/** Restores a validated session from the manual save slot. */
public final class LoadGameInteractor implements LoadGameInputBoundary {
    private final GameContext context;
    private final GameSaveDataAccessInterface saves;
    private final StoryTemplateDataAccessInterface templates;
    private final GameFactory factory;
    private final GameOutputAssembler assembler;
    private final GameOutputBoundary output;

    public LoadGameInteractor(GameContext context, GameSaveDataAccessInterface saves,
                              StoryTemplateDataAccessInterface templates, GameFactory factory,
                              GameOutputAssembler assembler, GameOutputBoundary output) {
        this.context = Objects.requireNonNull(context);
        this.saves = Objects.requireNonNull(saves);
        this.templates = Objects.requireNonNull(templates);
        this.factory = Objects.requireNonNull(factory);
        this.assembler = Objects.requireNonNull(assembler);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void load() {
        GameOutputData data;
        try {
            GameSnapshot saved = saves.load().orElseThrow(() -> new DataAccessException("No saved game found."));
            StoryTemplate template = templates.load(saved.templateId());
            Game candidate = factory.restore(template, saved);
            data = assembler.fromGame(candidate, "Game loaded.", Optional.empty());
            context.replace(candidate);
        } catch (RuntimeException failure) {
            String message = "Load failed: " + failure.getMessage();
            data = context.current().map(game -> assembler.fromGame(game, message, Optional.empty()))
                    .orElseGet(() -> assembler.fromNoGame(message));
        }
        output.present(data);
    }
}
