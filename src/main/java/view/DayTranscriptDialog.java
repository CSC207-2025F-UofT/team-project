package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import interface_adapter.transcript.DayTranscriptRow;

/** A readable detail page opened by double-clicking a transcript day. */
public final class DayTranscriptDialog {
    private final Component owner;

    public DayTranscriptDialog(Component owner) {
        this.owner = owner;
    }

    public void open(DayTranscriptRow day) {
        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(owner),
                "Day " + day.day() + " Transcript", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(Theme.padding(Theme.PADDING));
        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(Theme.heading("Day " + day.day()), BorderLayout.NORTH);
        top.add(Theme.note("Weather: " + day.weather()
                + "   Energy: " + day.energy() + "   Sanity: " + day.sanity()
                + "   Academic: " + day.academic() + "   Money: $" + day.money()),
                BorderLayout.SOUTH);
        content.add(top, BorderLayout.NORTH);

        JTextArea events = Theme.readOnlyText();
        events.setOpaque(true);
        events.setBackground(Theme.CARD);
        events.setBorder(Theme.padding(10));
        if (day.events().isEmpty()) {
            events.setText("No events recorded for this day.");
        } else {
            StringBuilder text = new StringBuilder();
            for (String event : day.events()) {
                text.append("• ").append(event).append('\n');
            }
            events.setText(text.toString());
        }
        content.add(Theme.scrollPane(events), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        JButton close = Theme.primaryButton("Back to transcript");
        close.addActionListener(event -> dialog.dispose());
        buttons.add(close);
        content.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setSize(760, 440);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
