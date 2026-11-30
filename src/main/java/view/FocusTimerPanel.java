package view;
import use_case.focus.FocusTimerService;
import use_case.focus.TimerState;
import javax.swing.*;
import java.awt.*;

public class FocusTimerPanel extends JPanel{
    private final FocusTimerService service;

    private final JLabel timerLabel =
            new JLabel("25:00", SwingConstants.CENTER);

    private final JLabel statusLabel =
            new JLabel("READY", SwingConstants.CENTER);

    private final JSpinner durationInput =
            new JSpinner(
                    new SpinnerNumberModel(25, 1, 1440, 1));

    private final JButton startButton =
            new JButton("Start");

    private final JButton pauseButton =
            new JButton("Pause");

    private final JButton resumeButton =
            new JButton("Resume");

    private final JButton resetButton =
            new JButton("Reset");

    private final Timer timer;

    private final FocusSessionHistoryPanel historyPanel;

    public FocusTimerPanel(FocusTimerService service) {
        this(service, 1000);
    }

    /** A shorter tick interval is intended only for a clearly labelled demonstration. */
    public FocusTimerPanel(FocusTimerService service, int tickMillis) {
        if (tickMillis < 1) {
            throw new IllegalArgumentException("Tick interval must be positive");
        }
        this.service = service;

        historyPanel = new FocusSessionHistoryPanel(service);

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        timerLabel.setFont(
                new Font("SansSerif", Font.BOLD, 60));

        // Title and status
        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(
                new JLabel("Focus Timer",
                        SwingConstants.CENTER),
                BorderLayout.NORTH);

        topPanel.add(statusLabel, BorderLayout.SOUTH);

        // Duration input
        JPanel durationPanel = new JPanel();

        durationPanel.add(new JLabel("Minutes:"));
        durationPanel.add(durationInput);

        // Timer control buttons
        JPanel buttonPanel = new JPanel();

        buttonPanel.add(startButton);
        buttonPanel.add(pauseButton);
        buttonPanel.add(resumeButton);
        buttonPanel.add(resetButton);

        // Bottom section
        JPanel bottomPanel = new JPanel();

        bottomPanel.setLayout(
                new BoxLayout(bottomPanel,
                        BoxLayout.Y_AXIS));

        bottomPanel.add(durationPanel);
        bottomPanel.add(buttonPanel);

        // Add the completed session history
        bottomPanel.add(historyPanel);

        add(topPanel, BorderLayout.NORTH);
        add(timerLabel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Update the countdown every second
        timer = new Timer(tickMillis, e -> {

            try {service.tick(); refreshDisplay();

                if (service.getState() == TimerState.COMPLETED) {stopCompletedTimer();}

            } catch (FocusTimerService.CompletionNotificationException exception) {
                ((Timer) e.getSource()).stop();
                refreshDisplay();
                historyPanel.refreshHistory();
                JOptionPane.showMessageDialog(this,
                        "Your session was saved, but Luna could not be notified.",
                        "Notification Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalStateException exception) {

                ((Timer) e.getSource()).stop(); refreshDisplay();
                historyPanel.refreshHistory();

                JOptionPane.showMessageDialog(
                        this,
                        "Your session is completed, but "
                                + "the history could not be saved.",
                        "Storage Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Change the focus duration
        durationInput.addChangeListener(e -> {

            service.setDuration(
                    (Integer) durationInput.getValue());

            refreshDisplay();
        });

        // Start button
        startButton.addActionListener(e -> {

            service.start();
            timer.start();
            refreshDisplay();
        });

        // Pause button
        pauseButton.addActionListener(e -> {

            service.pause();
            timer.stop();
            refreshDisplay();
        });

        // Resume button
        resumeButton.addActionListener(e -> {

            service.resume();
            timer.start();
            refreshDisplay();
        });

        // Reset button
        resetButton.addActionListener(e -> {

            timer.stop();
            service.reset();
            refreshDisplay();
        });

        durationInput.setValue(
                service.getDurationSeconds() / 60);

        refreshDisplay();
    }

    /** Stop the Swing timer when its owning window closes. */
    public void stopTimer() {
        timer.stop();
    }

    private void stopCompletedTimer() {

        timer.stop();

        historyPanel.refreshHistory();

        JOptionPane.showMessageDialog(
                this,
                "Great work! Focus session completed.");
    }

    private void refreshDisplay() {

        int seconds = service.getRemainingSeconds();

        timerLabel.setText(String.format(
                "%02d:%02d",
                seconds / 60,
                seconds % 60));

        int state = service.getState();

        if (state == TimerState.READY) {

            statusLabel.setText("READY");

        } else if (state == TimerState.RUNNING) {

            statusLabel.setText("RUNNING");

        } else if (state == TimerState.PAUSED) {

            statusLabel.setText("PAUSED");

        } else {

            statusLabel.setText("COMPLETED");
        }

        startButton.setEnabled(
                state == TimerState.READY
                        || state == TimerState.COMPLETED);

        pauseButton.setEnabled(
                state == TimerState.RUNNING);

        resumeButton.setEnabled(
                state == TimerState.PAUSED);

        durationInput.setEnabled(
                state == TimerState.READY
                        || state == TimerState.COMPLETED);
    }
}
