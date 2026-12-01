package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.HierarchyEvent;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingWorker;

/** Lets the player supply a session key or explicitly save it for future games. */
final class OpponentKeyPanel extends JPanel {
    private final JPasswordField input = new JPasswordField(24);
    private final JCheckBox remember = new JCheckBox("Remember on this device");
    private final JButton use = new JButton("Use for this session");
    private final JButton clear = new JButton("Clear session key");
    private final JButton forget = new JButton("Forget saved key");
    private final JLabel status = new JLabel("Used for this session only.");

    OpponentKeyPanel(Predicate<char[]> setKey, Runnable clearKey, Consumer<char[]> rememberKey, Runnable forgetKey) {
        super(new BorderLayout(0, 4));
        JLabel label = new JLabel("Anthropic API key");
        label.setLabelFor(input);
        input.setActionCommand("use-session-key");
        input.addActionListener(event -> use.doClick(0));
        input.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !input.isShowing()) {
                input.setText("");
                remember.setSelected(false);
            }
        });
        JPanel entry = new JPanel(new BorderLayout(0, 4));
        entry.add(label, BorderLayout.NORTH);
        entry.add(input, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(0, 2, 8, 4));
        boolean deviceStorage = rememberKey != null && forgetKey != null;
        if (deviceStorage) {
            status.setText("Keys are session only unless you choose to remember them.");
            remember.addItemListener(event ->
                    use.setText(remember.isSelected() ? "Save and use key" : "Use for this session"));
            actions.add(remember);
        }
        use.addActionListener(event -> submit(setKey, rememberKey));
        actions.add(use);
        clear.addActionListener(event -> {
            input.setText("");
            clearKey.run();
            status.setText("Session key cleared.");
        });
        actions.add(clear);
        if (deviceStorage) {
            forget.setToolTipText("Remove the saved copy. Any key entered for this session stays active.");
            forget.addActionListener(event -> {
                input.setText("");
                updateStore(forgetKey, "Removing saved key…",
                        "Saved key removed. Any key entered for this session stays active.", "Could not remove the saved key.");
            });
            actions.add(forget);
        }
        add(entry, BorderLayout.NORTH);
        add(actions, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private void submit(Predicate<char[]> setKey, Consumer<char[]> rememberKey) {
        char[] entered = input.getPassword();
        try {
            if (!setKey.test(entered)) {
                status.setText("Enter an API key.");
            }
            else if (remember.isSelected()) {
                char[] forStorage = entered.clone();
                updateStore(() -> {
                    try {
                        rememberKey.accept(forStorage);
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
        input.setEnabled(enabled);
        remember.setEnabled(enabled);
        use.setEnabled(enabled);
        clear.setEnabled(enabled);
        forget.setEnabled(enabled);
    }
}
