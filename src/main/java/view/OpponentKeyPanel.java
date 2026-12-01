package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.HierarchyEvent;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingWorker;

import interface_adapter.configure_bot.OpponentProviderSettings;
import interface_adapter.configure_bot.OpponentProviderSettings.Keys;

/** Lets the player supply a session key or explicitly save it for future games. */
final class OpponentKeyPanel extends JPanel {
    private final JComboBox<String> provider = new JComboBox<>();
    private final JPanel entry = new JPanel(new BorderLayout(0, 4));
    private final JPanel actions = new JPanel(new GridLayout(0, 2, 8, 4));
    private final JLabel label = new JLabel();
    private final JPasswordField input = new JPasswordField(24);
    private final JCheckBox remember = new JCheckBox("Remember on this device");
    private final JButton use = new JButton("Use for this session");
    private final JButton clear = new JButton("Clear session key");
    private final JButton forget = new JButton("Forget saved key");
    private final JLabel status = new JLabel();
    private Keys keys;

    OpponentKeyPanel(Predicate<char[]> setKey, Runnable clearKey, Consumer<char[]> rememberKey, Runnable forgetKey) {
        this("Anthropic", new Keys(setKey, clearKey, rememberKey, forgetKey));
    }

    OpponentKeyPanel(OpponentProviderSettings providers) {
        this(providers.selectedProvider(), providers);
    }

    private OpponentKeyPanel(String selected, OpponentProviderSettings providers) {
        this(selected, providers.keys(selected));
        List<String> choices = providers.providerNames();
        if (choices.size() < 2) {
            return;
        }
        choices.forEach(provider::addItem);
        provider.setSelectedItem(selected);
        provider.addActionListener(event -> {
            String requested = (String) provider.getSelectedItem();
            if (requested.equals(providers.selectedProvider())) {
                return;
            }
            try {
                providers.selectProvider(requested);
            }
            catch (IllegalStateException exception) {
                String current = providers.selectedProvider();
                bind(current, providers.keys(current));
                provider.setSelectedItem(current);
                status.setText("Provider selected for this session only.");
                return;
            }
            bind(requested, providers.keys(requested));
        });
        JLabel providerLabel = new JLabel("LLM provider");
        providerLabel.setLabelFor(provider);
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.add(providerLabel, BorderLayout.LINE_START);
        row.add(provider, BorderLayout.CENTER);
        entry.add(row, BorderLayout.NORTH);
    }

    private OpponentKeyPanel(String providerName, Keys initialKeys) {
        super(new BorderLayout(0, 4));
        label.setLabelFor(input);
        input.setActionCommand("use-session-key");
        input.addActionListener(event -> use.doClick(0));
        input.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !input.isShowing()) {
                input.setText("");
                remember.setSelected(false);
            }
        });
        entry.add(label, BorderLayout.CENTER);
        entry.add(input, BorderLayout.SOUTH);

        remember.addItemListener(event ->
                use.setText(remember.isSelected() ? "Save and use key" : "Use for this session"));
        use.addActionListener(event -> submit(keys));
        clear.addActionListener(event -> {
            input.setText("");
            keys.clearSessionApiKey();
            status.setText("Session key cleared.");
        });
        forget.setToolTipText("Remove the saved copy. Any key entered for this session stays active.");
        forget.addActionListener(event -> {
            input.setText("");
            updateStore(keys::forgetApiKey, "Removing saved key…",
                    "Saved key removed. Any key entered for this session stays active.", "Could not remove the saved key.");
        });
        add(entry, BorderLayout.NORTH);
        add(actions, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        bind(providerName, initialKeys);
    }

    private void bind(String providerName, Keys providerKeys) {
        input.setText("");
        remember.setSelected(false);
        keys = providerKeys;
        label.setText(providerName + " API key");
        actions.removeAll();
        if (keys.canSave()) {
            actions.add(remember);
        }
        actions.add(use);
        actions.add(clear);
        if (keys.canSave()) {
            actions.add(forget);
        }
        actions.revalidate();
        actions.repaint();
        status.setText(keys.canSave() ? "Keys are session only unless you choose to remember them."
                : "Used for this session only.");
    }

    private void submit(Keys submittedKeys) {
        char[] entered = input.getPassword();
        try {
            if (!submittedKeys.setSessionApiKey(entered)) {
                status.setText("Enter an API key.");
            }
            else if (remember.isSelected()) {
                char[] forStorage = entered.clone();
                updateStore(() -> {
                    try {
                        submittedKeys.rememberApiKey(forStorage);
                    }
                    finally {
                        Arrays.fill(forStorage, '\0');
                    }
                }, "Saving key…", "Key saved on this device.", "Session key set. Could not save it on this device.");
            }
            else {
                status.setText("Session key set.");
            }
        }
        finally {
            Arrays.fill(entered, '\0');
            input.setText("");
        }
    }

    private void updateStore(Runnable operation, String pending, String success, String failure) {
        setControlsEnabled(false);
        status.setText(pending);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                operation.run();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    status.setText(success);
                }
                catch (ExecutionException exception) {
                    status.setText(failure);
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    status.setText(failure);
                }
                finally {
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void setControlsEnabled(boolean enabled) {
        provider.setEnabled(enabled);
        input.setEnabled(enabled);
        remember.setEnabled(enabled);
        use.setEnabled(enabled);
        clear.setEnabled(enabled);
        forget.setEnabled(enabled);
    }
}
