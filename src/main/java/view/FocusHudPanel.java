package view;

import entity.FocusSession;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import use_case.focus.FocusCompletionNotificationException;
import use_case.focus.FocusTimerInputBoundary;
import use_case.focus.TimerState;

/** Compact timer controls for a scene; the service remains responsible for focus rules. */
public final class FocusHudPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final FocusTimerInputBoundary service;
    private final Timer timer;
    private final Dial dial = new Dial();
    private final JButton start = new JButton("Start");
    private final JButton pause = new JButton("Pause");
    private final JButton resume = new JButton("Resume");
    private final JButton reset = new JButton("Reset");
    private final JButton settings = new JButton("Set duration");
    private final JButton sessions = new JButton();
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);

    public FocusHudPanel(FocusTimerInputBoundary service, int tickMillis) {
        if (tickMillis < 1) {
            throw new IllegalArgumentException("Tick interval must be positive");
        }
        this.service = service;
        setOpaque(false);
        setLayout(new BorderLayout(4, 2));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        setPreferredSize(new Dimension(285, 300));

        JLabel title = new JLabel("FOCUS TIME", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        title.setForeground(new Color(88, 70, 70));
        add(title, BorderLayout.NORTH);
        add(dial, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 4));
        footer.setOpaque(false);
        status.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        footer.add(status, BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(2, 2, 4, 4));
        actions.setOpaque(false);
        actions.add(start);
        actions.add(pause);
        actions.add(resume);
        actions.add(reset);
        footer.add(actions, BorderLayout.CENTER);
        footer.add(settings, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        timer = new Timer(tickMillis, event -> perform(service::tick));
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
        settings.addActionListener(event -> changeDuration());
        sessions.addActionListener(event -> showHistory());
        refresh();
    }

    private void perform(Runnable action) {
        String message = " ";
        try {
            action.run();
            if (service.getState() == TimerState.COMPLETED) {
                message = "Session complete";
            }
        } catch (FocusCompletionNotificationException failure) {
            message = "Saved; retry Luna reward";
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

    private void changeDuration() {
        JSpinner minutes = new JSpinner(new SpinnerNumberModel(
                service.getDurationSeconds() / 60, 1, 1440, 1));
        if (JOptionPane.showConfirmDialog(this, minutes, "Focus duration in minutes",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            perform(() -> service.setDuration((Integer) minutes.getValue()));
        }
    }

    private void showHistory() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        StringBuilder text = new StringBuilder();
        List<FocusSession> history = service.getSessions();
        for (int index = history.size() - 1; index >= 0; index--) {
            FocusSession session = history.get(index);
            text.append(session.getDurationSeconds() / 60).append(" min  ·  ")
                    .append(session.getCompletedAt().format(format)).append('\n');
        }
        if (text.length() == 0) {
            text.append("No completed sessions yet.");
        }
        JOptionPane.showMessageDialog(this, text.toString(), "Completed sessions",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public JButton getSessionsButton() {
        return sessions;
    }

    public void stopTimer() {
        timer.stop();
    }

    private void refresh() {
        int state = service.getState();
        boolean pending = service.hasPendingSave();
        start.setText(pending ? "Retry save" : "Start");
        start.setEnabled(state == TimerState.READY || state == TimerState.COMPLETED);
        pause.setEnabled(state == TimerState.RUNNING);
        resume.setEnabled(state == TimerState.PAUSED);
        reset.setEnabled(!pending && state != TimerState.READY);
        settings.setEnabled(!pending && (state == TimerState.READY || state == TimerState.COMPLETED));
        sessions.setText("Sessions: " + service.getSessions().size());
        dial.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(255, 251, 244, 243));
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 50, 50);
        g.setColor(new Color(157, 124, 105));
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 50, 50);
        g.dispose();
        super.paintComponent(graphics);
    }

    private final class Dial extends JPanel {
        private static final long serialVersionUID = 1L;

        Dial() {
            setOpaque(false);
            setPreferredSize(new Dimension(150, 150));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int diameter = Math.min(getWidth() - 18, getHeight() - 12);
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            g.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(228, 216, 206));
            g.drawOval(x, y, diameter, diameter);
            g.setColor(new Color(145, 161, 119));
            int angle = (int) Math.round(360.0 * (service.getDurationSeconds()
                    - service.getRemainingSeconds()) / service.getDurationSeconds());
            if (angle > 0) {
                g.drawArc(x, y, diameter, diameter, 90, -angle);
            }
            int seconds = service.getRemainingSeconds();
            String text = String.format("%02d:%02d", seconds / 60, seconds % 60);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 29));
            g.setColor(new Color(93, 65, 53));
            int textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (getWidth() - textWidth) / 2,
                    (getHeight() + g.getFontMetrics().getAscent()) / 2 - 3);
            g.dispose();
        }
    }
}
