package view;

import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import interface_adapter.hud.Mood;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;

/**
 * The screen at the end of a game: whether the week was won or lost,
 * why, what happened last, and a word from the don. From here the player can read the run's
 * transcript or go back to the main menu.
 */
public class ResultView extends JPanel implements PropertyChangeListener {

    public static final String VIEW_NAME = "result";

    private final JLabel titleLabel = Theme.title(" ");
    private final JLabel messageLabel = Theme.label(" ");
    /** What ended the game, e.g. a character's last reply. A text area, not an HTML
     *  label, so the text is never read as markup (the reply can come from the LLM). */
    private final JTextArea lastEventArea = Theme.readOnlyText();
    /** The don's face is this many pixels wide and high. */
    private static final int FACE_SIZE = 64;
    /** Sam, the residence don, with a last word on how the week went. */
    private final SpeakerPanel donPanel = new SpeakerPanel(Portraits.DON_ID, FACE_SIZE);
    private final JButton backButton = Theme.primaryButton("Back to Main Menu");
    private final JButton transcriptButton = Theme.button("View Transcript");

    public ResultView(ResultViewModel resultViewModel) {
        // A GridBagLayout with one thing in it keeps that thing in the middle.
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        messageLabel.setFont(Theme.TEXT_FONT.deriveFont(16f));
        lastEventArea.setForeground(Theme.MUTED);
        lastEventArea.setColumns(34);
        lastEventArea.setVisible(false);

        donPanel.setTextRows(2);
        donPanel.setVisible(false);

        JPanel buttons = Theme.clearPanel();
        buttons.add(transcriptButton);
        buttons.add(backButton);

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(CENTER_ALIGNMENT);
        lastEventArea.setAlignmentX(CENTER_ALIGNMENT);
        donPanel.setAlignmentX(CENTER_ALIGNMENT);
        buttons.setAlignmentX(CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(messageLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(lastEventArea);
        card.add(Box.createVerticalStrut(16));
        card.add(donPanel);
        card.add(Box.createVerticalStrut(16));
        card.add(buttons);
        card.setMinimumSize(new Dimension(520, 0));
        add(card);

        resultViewModel.addPropertyChangeListener(this);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        ResultState state = (ResultState) evt.getNewValue();

        if (state.isWon()) {
            titleLabel.setText("YOU WIN!");
            titleLabel.setForeground(Theme.GOOD);
            donPanel.setMood(Mood.CHEERFUL);
        } else {
            titleLabel.setText("GAME OVER");
            titleLabel.setForeground(Theme.BAD);
            donPanel.setMood(Mood.WORRIED);
        }
        donPanel.setText(state.getDonLine());
        donPanel.setVisible(!state.getDonLine().isEmpty());

        messageLabel.setText(state.getMessage());
        lastEventArea.setText(state.getLastEvent());
        lastEventArea.setVisible(!state.getLastEvent().isEmpty());
    }

    public void addBackAction(final Runnable action) {
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                action.run();
            }
        });
    }

    public void addTranscriptAction(final Runnable action) {
        transcriptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                action.run();
            }
        });
    }

    public String getViewName() {
        return VIEW_NAME;
    }
}
