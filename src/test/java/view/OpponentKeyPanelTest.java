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

import interface_adapter.configure_bot.OpponentProviderSettings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpponentKeyPanelTest {
    @Test
    void switchingProviderDiscardsDraftAndRoutesAllKeyActionsToTheSelectedProvider() throws Exception {
        TestProviders providers = new TestProviders();
        OpponentKeyPanel panel = onEdt(() -> new OpponentKeyPanel(providers));

        CountDownLatch saved = onEdt(() -> {
            JComboBox<?> selector = find(panel, JComboBox.class, box -> true);
            JPasswordField input = find(panel, JPasswordField.class, field -> true);
            JCheckBox remember = find(panel, JCheckBox.class, box -> "Remember on this device".equals(box.getText()));
            assertEquals("Anthropic", selector.getSelectedItem());
            assertTrue(input.echoCharIsSet());
            input.setText("fixture-a");
            click(panel, "Use for this session");

            remember.doClick(0);
            input.setText("unsubmitted-fixture");
            selector.setSelectedItem("Gemini");
            assertEquals("Gemini", providers.selectedProvider());
            assertEquals(0, input.getPassword().length);
            assertFalse(remember.isSelected());
            assertEquals(input, find(panel, JLabel.class, label -> "Gemini API key".equals(label.getText())).getLabelFor());
            assertEquals(List.of("Anthropic session fixture-a"), providers.calls);

            remember.doClick(0);
            input.setText("fixture-g");
            return clickStorageAction(panel, selector, "Save and use key");
        });
        assertTrue(saved.await(5, TimeUnit.SECONDS), "provider selector re-enabled after save");

        CountDownLatch forgotten = onEdt(() -> {
            assertEquals(List.of("Anthropic session fixture-a", "Gemini session fixture-g", "Gemini remember fixture-g"),
                    providers.calls);
            click(panel, "Clear session key");
            return clickStorageAction(panel, find(panel, JComboBox.class, box -> true), "Forget saved key");
        });
        assertTrue(forgotten.await(5, TimeUnit.SECONDS), "provider selector re-enabled after forget");
        assertEquals(List.of("Anthropic session fixture-a", "Gemini session fixture-g", "Gemini remember fixture-g",
                "Gemini clear", "Gemini forget"), providers.calls);
    }

    private static CountDownLatch clickStorageAction(OpponentKeyPanel panel, JComboBox<?> selector, String action) {
        CountDownLatch complete = new CountDownLatch(1);
        selector.addPropertyChangeListener("enabled", event -> {
            if (Boolean.TRUE.equals(event.getNewValue())) {
                complete.countDown();
            }
        });
        click(panel, action);
        assertFalse(selector.isEnabled(), action);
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

    private static final class TestProviders implements OpponentProviderSettings {
        private final List<String> calls = Collections.synchronizedList(new ArrayList<>());
        private String selected = "Anthropic";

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
        public Keys keys(String name) {
            return new Keys(value -> calls.add(name + " session " + String.valueOf(value)),
                    () -> calls.add(name + " clear"),
                    value -> calls.add(name + " remember " + String.valueOf(value)),
                    () -> calls.add(name + " forget"));
        }
    }
}
