package data_access;

import java.awt.Component;
import java.awt.Container;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import app.AppBuilder;
import data_access.LlmOpponentDataAccessObjectTest.ScriptedTransport;
import view.ViewManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionKeyIntegrationTest {
    private static final String TEST_KEY = "offline-session-fixture";

    @TempDir
    Path data;

    @Test
    void keyEnteredDuringAHandReachesTheRequestAndStaysInThatSession() throws Exception {
        ScriptedTransport transport = ScriptedTransport.answering("{\"action\":\"FOLD\",\"amount\":0}");
        LlmOpponentDataAccessObject opponent = newOpponent(transport);
        ViewManager app = onEdt(() -> {
            ViewManager application = AppBuilder.createApplication(data, opponent);
            click(application, "Play");
            click(application, "New Hand");
            return application;
        });
        awaitEnabled(app, "Call 5");
        onEdt(() -> {
            click(app, "Back to Menu");
            click(app, "Opponent Settings");
            JPasswordField field = passwordField(app);
            assertTrue(field.echoCharIsSet());
            assertFalse(opponent.isConfigured());
            field.setText(TEST_KEY);
            click(app, "Use for this session");
            assertEquals(0, field.getPassword().length);
            assertTrue(opponent.isConfigured());
            click(app, "Save");
            click(app, "Back to Menu");
            click(app, "Play");
            click(app, "Call 5");
            return null;
        });
        awaitEnabled(app, "New Hand");
        assertEquals(1, transport.calls());
        assertEquals(TEST_KEY, transport.lastHeaders().get("x-api-key"));
        assertFalse(transport.lastBody().contains(TEST_KEY));

        assertTrue(Files.isRegularFile(data.resolve("bot_profile.json")));
        assertTrue(Files.isRegularFile(data.resolve("hand_history.json")));
        try (Stream<Path> paths = Files.walk(data)) {
            List<Path> files = paths.filter(Files::isRegularFile).collect(Collectors.toList());
            for (Path file : files) {
                assertFalse(Files.readString(file).contains(TEST_KEY), file.getFileName().toString());
            }
        }

        onEdt(() -> {
            // Start again before clearing the first session, using the same files and an empty environment.
            LlmOpponentDataAccessObject freshOpponent = newOpponent(transport);
            ViewManager restarted = AppBuilder.createApplication(data, freshOpponent);
            click(restarted, "Opponent Settings");
            assertEquals(0, passwordField(restarted).getPassword().length);
            assertFalse(freshOpponent.isConfigured());
            assertTrue(opponent.isConfigured());

            click(app, "Back to Menu");
            click(app, "Opponent Settings");
            assertEquals(0, passwordField(app).getPassword().length);
            click(app, "Clear session key");
            assertFalse(opponent.isConfigured());
            return null;
        });
        assertEquals(1, transport.calls());
    }

    private LlmOpponentDataAccessObject newOpponent(LlmTransport transport) {
        LlmSettings settings = LlmSettings.load(Map.of(), data.resolve("llm.properties"));
        return new LlmOpponentDataAccessObject(settings, transport);
    }

    private static JPasswordField passwordField(ViewManager app) {
        return visible(app).filter(JPasswordField.class::isInstance).map(JPasswordField.class::cast)
                .findFirst().orElseThrow();
    }

    private static void click(ViewManager app, String caption) {
        JButton button = buttons(app, caption).findFirst()
                .orElseThrow(() -> new AssertionError("Missing visible button: " + caption));
        assertTrue(button.isEnabled(), caption);
        button.doClick(0);
    }

    private static void awaitEnabled(ViewManager app, String caption) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (!onEdt(() -> buttons(app, caption).anyMatch(JButton::isEnabled))) {
            assertTrue(System.nanoTime() < deadline, "Waiting for " + caption);
            Thread.sleep(20);
        }
    }

    private static Stream<JButton> buttons(ViewManager app, String caption) {
        return visible(app).filter(JButton.class::isInstance).map(JButton.class::cast)
                .filter(button -> caption.equals(button.getText()));
    }

    private static Stream<Component> visible(Component root) {
        if (!root.isVisible()) {
            return Stream.empty();
        }
        if (root instanceof Container) {
            return Stream.concat(Stream.of(root), Arrays.stream(((Container) root).getComponents())
                    .flatMap(SessionKeyIntegrationTest::visible));
        }
        return Stream.of(root);
    }

    private static <T> T onEdt(Callable<T> operation) throws Exception {
        FutureTask<T> result = new FutureTask<>(operation);
        SwingUtilities.invokeAndWait(result);
        return result.get();
    }
}
