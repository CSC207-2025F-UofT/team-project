package view;

import entity.PuzzleType;
import interface_adapter.daily_scramble.DailyScrambleController;
import interface_adapter.daily_scramble.DailyScrambleState;
import interface_adapter.daily_scramble.DailyScrambleViewModel;
import interface_adapter.daily_scramble.DailyScrambleViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;


/**
 * The Daily Scramble screen: choose a challenge, see today's scramble,
 * hold SPACE for at least 2 seconds, then release to start the timer, and press SPACE again to stop it.
 */
public class DailyScrambleView extends JPanel implements DailyScrambleViewModelListener {

    /** Space Bar hold time, in milliseconds, to start time. */
    private static final int HOLD_MILLIS = 2000;
    /** Frequency of refreshing the timer display */
    private static final int DISPLAY_REFRESH_MILLIS = 10;

    private static final String SELECT_PROMPT = "Select a challenge to see today's scramble.";
    private static final String HOLD_PROMPT = "Hold SPACE for 2 seconds, then release to start the timer";

    /** For stopwatch cycle*/
    private enum TimerPhase {
        /** Waiting (user hasn't started timer yet)*/
        IDLE,
        /** SPACE is held but 2 seconds have not passed yet. */
        HOLDING,
        /** SPACE has been held for 2 seconds, and the timer is ready to start (when SPACE is released)*/
        ARMED,
        /** The timer is running*/
        RUNNING,
        /** Solve finished, already solved, or error: the timer cannot be started. */
        FINISHED
    }

    private final DailyScrambleController controller;

    private final JComboBox<PuzzleType> puzzleDropdown;
    private final JTextArea scrambleArea;
    private final JLabel timerLabel;
    private final JLabel messageLabel;
    private final JButton backButton;
    private final Color defaultTextColor;

    private final Timer holdTimer;
    private final Timer displayTimer;

    private TimerPhase phase = TimerPhase.IDLE;
    private DailyScrambleState.Status currentStatus = DailyScrambleState.Status.NOTHING_SELECTED;
    private PuzzleType currentPuzzle;
    private boolean spaceDown = false;
    private long startNanos;

