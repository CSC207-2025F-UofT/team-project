package app;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import data_access.LlmOpponentDataAccessObject;
import data_access.LlmProvider;
import data_access.LlmProviders;
import entity.Action;
import entity.BotProfile;
import entity.DecisionContext;
import interface_adapter.configure_bot.OpponentProviderSettings;
import use_case.opponent_action.OpponentActionDecisionDataAccessInterface;
import use_case.opponent_action.OpponentUnavailableException;

/** Connects the service selected in the settings screen to subsequent opponent turns. */
final class LlmOpponentProviders implements OpponentProviderSettings, OpponentActionDecisionDataAccessInterface {
    private final Map<String, LlmOpponentDataAccessObject> opponents = new LinkedHashMap<>();
    private final Path selectionFile;
    private volatile LlmOpponentDataAccessObject selected;

    LlmOpponentProviders(Path directory) {
        this(LlmProviders.supported(), directory);
    }

    LlmOpponentProviders(List<? extends LlmProvider> providers, Path directory) {
        this(directory.resolve("llm-provider"), providers.stream()
                .map(provider -> new LlmOpponentDataAccessObject(provider, directory.resolve("llm.properties")))
                .collect(Collectors.toList()));
    }

    LlmOpponentProviders(Path selectionFile, List<LlmOpponentDataAccessObject> available) {
        this.selectionFile = selectionFile;
        if (available.isEmpty()) {
            throw new IllegalArgumentException("At least one LLM provider is required.");
        }
        for (LlmOpponentDataAccessObject opponent : available) {
            opponents.put(opponent.provider().displayName(), opponent);
        }
        selected = available.get(0);
        if (selectionFile != null && Files.isRegularFile(selectionFile)) {
            try {
                String savedId = Files.readString(selectionFile).strip();
                for (LlmOpponentDataAccessObject opponent : available) {
                    if (opponent.provider().id().equals(savedId)) {
                        selected = opponent;
                        break;
                    }
                }
            }
            catch (IOException ignored) {
                // An unreadable or obsolete preference leaves the default opponent active.
            }
        }
    }

    @Override
    public List<String> providerNames() {
        return List.copyOf(opponents.keySet());
    }

    @Override
    public String selectedProvider() {
        return selected.provider().displayName();
    }

    @Override
    public synchronized void selectProvider(String name) {
        LlmOpponentDataAccessObject opponent = find(name);
        selected = opponent;
        if (selectionFile != null) {
            try {
                saveSelection(opponent.provider().id());
            }
            catch (IOException exception) {
                throw new IllegalStateException("Provider selected for this session only.", exception);
            }
        }
    }

    private void saveSelection(String id) throws IOException {
        Path directory = selectionFile.toAbsolutePath().getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, "llm-provider-", ".tmp");
        try {
            Files.writeString(temporary, id);
            try {
                Files.move(temporary, selectionFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, selectionFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(temporary);
        }
    }

    @Override
    public Keys keys(String name) {
        LlmOpponentDataAccessObject opponent = find(name);
        return new Keys(opponent::setSessionApiKey, opponent::clearSessionApiKey,
                opponent::rememberApiKey, opponent::forgetApiKey);
    }

    private LlmOpponentDataAccessObject find(String name) {
        LlmOpponentDataAccessObject opponent = opponents.get(name);
        if (opponent == null) {
            throw new IllegalArgumentException("Unknown LLM provider.");
        }
        return opponent;
    }

    @Override
    public Action decide(DecisionContext context, BotProfile profile) throws OpponentUnavailableException {
        return selected.decide(context, profile);
    }
}
