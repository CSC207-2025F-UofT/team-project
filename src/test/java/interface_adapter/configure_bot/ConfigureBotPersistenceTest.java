package interface_adapter.configure_bot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import data_access.FileBotProfileDataAccessObject;
import entity.BotProfile;
import use_case.configure_bot.ConfigureBotInteractor;
import use_case.opponent_action.OpponentActionProfileDataAccessInterface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ConfigureBotPersistenceTest {
    @TempDir Path directory;
    private Path file;
    private final ConfigureBotViewModel model = new ConfigureBotViewModel();
    private ConfigureBotController controller;
    private int loads;
    private int saves;

    @BeforeEach
    void setUp() {
        file = directory.resolve("data").resolve("bot_profile.json");
        controller = new ConfigureBotController(new ConfigureBotInteractor(
                new FileBotProfileDataAccessObject(file), new ConfigureBotPresenter(model)));
        model.addListener(new ConfigureBotViewModelListener() {
            @Override
            public void stateChanged() {
                loads++;
            }

            @Override
            public void settingsChanged() {
                saves++;
            }
        });
    }

    @Test
    void firstLoadAndSaveShareTheFractionalProfileWithAnotherTableSession() {
        controller.load();
        assertEquals("Balanced", model.getState().getStyleName());
        assertEquals(0.5, model.getState().getAggression());
        assertEquals(1, loads);
        assertEquals(0, saves);
        assertFalse(Files.exists(file));

        controller.savePercent("Aggressive", 67);
        OpponentActionProfileDataAccessInterface table = new FileBotProfileDataAccessObject(file);
        BotProfile restored = table.load();
        assertEquals("Aggressive", restored.getStyleName());
        assertEquals(0.67, restored.getAggression());
        assertEquals(0.67, model.getState().getAggression());
        assertEquals(1, saves);
        assertEquals(1, loads);
    }

    @Test
    @SuppressWarnings("deprecation")
    void readsExistingFractionalJsonAndRetainsTheSavedSettingsAfterAnInvalidEdit() throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, "{\"styleName\":\"Tight\",\"aggression\":0.375}");
        FileBotProfileDataAccessObject legacyStore = new FileBotProfileDataAccessObject(file);
        legacyStore.read();
        int legacyAggression = legacyStore.getAggression();
        assertEquals(0, legacyAggression);
        controller.load();
        assertEquals("Tight", model.getState().getStyleName());
        assertEquals(0.375, model.getState().getAggression());

        controller.savePercent("Random", -1);
        assertFalse(model.getState().getConfigError().isEmpty());
        assertEquals(1, saves);
        controller.load();
        assertEquals("", model.getState().getConfigError());
        assertEquals("Tight", model.getState().getStyleName());
        assertEquals(0.375, model.getState().getAggression());
        assertEquals(2, loads);
    }

    @Test
    void reportsReadAndWriteFailuresThroughTheCorrectListener() throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, "broken");
        controller.load();
        assertFalse(model.getState().getConfigError().isEmpty());
        assertEquals("broken", Files.readString(file));
        assertEquals(1, loads);
        assertEquals(0, saves);

        Files.delete(file);
        Files.createDirectories(file.resolve("child"));
        controller.execute("Random", 0.4);
        assertFalse(model.getState().getConfigError().isEmpty());
        assertEquals(1, loads);
        assertEquals(1, saves);
    }
}
