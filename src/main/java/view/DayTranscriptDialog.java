package view;

import interface_adapter.transcript.DayTranscriptRow;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

/** A readable detail page opened by double-clicking a transcript day. */
public final class DayTranscriptDialog {
    private final Component owner;

    public DayTranscriptDialog(Component owner) {
        this.owner = owner;
    }

    public void open(DayTranscriptRow day) {
        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(owner),
                "Day " + day.day() + " Transcript", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        content.add(new JLabel("Day " + day.day() + "   Weather: " + day.weather()
                + "   Energy: " + day.energy() + "   Sanity: " + day.sanity()
                + "   Academic: " + day.academic() + "   Money: " + day.money()),
                BorderLayout.NORTH);

        JTextArea events = new JTextArea();
        events.setEditable(false);
        events.setLineWrap(true);
        events.setWrapStyleWord(true);
        if (day.events().isEmpty()) {
            events.setText("No events recorded for this day.");
        } else {
            StringBuilder text = new StringBuilder();
            for (String event : day.events()) {
                text.append("• ").append(event).append('\n');
            }
            events.setText(text.toString());
        }
        content.add(new JScrollPane(events), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Back to transcript");
        close.addActionListener(event -> dialog.dispose());
        buttons.add(close);
        content.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setSize(760, 440);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
