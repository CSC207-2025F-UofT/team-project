package view;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import use_case.focus.FocusCompletionNotificationException;
import use_case.focus.FocusTimerInputBoundary;
import use_case.focus.TimerState;

/** Standalone demonstration of the same countdown and history used in the study room. */
public class FocusTimerPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final FocusTimerInputBoundary service;
    private final JLabel remaining = new JLabel("", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private final JButton start = new JButton("Start");
    private final JButton pause = new JButton("Pause");
    private final JButton resume = new JButton("Resume");
    private final JButton reset = new JButton("Reset");
    private final JSpinner duration;
    private final Timer timer;
    private final FocusSessionHistoryPanel history;

    public FocusTimerPanel(FocusTimerInputBoundary service) {
        this(service, 1000);
    }

    public FocusTimerPanel(FocusTimerInputBoundary service, int tickMillis) {
        super(new BorderLayout(8, 8));
        if (tickMillis < 1) {
            throw new IllegalArgumentException("Refresh interval must be positive.");
        }
        this.service = service;
        history = new FocusSessionHistoryPanel(service);
        duration = new JSpinner(new SpinnerNumberModel(service.getDurationSeconds() / 60, 1, 1440, 1));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        remaining.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 54));
        add(remaining, BorderLayout.CENTER);
        JPanel commands = new JPanel();
        commands.add(new JLabel("Minutes:"));
        commands.add(duration);
        commands.add(start);
        commands.add(pause);
        commands.add(resume);
        commands.add(reset);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(commands, BorderLayout.NORTH);
        footer.add(history, BorderLayout.CENTER);
        footer.add(status, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        timer = new Timer(tickMillis, event -> perform(service::tick));
        duration.addChangeListener(event -> perform(() -> service.setDuration((Integer) duration.getValue())));
        start.addActionListener(event -> {
            if (service.hasPendingSave()) {
                perform(service::retrySave);
            } else {
                perform(service::start);
            }
        });
        pause.addActionListener(event -> perform(service::pause));
        resume.addActionListener(event -> perform(service::resume));
        reset.addActionListener(event -> perform(service::reset));
        refresh();
    }

    public void stopTimer() {
        timer.stop();
    }

    private void perform(Runnable action) {
        String message = " ";
        try {
            action.run();
            if (service.getState() == TimerState.COMPLETED) {
                message = "Session complete.";
                history.refreshHistory();
            }
        } catch (FocusCompletionNotificationException failure) {
            history.refreshHistory();
            message = "Session saved; Luna reward will need a retry.";
        } catch (IllegalStateException failure) {
            message = "Not saved. Select Retry save.";
        }
        status.setText(message);
        if (service.getState() == TimerState.RUNNING) {
            timer.start();
        } else {
            timer.stop();
        }
        refresh();
    }

    private void refresh() {
        int seconds = service.getRemainingSeconds();
        remaining.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
        int state = service.getState();
        boolean pending = service.hasPendingSave();
        boolean ready = state == TimerState.READY || state == TimerState.COMPLETED;
        start.setText(pending ? "Retry save" : "Start");
        start.setEnabled(ready);
        pause.setEnabled(state == TimerState.RUNNING);
        resume.setEnabled(state == TimerState.PAUSED);
        reset.setEnabled(!pending && state != TimerState.READY);
        duration.setEnabled(!pending && ready);
    }
}
