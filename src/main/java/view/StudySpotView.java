package view;

import interface_adapter.hud.HudViewModel;
import interface_adapter.study_spot.StudySpotController;
import interface_adapter.study_spot.StudySpotState;
import interface_adapter.study_spot.StudySpotViewModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * The Race for a Robarts Seat screen. The player presses Start, waits
 * for a seat to come up and clicks as fast as they can.
 *
 * This view runs the timers, because only the screen knows when the
 * click happened. It never judges the click: the time goes to the
 * StudySpotController, and the use case decides how the race went.
 */
public class StudySpotView extends JPanel
        implements PropertyChangeListener {

    private final StudySpotViewModel studySpotViewModel;

    private StudySpotController controller;

    private final JLabel titleLabel = new JLabel("Race for a Robarts Seat");
    private final JLabel messageLabel = new JLabel("Ready to find a seat?");
    private final JLabel resultLabel = new JLabel(" ");
    private final JButton playButton = new JButton("Start");
    private final JButton backButton = new JButton("Back");
    private final Random random = new Random();

    private Timer timer;
    private long startTime;
    private boolean waiting = false;
    private boolean ready = false;
    private boolean finished = false;

    public StudySpotView(StudySpotViewModel studySpotViewModel, HudViewModel hudViewModel) {

        this.studySpotViewModel = studySpotViewModel;

        setLayout(new BorderLayout());

        add(new StatsPanel(hudViewModel), BorderLayout.NORTH);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 20f)
        );

        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        resultLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel body = new JPanel(new GridLayout(4, 1, 0, 12));

        body.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        body.add(titleLabel);
        body.add(messageLabel);
        body.add(playButton);
        body.add(resultLabel);

        add(body, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout());

        actionPanel.add(backButton);

        add(actionPanel, BorderLayout.SOUTH);

        playButton.setOpaque(true);
        playButton.setContentAreaFilled(true);
        playButton.setBorderPainted(false);

        playButton.addActionListener(e -> handleClick());
        backButton.addActionListener(e -> {
            if (controller != null) {
                controller.leave();
            }
        });

        studySpotViewModel.addPropertyChangeListener(this);
    }

    public void setController(StudySpotController controller) {
        this.controller = controller;
    }


    private void handleClick() {

        if (controller == null || finished) {
            return;
        }

        if (waiting) {
            finishRace(-1, true);
        } else if (ready) {
            long reactionTime =
                    (System.nanoTime() - startTime) / 1_000_000;
            finishRace(reactionTime, false);
        } else {
            startRace();
        }
    }

    private void startRace() {

        waiting = true;
        ready = false;
        finished = false;

        backButton.setEnabled(false);

        messageLabel.setText("Scanning for seats...");
        resultLabel.setText(" ");

        playButton.setText("Wait...");
        playButton.setBackground(Color.RED);
        playButton.setForeground(Color.WHITE);

        int delay = 1000 + random.nextInt(3001);

        timer = new Timer(delay, e -> {

            waiting = false;
            ready = true;

            messageLabel.setText("A seat is available!");

            playButton.setText("CLICK NOW!");
            playButton.setBackground(new Color(0, 150, 0));

            startTime = System.nanoTime();

            timer = new Timer(2000, event -> {
                if (ready && !finished) {
                    finishRace(2000, false);
                }
            });

            timer.setRepeats(false);
            timer.start();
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
        resultLabel.setText(" ");

        playButton.setText("Start");
        playButton.setBackground(Color.LIGHT_GRAY);
        playButton.setForeground(Color.BLACK);

        playButton.setEnabled(true);
        backButton.setEnabled(true);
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

            playButton.setText(state.getResult());

            if ("Great".equals(state.getResult())) {
                playButton.setBackground(new Color(0, 150, 0));
            } else if ("OK".equals(state.getResult())) {
                playButton.setBackground(Color.ORANGE);
            } else {
                playButton.setBackground(Color.RED);
            }
        }

        if (!state.getError().isEmpty()) {
            messageLabel.setText(state.getError());
        }
    }

    public String getViewName() {
        return studySpotViewModel.getViewName();
    }
}
