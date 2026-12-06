package view;

import interface_adapter.hud.HudViewModel;
import interface_adapter.midterm.MidtermController;
import interface_adapter.midterm.MidtermState;
import interface_adapter.midterm.MidtermViewModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

/**
 * The Midterm from Hell screen. It goes through three steps:
 *
 *   1. Memorise: the words are on screen and a clock counts down.
 *   2. Answer: the words are gone and there is a box to type them into.
 *   3. Result: what the marker made of it, and a button to leave.
 *
 * This view runs the clock, because only the screen knows when a second
 * has gone by. It never marks anything: the typed text goes to the
 * MidtermController, and the use case decides the score.
 *
 * There is no way to leave during steps 1 and 2. You do not walk out
 * of a midterm.
 */
public class MidtermView extends JPanel implements PropertyChangeListener {

    private final MidtermViewModel midtermViewModel;
    private MidtermController midtermController;

    private final JLabel instructionLabel = new JLabel(" ");
    private final JPanel middlePanel = new JPanel(new BorderLayout(0, 6));
    private final JPanel buttonPanel = new JPanel(new FlowLayout());

    /** Shows the words in step 1 and the result in step 3. */
    private final JTextArea paperArea = new JTextArea();
    /** Where the player types in step 2. */
    private final JTextArea answerArea = new JTextArea(3, 40);
    private final JLabel cheatSheetLabel = new JLabel(" ");

    /** How many words go on one line of the paper. */
    private static final int WORDS_PER_LINE = 4;

    /** Ticks once a second while the words are on screen. */
    private final Timer clock;
    private int secondsLeft = 0;

    public MidtermView(MidtermViewModel midtermViewModel, HudViewModel hudViewModel) {
        this.midtermViewModel = midtermViewModel;
        midtermViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        add(new StatsPanel(hudViewModel), BorderLayout.NORTH);

        instructionLabel.setFont(instructionLabel.getFont().deriveFont(Font.BOLD));

        // A text area (not a label) because eight words, or a result of a
        // few sentences, need to wrap onto several lines.
        paperArea.setEditable(false);
        paperArea.setFocusable(false);
        paperArea.setLineWrap(true);
        paperArea.setWrapStyleWord(true);
        paperArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        answerArea.setLineWrap(true);
        answerArea.setWrapStyleWord(true);

        JPanel body = new JPanel(new BorderLayout(0, 6));
        body.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        body.add(instructionLabel, BorderLayout.NORTH);
        body.add(middlePanel, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        clock = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                oneSecondPassed();
            }
        });
    }

    /** Given by AppBuilder once the midterm use case has been built. */
    public void setMidtermController(MidtermController midtermController) {
        this.midtermController = midtermController;
    }

    public String getViewName() {
        return midtermViewModel.getViewName();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        MidtermState state = midtermViewModel.getState();
        if (state.isFinished()) {
            showResult(state);
        } else {
            // A state that is not finished is a paper that was just handed out.
            showWords(state);
        }
    }

    /** Step 1: the words are on screen and the clock starts. */
    private void showWords(MidtermState state) {
        secondsLeft = state.getSecondsToMemorize();
        showTimeLeft();

        paperArea.setFont(paperArea.getFont().deriveFont(Font.BOLD, 20f));
        paperArea.setText(layOutPaper(state.getWords()));

        middlePanel.removeAll();
        middlePanel.add(paperArea, BorderLayout.CENTER);
        buttonPanel.removeAll();
        refresh();

        clock.restart();
    }

    /** Called by the clock. Counts down, and hides the words when time is up. */
    private void oneSecondPassed() {
        secondsLeft = secondsLeft - 1;
        if (secondsLeft > 0) {
            showTimeLeft();
            return;
        }
        clock.stop();
        showAnswerBox(midtermViewModel.getState());
    }

    private void showTimeLeft() {
        if (secondsLeft == 1) {
            instructionLabel.setText("Memorise these words. 1 second left.");
        } else {
            instructionLabel.setText("Memorise these words. " + secondsLeft + " seconds left.");
        }
    }

    /** Step 2: the words are gone and the player types what they remember. */
    private void showAnswerBox(final MidtermState state) {
        instructionLabel.setText("Time is up. Type every word you remember, with spaces between them.");
        answerArea.setText("");

        // With a Cheat Sheet, a couple of the words are still there to read.
        if (state.getCheatSheetWords().isEmpty()) {
            cheatSheetLabel.setText(" ");
        } else {
            cheatSheetLabel.setText("Your Cheat Sheet says: "
                    + joinWords(state.getCheatSheetWords(), ", "));
        }

        middlePanel.removeAll();
        middlePanel.add(new JScrollPane(answerArea), BorderLayout.CENTER);
        middlePanel.add(cheatSheetLabel, BorderLayout.SOUTH);

        JButton handInButton = new JButton("Hand in");
        handInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (midtermController != null) {
                    midtermController.submit(state.getWords(), answerArea.getText());
                }
            }
        });
        buttonPanel.removeAll();
        buttonPanel.add(handInButton);
        refresh();

        // Put the cursor in the box so the player can start typing at once.
        answerArea.requestFocusInWindow();
    }

    /** Step 3: the paper has been marked. */
    private void showResult(MidtermState state) {
        // Normally the clock has already stopped. This is for the rare
        // case where something went wrong while the words were still up.
        clock.stop();

        instructionLabel.setText("Pens down.");
        paperArea.setFont(paperArea.getFont().deriveFont(Font.PLAIN, 13f));
        paperArea.setText(state.getResultMessage());

        middlePanel.removeAll();
        middlePanel.add(new JScrollPane(paperArea), BorderLayout.CENTER);

        JButton leaveButton = new JButton("Leave the Exam Centre");
        leaveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (midtermController != null) {
                    midtermController.leave();
                }
            }
        });
        buttonPanel.removeAll();
        buttonPanel.add(leaveButton);
        refresh();
    }

    /** Swing needs to be told that the panels' contents changed. */
    private void refresh() {
        middlePanel.revalidate();
        middlePanel.repaint();
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    /** The words in rows of four, so a line never breaks in an odd place. */
    private String layOutPaper(List<String> words) {
        String text = "";
        for (int i = 0; i < words.size(); i++) {
            if (i > 0) {
                if (i % WORDS_PER_LINE == 0) {
                    text = text + "\n";
                } else {
                    text = text + "    ";
                }
            }
            text = text + words.get(i);
        }
        return text;
    }

    private String joinWords(List<String> words, String separator) {
        String text = "";
        for (int i = 0; i < words.size(); i++) {
            if (i > 0) {
                text = text + separator;
            }
            text = text + words.get(i);
        }
        return text;
    }
}