    public DailyScrambleView(DailyScrambleViewModel viewModel, DailyScrambleController controller) {
        this.controller = controller;
        viewModel.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setFocusable(true);

        JLabel title = new JLabel("Daily Scramble");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // dropdown menu to pick daily challenge
        puzzleDropdown = createPuzzleDropdown();

        JPanel dropdownRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        dropdownRow.add(new JLabel("Challenge:"));
        dropdownRow.add(puzzleDropdown);
        dropdownRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        dropdownRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, dropdownRow.getPreferredSize().height));


        // Scramble Text (wrap-around)
        scrambleArea = new JTextArea(4, 40);
        scrambleArea.setEditable(false);
        scrambleArea.setFocusable(false);
        scrambleArea.setLineWrap(true);
        scrambleArea.setWrapStyleWord(true);
        scrambleArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        JScrollPane scrambleScroll = new JScrollPane(scrambleArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrambleScroll.setFocusable(false);
        scrambleScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrambleScroll.setPreferredSize(new Dimension(560, 110));
        scrambleScroll.setMaximumSize(new Dimension(560, 110));

        // Timer display
        timerLabel = new JLabel(" ");
        timerLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 64));
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        defaultTextColor = timerLabel.getForeground();

        //Instructions, status message(s)
        messageLabel = new JLabel(" ");
        messageLabel.setFont(messageLabel.getFont().deriveFont(16f));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        backButton = new JButton("Back");
        backButton.setFocusable(false);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(e -> controller.switchToLoggedInView());

        add(title);
        add(Box.createVerticalStrut(16));
        add(dropdownRow);
        add(Box.createVerticalStrut(16));
        add(scrambleScroll);
        add(Box.createVerticalStrut(24));
        add(timerLabel);
        add(Box.createVerticalStrut(12));
        add(messageLabel);
        add(Box.createVerticalStrut(24));
        add(backButton);

        // Timers, from javax.swing.Timer
        holdTimer = new Timer(HOLD_MILLIS, e -> armTimer());
        holdTimer.setRepeats(false);
        displayTimer = new Timer(DISPLAY_REFRESH_MILLIS, e -> timerLabel.setText(formatElapsed(elapsedMillis())));

        bindSpaceKey();

        // Show the initial (nothing selected) state
        onStateChanged(viewModel.getState());

    }

    /** The challenge dropdown: starts with nothing selected, and loads a scramble when a puzzle is picked. */
    private JComboBox<PuzzleType> createPuzzleDropdown() {
        JComboBox<PuzzleType> dropdown = new JComboBox<>(PuzzleType.values());
        dropdown.setSelectedIndex(-1);
        dropdown.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("Select a challenge...");
                }
                return this;
            }
        });

        // prevent SPACE from opening dropdown
        dropdown.setFocusable(false);
        dropdown.addActionListener(e -> {
            PuzzleType selected = (PuzzleType) dropdown.getSelectedItem();
            if (selected != null) {
                controller.selectPuzzle(selected);
            }
        });
        return dropdown;
    }

    /** SPACE drives the timer, and this screen takes keyboard focus whenever it is shown. */
    private void bindSpaceKey() {
        // SPACE input
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke("pressed SPACE"), "spacePressed");
        inputMap.put(KeyStroke.getKeyStroke("released SPACE"), "spaceReleased");
        actionMap.put("spacePressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSpacePressed();
            }
        });
        actionMap.put("spaceReleased", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSpaceReleased();
            }
        });

        // Take keyboard focus whenever this screen is shown, so SPACE works straight away
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                requestFocusInWindow();
            }
        });
    }

    public String getViewName() {
        return DailyScrambleViewModel.VIEW_NAME;
    }

    // Updates from the ViewModel

    @Override
    public void onStateChanged(DailyScrambleState state) {
        currentStatus = state.getStatus();
        currentPuzzle = state.getPuzzleType();
        timerLabel.setForeground(defaultTextColor);
        messageLabel.setForeground(defaultTextColor);

        switch (state.getStatus()) {
            case NOTHING_SELECTED:
                puzzleDropdown.setSelectedIndex(-1);
                scrambleArea.setText("");
                timerLabel.setText(" ");
                messageLabel.setText(SELECT_PROMPT);
                phase = TimerPhase.IDLE;
                break;
            case READY_TO_SOLVE:
                scrambleArea.setText(state.getScrambleText());
                scrambleArea.setCaretPosition(0);
                timerLabel.setText("0.00");
                messageLabel.setText(HOLD_PROMPT);
                phase = TimerPhase.IDLE;
                break;
            case ALREADY_SOLVED:
                scrambleArea.setText(state.getScrambleText());
                scrambleArea.setCaretPosition(0);
                timerLabel.setText(state.getSolveTimeText());
                messageLabel.setText("Already Solved! Come back tomorrow for a new scramble.");
                phase = TimerPhase.FINISHED;
                break;
            case SOLVE_SAVED:
                timerLabel.setText(state.getSolveTimeText());
                messageLabel.setText("Solved! Your time has been saved.");
                phase = TimerPhase.FINISHED;
                break;
            case ERROR:
                messageLabel.setForeground(Color.RED);
                messageLabel.setText(state.getErrorMsg());
                phase = TimerPhase.FINISHED;
                break;
            default:
                break;
        }
        puzzleDropdown.setEnabled(true);
        backButton.setEnabled(true);
    }

    // SPACEBAR time logic
    private void onSpacePressed() {
        // Ignore when this view is hidden, and ignore key auto-repeat while SPACE is held down
        if (!isShowing() || spaceDown) {
            return;
        }
        spaceDown = true;

        if (phase == TimerPhase.RUNNING) {
            stopSolve();
        } else if (phase == TimerPhase.IDLE && currentStatus == DailyScrambleState.Status.READY_TO_SOLVE) {
            phase = TimerPhase.HOLDING;
            timerLabel.setText("0.00");
            timerLabel.setForeground(Color.RED);
            messageLabel.setText("Keep holding...");
            puzzleDropdown.setEnabled(false);
            backButton.setEnabled(false);
            holdTimer.restart();
        }
    }

    private void onSpaceReleased() {
        spaceDown = false;

        // cancel if released too early (wait again)
        if (phase == TimerPhase.HOLDING) {
            holdTimer.stop();
            phase = TimerPhase.IDLE;
            timerLabel.setForeground(defaultTextColor);
            messageLabel.setText(HOLD_PROMPT);
            puzzleDropdown.setEnabled(true);
            backButton.setEnabled(true);
        } else if (phase == TimerPhase.ARMED) {
            startSolve();
        }

    }

    /** Called by holdTimer, once SPACE has been held for HOLD_MILLIS. */
    private void armTimer() {
        if (phase != TimerPhase.HOLDING) {
            return;
        }
        phase = TimerPhase.ARMED;
        timerLabel.setForeground(new Color(0, 150, 0));
        messageLabel.setText("Release SPACE to start!");
    }

    /** Called when SPACE is released while ARMED*/
    private void startSolve() {
        if (phase != TimerPhase.ARMED) {
            return;
        }
        phase = TimerPhase.RUNNING;
        startNanos = System.nanoTime();
        timerLabel.setForeground(defaultTextColor);
        messageLabel.setText("Solving... press SPACE to stop.");
        displayTimer.start();
    }

    private void stopSolve() {
        long solveTime = elapsedMillis();
        displayTimer.stop();
        phase = TimerPhase.FINISHED;
        timerLabel.setForeground(defaultTextColor);
        timerLabel.setText(formatElapsed(solveTime));
        messageLabel.setText("Saving...");
        controller.submitSolve(currentPuzzle, solveTime);
        // The presenter then updates the state, and onStateChanged shows the saved time or an error
    }

    private long elapsedMillis() {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }

    /**
     * Formats the live running time. The official saved time comes from the presenter.
     * Only drives the on-screen stopwatch while solving.
     */
    private static String formatElapsed(long millis) {
        long hundredthsTotal = millis / 10;
        long minutes = hundredthsTotal / 6000;
        long seconds = (hundredthsTotal / 100) % 60;
        long hundredths = hundredthsTotal % 100;
        if (minutes > 0) {
            return String.format("%d:%02d.%02d", minutes, seconds, hundredths);
        }
        return String.format("%d.%02d", seconds, hundredths);
    }



}
