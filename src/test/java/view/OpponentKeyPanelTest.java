package view;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import interface_adapter.configure_bot.ProviderSettingsController;
import interface_adapter.configure_bot.ProviderSettingsPresenter;
import interface_adapter.configure_bot.ProviderSettingsViewModel;
import use_case.configure_bot.ProviderSettingsDataAccessInterface;
import use_case.configure_bot.ProviderSettingsInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpponentKeyPanelTest {
    @Test
    void switchingProviderDiscardsDraftAndRoutesAllKeyActionsToTheSelectedProvider() throws Exception {
        TestProviders providers = new TestProviders();
        OpponentKeyPanel panel = onEdt(() -> {
            ProviderSettingsViewModel model = new ProviderSettingsViewModel();
            ProviderSettingsInteractor interactor = new ProviderSettingsInteractor(providers,
                    new ProviderSettingsPresenter(model));
            return new OpponentKeyPanel(new ProviderSettingsController(interactor), model);
        });

        CountDownLatch switched = onEdt(() -> {
            JComboBox<?> selector = find(panel, JComboBox.class, box -> true);
            JPasswordField input = find(panel, JPasswordField.class, field -> true);
            JCheckBox remember = find(panel, JCheckBox.class, box -> "Remember on this device".equals(box.getText()));
            assertEquals("Anthropic", selector.getSelectedItem());
            assertTrue(input.echoCharIsSet());
            input.setText("fixture-a");
            click(panel, "Use for this session");

            remember.doClick(0);
            input.setText("unsubmitted-fixture");
            return runWhileSelectorDisabled(selector, () -> selector.setSelectedItem("Gemini"));
        });
        assertTrue(switched.await(5, TimeUnit.SECONDS), "provider selection completed");

        CountDownLatch saved = onEdt(() -> {
            JComboBox<?> selector = find(panel, JComboBox.class, box -> true);
            JPasswordField input = find(panel, JPasswordField.class, field -> true);
            JCheckBox remember = find(panel, JCheckBox.class, box -> "Remember on this device".equals(box.getText()));
            assertEquals("Gemini", providers.selectedProvider());
            assertEquals("Gemini", providers.savedProvider);
            assertEquals(0, input.getPassword().length);
            assertFalse(remember.isSelected());
            assertEquals(input, find(panel, JLabel.class, label -> "Gemini API key".equals(label.getText())).getLabelFor());
            assertEquals(List.of("Anthropic session fixture-a"), providers.calls);

            remember.doClick(0);
            input.setText("fixture-g");
            return runWhileSelectorDisabled(selector, () -> click(panel, "Save and use key"));
        });
        assertTrue(saved.await(5, TimeUnit.SECONDS), "provider selector re-enabled after save");

        CountDownLatch forgotten = onEdt(() -> {
            assertEquals(List.of("Anthropic session fixture-a", "Gemini session fixture-g", "Gemini remember fixture-g"),
                    providers.calls);
            click(panel, "Clear session key");
            return runWhileSelectorDisabled(find(panel, JComboBox.class, box -> true),
                    () -> click(panel, "Forget saved key"));
        });
        assertTrue(forgotten.await(5, TimeUnit.SECONDS), "provider selector re-enabled after forget");
        assertEquals(List.of("Anthropic session fixture-a", "Gemini session fixture-g", "Gemini remember fixture-g",
                "Gemini clear", "Gemini forget"), providers.calls);
    }

    private static CountDownLatch runWhileSelectorDisabled(JComboBox<?> selector, Runnable operation) {
        CountDownLatch complete = new CountDownLatch(1);
        selector.addPropertyChangeListener("enabled", event -> {
            if (Boolean.TRUE.equals(event.getNewValue())) {
                complete.countDown();
            }
        });
        operation.run();
        assertFalse(selector.isEnabled());
        return complete;
    }

    private static void click(OpponentKeyPanel panel, String caption) {
        JButton button = find(panel, JButton.class, candidate -> caption.equals(candidate.getText()));
        assertTrue(button.isEnabled(), caption);
        button.doClick(0);
    }

    private static <T> T find(Container root, Class<T> type, Predicate<T> matches) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child) && matches.test(type.cast(child))) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                T found = find((Container) child, type, matches);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T> T onEdt(Callable<T> operation) throws Exception {
        FutureTask<T> task = new FutureTask<>(operation);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static final class TestProviders implements ProviderSettingsDataAccessInterface {
        private final List<String> calls = Collections.synchronizedList(new ArrayList<>());
        private String selected = "Anthropic";
        private String savedProvider;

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
            selected = name;
        }

        @Override
        public void saveSelectedProvider(String name) {
            assertFalse(SwingUtilities.isEventDispatchThread());
            savedProvider = name;
        }

        @Override
        public boolean setSessionApiKey(String name, char[] key) {
            return calls.add(name + " session " + String.valueOf(key));
        }

        @Override
        public void clearSessionApiKey(String name) {
            calls.add(name + " clear");
        }

        @Override
        public void rememberApiKey(String name, char[] key) {
            assertFalse(SwingUtilities.isEventDispatchThread());
            calls.add(name + " remember " + String.valueOf(key));
        }

        @Override
        public void forgetApiKey(String name) {
            assertFalse(SwingUtilities.isEventDispatchThread());
            calls.add(name + " forget");
        }
    }
}
