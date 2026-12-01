package use_case.configure_bot;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProviderSettingsInteractorTest {
    private final Store store = new Store();
    private final Output output = new Output();
    private final ProviderSettingsInteractor settings = new ProviderSettingsInteractor(store, output);
    private final char[] key = "example-secret".toCharArray();

    @Test
    void loadingPublishesTheAvailableProvidersAndActiveChoice() {
        settings.load();
        assertEquals(List.of("Anthropic", "Gemini"), output.names);
        assertEquals("Anthropic", output.selected);
        assertNull(output.outcome);
    }

    @Test
    void selectingUpdatesTheRunningOpponentBeforeSavingTheChoice() {
        settings.selectProvider("Gemini");
        assertEquals(List.of("select Gemini", "save Gemini"), store.calls);
        assertEquals("Gemini", output.selected);
        assertEquals(ProviderSettingsOutcome.PROVIDER_SELECTED, output.outcome);
    }

    @Test
    void failureSavingTheSelectionKeepsTheNewProviderActive() {
        store.failSave = true;
        settings.selectProvider("Gemini");
        assertEquals("Gemini", store.selected);
        assertEquals("Gemini", output.selected);
        assertEquals(ProviderSettingsOutcome.PROVIDER_SESSION_ONLY, output.outcome);

        settings.selectProvider("Unknown");
        assertEquals("Gemini", store.selected);
        assertEquals(List.of("select Gemini", "save Gemini"), store.calls);
        assertEquals(ProviderSettingsOutcome.PROVIDER_SELECTION_FAILED, output.outcome);
    }

    @Test
    void onlyAnExplicitRequestSavesAValidKey() {
        settings.useKey("Gemini", key, false);
        assertEquals(List.of("use Gemini"), store.calls);
        assertEquals(ProviderSettingsOutcome.SESSION_KEY_SET, output.outcome);

        settings.useKey("Gemini", key, true);
        assertEquals(List.of("use Gemini", "use Gemini", "remember Gemini"), store.calls);
        assertEquals(ProviderSettingsOutcome.KEY_SAVED, output.outcome);
        assertArrayEquals("example-secret".toCharArray(), key);
    }

    @Test
    void rejectedKeyDoesNotAttemptStorage() {
        settings.useKey("Gemini", "invalid".toCharArray(), true);
        assertEquals(List.of("use Gemini"), store.calls);
        assertEquals(ProviderSettingsOutcome.INVALID_KEY, output.outcome);

        settings.useKey("Gemini", null, true);
        assertEquals(List.of("use Gemini"), store.calls);
        assertEquals(ProviderSettingsOutcome.INVALID_KEY, output.outcome);
    }

    @Test
    void failedCredentialWriteLeavesTheSubmittedSessionKeyInUse() {
        store.failSave = true;
        settings.useKey("Gemini", key, true);
        assertEquals(List.of("use Gemini", "remember Gemini"), store.calls);
        assertArrayEquals(key, store.sessionKey);
        assertEquals("Gemini", output.provider);
        assertEquals(ProviderSettingsOutcome.SESSION_KEY_SET_SAVE_FAILED, output.outcome);
    }

    @Test
    void forgettingSavedCredentialsAndClearingTheSessionAreSeparateCommands() {
        settings.useKey("Gemini", key, false);
        settings.forgetSavedKey("Gemini");
        assertArrayEquals(key, store.sessionKey);
        assertEquals(ProviderSettingsOutcome.SAVED_KEY_REMOVED, output.outcome);

        settings.clearSessionKey("Gemini");
        assertNull(store.sessionKey);
        assertEquals(ProviderSettingsOutcome.SESSION_KEY_CLEARED, output.outcome);
        assertEquals(List.of("use Gemini", "forget Gemini", "clear Gemini"), store.calls);
    }

    private static final class Store implements ProviderSettingsDataAccessInterface {
        private final List<String> calls = new ArrayList<>();
        private String selected = "Anthropic";
        private char[] sessionKey;
        private boolean failSave;

        @Override
        public List<String> providerNames() {
            return List.of("Anthropic", "Gemini");
        }

        @Override
        public String selectedProvider() {
            return selected;
        }

        @Override
        public void selectProvider(String name) {
            if (!providerNames().contains(name)) {
                throw new IllegalArgumentException();
            }
            calls.add("select " + name);
            selected = name;
        }

        @Override
        public void saveSelectedProvider(String name) {
            calls.add("save " + name);
            if (failSave) {
                throw new IllegalStateException();
            }
        }

        @Override
        public boolean setSessionApiKey(String name, char[] input) {
            calls.add("use " + name);
            if (input.length < 8) {
                return false;
            }
            sessionKey = input.clone();
            return true;
        }

        @Override
        public void clearSessionApiKey(String name) {
            calls.add("clear " + name);
            sessionKey = null;
        }

        @Override
        public void rememberApiKey(String name, char[] input) {
            calls.add("remember " + name);
            if (failSave) {
                // Native diagnostics may contain a supplied credential.
                throw new IllegalStateException(String.valueOf(input));
            }
        }

        @Override
        public void forgetApiKey(String name) {
            calls.add("forget " + name);
        }
    }

    private static final class Output implements ProviderSettingsOutputBoundary {
        private List<String> names;
        private String selected;
        private String provider;
        private ProviderSettingsOutcome outcome;

        @Override
        public void presentProviders(List<String> names, String selected) {
            this.names = names;
            this.selected = selected;
        }

        @Override
        public void presentResult(String provider, ProviderSettingsOutcome outcome) {
            this.provider = provider;
            this.outcome = outcome;
        }
    }
}
