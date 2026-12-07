package view;

import interface_adapter.hud.HudViewModel;
import interface_adapter.study_spot.StudySpotController;
import interface_adapter.study_spot.StudySpotState;
import interface_adapter.study_spot.StudySpotViewModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * The Race for a Robarts Seat screen. The player presses Start, waits
 * for a seat to come up and clicks as fast as they can.
 *
 * This view runs the timers, because only the screen knows when the
 * click happened. It never judges the click: the time goes to the
 * StudySpotController, and the use case decides how the race went.
 */
public class StudySpotView extends JPanel implements PropertyChangeListener {

    /** A seat comes up after a random wait between these two, in milliseconds. */
    private static final int SHORTEST_WAIT = 1000;
    private static final int LONGEST_WAIT = 4000;
    /** If the player has not clicked this long after a seat came up, it is gone. */
    private static final int GIVE_UP_AFTER = 2000;

    private final StudySpotViewModel studySpotViewModel;
    private StudySpotController controller;

    private final JLabel messageLabel = Theme.label("Ready to find a seat?");
    private final JLabel resultLabel = Theme.note(" ");
    private final JButton playButton = Theme.button("Start");
    private final JButton backButton = Theme.primaryButton("Back");
    private final Random random = new Random();

    private Timer timer;
    private long startTime;
    /** True between pressing Start and a seat coming up. A click now is too early. */
    private boolean waiting = false;
    /** True once a seat has come up and the clock is running. */
    private boolean ready = false;
    private boolean finished = false;

    public StudySpotView(StudySpotViewModel studySpotViewModel, HudViewModel hudViewModel) {
        this.studySpotViewModel = studySpotViewModel;

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        add(new StatsPanel(hudViewModel), BorderLayout.NORTH);

        JLabel titleLabel = Theme.heading("Race for a Robarts Seat");
        messageLabel.setFont(Theme.TEXT_FONT.deriveFont(16f));
        playButton.setFont(Theme.HEADING_FONT);
        playButton.setPreferredSize(new Dimension(320, 110));
        playButton.setMaximumSize(new Dimension(320, 110));

        // Everything in one column, in the middle of the card.
        JPanel column = Theme.clearPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(CENTER_ALIGNMENT);
        playButton.setAlignmentX(CENTER_ALIGNMENT);
        resultLabel.setAlignmentX(CENTER_ALIGNMENT);
        column.add(titleLabel);
        column.add(Box.createVerticalStrut(10));
        column.add(messageLabel);
        column.add(Box.createVerticalStrut(22));
        column.add(playButton);
        column.add(Box.createVerticalStrut(14));
        column.add(resultLabel);

        JPanel card = Theme.card();
        card.setLayout(new GridBagLayout());
        card.add(column);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(backButton);

        JPanel body = new JPanel(new BorderLayout(0, Theme.PADDING));
        body.setOpaque(false);
        body.setBorder(Theme.padding(Theme.PADDING));
        body.add(card, BorderLayout.CENTER);
        body.add(buttonPanel, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                handleClick();
            }
        });
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (controller != null) {
                    controller.leave();
                }
            }
        });

        studySpotViewModel.addPropertyChangeListener(this);
        resetGame();
    }

    /** Given by AppBuilder once the race use case has been built. */
    public void setController(StudySpotController controller) {
        this.controller = controller;
    }

    public String getViewName() {
        return studySpotViewModel.getViewName();
    }

    /** The big button does three jobs: start the race, a click that is too early, the real click. */
    private void handleClick() {
        if (controller == null || finished) {
            return;
        }

        if (waiting) {
            finishRace(-1, true);
        } else if (ready) {
            long reactionTime = (System.nanoTime() - startTime) / 1_000_000;
            finishRace(reactionTime, false);
        } else {
            startRace();
        }
    }

    private void startRace() {
        waiting = true;
        ready = false;
        finished = false;

        // You do not walk out halfway through a race.
        backButton.setEnabled(false);

        messageLabel.setText("Scanning for seats...");
        resultLabel.setText(" ");
        showButton("Wait...", Theme.BAD);

        int delay = SHORTEST_WAIT + random.nextInt(LONGEST_WAIT - SHORTEST_WAIT + 1);
        timer = new Timer(delay, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                seatCameUp();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    /** A seat is free: the button turns green and the clock starts. */
    private void seatCameUp() {
        waiting = false;
        ready = true;

        messageLabel.setText("A seat is available!");
        showButton("CLICK NOW!", Theme.GOOD);
        startTime = System.nanoTime();

        timer = new Timer(GIVE_UP_AFTER, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (ready && !finished) {
                    finishRace(GIVE_UP_AFTER, false);
                }
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void finishRace(long reactionTime, boolean earlyClick) {
        if (timer != null) {
            timer.stop();
        }

        waiting = false;
        ready = false;
        finished = true;

        playButton.setEnabled(false);
        backButton.setEnabled(true);

        controller.execute(reactionTime, earlyClick);
    }

    /** Puts the screen back to how it looks before a race. */
    private void resetGame() {
        if (timer != null) {
            timer.stop();
        }

        waiting = false;
        ready = false;
        finished = false;
        startTime = 0;

        messageLabel.setText("Ready to find a seat?");
        resultLabel.setText("Press Start, then click as soon as the button turns green.");
        showButton("Start", Theme.NAVY);

        playButton.setEnabled(true);
        backButton.setEnabled(true);
    }

    private void showButton(String text, Color color) {
        playButton.setText(text);
        playButton.setBackground(color);
        playButton.setForeground(Color.WHITE);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        StudySpotState state = studySpotViewModel.getState();

        // A state with nothing in it means a new race is about to start.
        if (state.getResult().isEmpty() && state.getError().isEmpty()) {
            resetGame();
        }

        if (!state.getResult().isEmpty()) {
            messageLabel.setText(state.getMessage());

            if (state.getReactionTime() < 0) {
                resultLabel.setText(state.getResult() + " - Early click");
            } else {
                resultLabel.setText(state.getResult() + " - " + state.getReactionTime() + " ms");
            }

            // The button is switched off now, so show the result on it
            // in the result's colour.
            playButton.setEnabled(true);
            if ("Great".equals(state.getResult())) {
                showButton(state.getResult(), Theme.GOOD);
            } else if ("OK".equals(state.getResult())) {
                showButton(state.getResult(), Theme.WARNING);
            } else {
                showButton(state.getResult(), Theme.BAD);
            }
        }

        if (!state.getError().isEmpty()) {
            messageLabel.setText(state.getError());
        }
    }
}
