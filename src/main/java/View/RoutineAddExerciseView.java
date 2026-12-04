package View;

import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseController;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseState;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModel;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.util.Objects;
// TODO: CHANGE REPSORTIME to REPSorDISTANCE, CONSEQUENTLY ALSO CHANGE THE TIME SELECTOR TO DISTANCE SELECTOR
// TODO: CHANGE WEIGHTorPACE to WEIGHTorTIME, CONSEQUENTLY ALSO CHANGE PACE SELECTOR TO TIME SELECTOR
// TODO: ADD PACE AUTO CALCULATOR WHILE IN DISTANCE AND TIME SELECTOR
// TODO: AUTO SELECT REPS AND WEIGHT OR DISTANCE AND TIME BASED ON EXERCISE TYPE (FOR CUSTOM EXERCISE LIBRE)
public class RoutineAddExerciseView extends JPanel implements RoutineAddExerciseViewModelListener {

    private static final Color ACCENT = new Color(252, 82, 0);
    private RoutineAddExerciseController controller;
    private final RoutineAddExerciseViewModel viewModel;
    private final JTextField titleField = new JTextField(22);
    private final JTextField descriptionField = new JTextField(22);
    private final JTextField setsField = new JTextField(10);
    private static final double KG_PER_LB = 0.45359237;
    private static final double METRES_PER_MILE = 1609.344;
    private static final double METRES_PER_KM = 1000.0;

    private final WheelPicker repsWheel = integerWheel("Reps");
    private final TimePicker durationPicker = new TimePicker("Duration");
    private final WheelPicker weightWheel = integerWheel("Weight");
    private final WheelPicker weightUnitWheel = unitWheel("Weight unit", "kg", "lbs", 52);
    private final TimePicker pacePicker = new TimePicker("Pace duration");
    private final WheelPicker paceUnitWheel = unitWheel("Pace unit", "time/km", "time/mile", 82);
    private final CardLayout repsOrTimeLayout = new CardLayout();
    private final JPanel repsOrTimeCards = new JPanel(repsOrTimeLayout);
    private final CardLayout weightOrPaceLayout = new CardLayout();
    private final JPanel weightOrPaceCards = new JPanel(weightOrPaceLayout);
    private final JComboBox<String> repsOrTimeSelector =
            new JComboBox<>(new String[]{"Reps", "Time"});
    private final JComboBox<String> weightOrPaceSelector =
            new JComboBox<>(new String[]{"Weight", "Pace"});
    private String routineName;
    private final JLabel errorLabel = new JLabel(" ");

    public RoutineAddExerciseView(RoutineAddExerciseViewModel routineAddExerciseViewModel, Runnable onCancel) {
        this.viewModel = routineAddExerciseViewModel;

        // The full-size overlay centers its smaller form panel.
        setLayout(new GridBagLayout());
        setOpaque(false);
        // Keep keyboard focus traversal within the overlay.
        setFocusCycleRoot(true);
        setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());

        // Consume mouse input on the dimmed part of the overlay.
        addMouseListener(new MouseAdapter() {});
        addMouseMotionListener(new MouseAdapter() {});
        addMouseWheelListener(event -> event.consume());

        JPanel form = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(getBackground());
                copy.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                copy.dispose();
                super.paintComponent(g);
            }
        };

        form.setOpaque(false);
        form.setBackground(Color.WHITE);
        form.setLayout(new BorderLayout(0, 14));
        form.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Card label
        JLabel heading = new JLabel("New Exercise");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        form.add(heading, BorderLayout.NORTH);

        // Stack labeled fields vertically inside the centered overlay.
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);
        titleField.putClientProperty("JTextField.placeholderText", "e.g. Bench Press");
        descriptionField.putClientProperty("JTextField.placeholderText", "Exercise description");
        addField(fields, RoutineAddExerciseViewModel.EXERCISE_LABEL, titleField);
        addField(fields, "Description", descriptionField);
        addField(fields, RoutineAddExerciseViewModel.SET_LABEL, setsField);
        repsOrTimeCards.setOpaque(false);
        repsOrTimeCards.add(wheelRow(repsWheel), "Reps");
        repsOrTimeCards.add(durationPicker, "Time");
        weightOrPaceCards.setOpaque(false);
        weightOrPaceCards.add(wheelRow(weightWheel, weightUnitWheel), "Weight");
        weightOrPaceCards.add(wheelRow(pacePicker, TimePicker.column(paceUnitWheel, "unit")), "Pace");
        addPickerField(fields, "Reps or time", repsOrTimeSelector, repsOrTimeCards);
        addPickerField(fields, "Weight or pace", weightOrPaceSelector, weightOrPaceCards);
        repsOrTimeSelector.addActionListener(event -> updatePickerModes());
        weightOrPaceSelector.addActionListener(event -> updatePickerModes());
        errorLabel.setForeground(new Color(180, 30, 30));
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(errorLabel);
        JLabel storageNote = new JLabel("Currently, only the exercise name is saved.");
        storageNote.setForeground(Color.DARK_GRAY);
        storageNote.setFont(storageNote.getFont().deriveFont(11f));
        storageNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(Box.createVerticalStrut(4));
        fields.add(storageNote);
        // Allow the form to fit smaller windows without clipping the pickers.
        JScrollPane fieldScroll = new JScrollPane(fields);
        fieldScroll.setBorder(BorderFactory.createEmptyBorder());
        fieldScroll.setOpaque(false);
        fieldScroll.getViewport().setOpaque(false);
        fieldScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        fieldScroll.getVerticalScrollBar().setUnitIncrement(16);
        Dimension fieldSize = fields.getPreferredSize();
        fieldScroll.setPreferredSize(new Dimension(fieldSize.width + 18, fieldSize.height));
        fieldScroll.setMinimumSize(new Dimension(0, 80));
        form.add(fieldScroll, BorderLayout.CENTER);

        // Submit button
        JButton submitButton = new JButton(RoutineAddExerciseViewModel.ADD_EXERCISE_LABEL);
        submitButton.setBackground(ACCENT);
        submitButton.setForeground(Color.WHITE);
        submitButton.putClientProperty("JButton.buttonType", "roundRect");
        JButton cancelButton = new JButton(RoutineAddExerciseViewModel.CANCEL_BUTTON_LABEL);
        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 8));
        actions.setOpaque(false);
        actions.add(submitButton);
        actions.add(cancelButton);
        form.add(actions, BorderLayout.SOUTH);
        add(form);

        // Action listeners attached to each component of JPanel
        submitButton.addActionListener(event -> submit());
        // Enter in any text field submits the complete form.
        for (JTextField field : new JTextField[]{titleField, descriptionField,
                setsField}) {
            field.addActionListener(event -> submit());
        }
        cancelButton.addActionListener(event -> onCancel.run());
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), RoutineAddExerciseViewModel.CANCEL_BUTTON_LABEL);
        getActionMap().put(RoutineAddExerciseViewModel.CANCEL_BUTTON_LABEL, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onCancel.run();
            }
        });

        // One persistent view, one persistent listener.
        viewModel.addListener(this);
        stateChanged();
        setVisible(false);
    }

    public void setRoutineAddExerciseController(RoutineAddExerciseController routineAddExerciseController) {
        this.controller = routineAddExerciseController;
    }

    private void addField(JPanel fields, String label, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setOpaque(false);
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setLabelFor(field);
        row.add(fieldLabel, BorderLayout.NORTH);
        field.putClientProperty("FlatLaf.style", "arc: 12");
        row.add(field, BorderLayout.CENTER);
        addFormRow(fields, row);
    }

    private void addPickerField(JPanel fields, String label, JComboBox<String> selector, JPanel cards) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setLabelFor(selector);
        header.add(fieldLabel, BorderLayout.WEST);
        header.add(selector, BorderLayout.EAST);
        row.add(header, BorderLayout.NORTH);
        row.add(cards, BorderLayout.CENTER);
        addFormRow(fields, row);
    }

    private void addFormRow(JPanel fields, JPanel row) {
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        fields.add(row);
        fields.add(Box.createVerticalStrut(8));
    }

    private void updatePickerModes() {
        repsOrTimeLayout.show(repsOrTimeCards, (String) repsOrTimeSelector.getSelectedItem());
        weightOrPaceLayout.show(weightOrPaceCards, (String) weightOrPaceSelector.getSelectedItem());
        revalidate();
        repaint();
    }

    private static WheelPicker integerWheel(String name) {
        return new WheelPicker(name, Integer.MAX_VALUE, false, 68, Integer::toString);
    }

    private static WheelPicker unitWheel(String name, String first, String second, int width) {
        return new WheelPicker(name, 1, false, width, i -> i == 0 ? first : second);
    }

    private static JPanel wheelRow(Component... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        row.setOpaque(false);
        for (Component component : components) row.add(component);
        return row;
    }

    /** Independent hour/minute/second wheels; minutes and seconds wrap 0–59. */
    private static final class TimePicker extends JPanel {
        private final WheelPicker hours;
        private final WheelPicker minutes;
        private final WheelPicker seconds;

        TimePicker(String name) {
            super(new FlowLayout(FlowLayout.CENTER, 3, 0));
            setOpaque(false);
            hours = new WheelPicker(name + " hours", Integer.MAX_VALUE, false, 60, Integer::toString);
            minutes = new WheelPicker(name + " minutes", 59, true, 42, TimePicker::twoDigits);
            seconds = new WheelPicker(name + " seconds", 59, true, 42, TimePicker::twoDigits);
            add(column(hours, "hr"));
            add(separator());
            add(column(minutes, "min"));
            add(separator());
            add(column(seconds, "sec"));
        }

        private static JPanel separator() {
            JPanel column = new JPanel(new BorderLayout());
            column.setOpaque(false);
            JLabel colon = new JLabel(":", SwingConstants.CENTER);
            colon.setPreferredSize(new Dimension(5, 76));
            column.add(colon, BorderLayout.CENTER);
            JLabel spacer = new JLabel(" ");
            spacer.setFont(spacer.getFont().deriveFont(11f));
            column.add(spacer, BorderLayout.SOUTH);
            return column;
        }

        private static String twoDigits(int value) {
            return value < 10 ? "0" + value : Integer.toString(value);
        }

        private static JPanel column(WheelPicker wheel, String unit) {
            JPanel column = new JPanel(new BorderLayout());
            column.setOpaque(false);
            column.add(wheel, BorderLayout.CENTER);
            JLabel label = new JLabel(unit, SwingConstants.CENTER);
            label.setFont(label.getFont().deriveFont(11f));
            column.add(label, BorderLayout.SOUTH);
            return column;
        }

        long getSeconds() {
            return 3600L * hours.getValue() + 60L * minutes.getValue() + seconds.getValue();
        }

        void setSeconds(double value) {
            long limit = 3600L * Integer.MAX_VALUE + 3599;
            long total = Math.max(0L, Math.min(limit, Math.round(value)));
            hours.setValue((int) (total / 3600));
            minutes.setValue((int) ((total / 60) % 60));
            seconds.setValue((int) (total % 60));
        }
    }

    private static int asWheelInteger(double value) {
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, Math.round(value)));
    }

    private void submit() {
        if (controller == null) {
            throw new IllegalStateException("Add exercise controller has not been injected.");
        }
        if (routineName == null || routineName.isBlank()) {
            errorLabel.setText("No routine selected.");
            return;
        }

        // Only sets still needs text parsing. Picker values are already numeric.
        final int sets;
        try {
            sets = Integer.parseInt(setsField.getText().strip());
            if (sets < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            errorLabel.setText("Sets must be a non-negative integer.");
            return;
        }

        final boolean timeSelected = "Time".equals(repsOrTimeSelector.getSelectedItem());
        final boolean paceSelected = "Pace".equals(weightOrPaceSelector.getSelectedItem());
        final double repsOrTime = timeSelected ? durationPicker.getSeconds() : repsWheel.getValue();
        // Store weight in kg and pace in seconds per metre (SI).
        final double weightOrPace = paceSelected
                ? pacePicker.getSeconds() / (paceUnitWheel.getValue() == 0 ? METRES_PER_KM : METRES_PER_MILE)
                : weightWheel.getValue() * (weightUnitWheel.getValue() == 0 ? 1.0 : KG_PER_LB);

        RoutineAddExerciseState state = viewModel.getState();
        state.setExerciseName(titleField.getText());
        state.setExerciseDescription(descriptionField.getText());
        state.setSets(sets);
        state.setRepsOrTime(repsOrTime);
        state.setWeightOrPace(weightOrPace);
        state.setRepsOrTime((String) repsOrTimeSelector.getSelectedItem());
        state.setWeightOrPace((String) weightOrPaceSelector.getSelectedItem());
        state.setErrorMessage(null);
        errorLabel.setText(" ");

        // The current use case accepts only names, not the other draft fields.
        controller.execute(routineName, state.getExerciseName());
    }

    /** Reset and display the same overlay for a new exercise in this routine. */
    public void open(String routineName) {
        this.routineName = Objects.requireNonNull(routineName);
        // Restore default units and clear inactive mode drafts for each new exercise.
        weightUnitWheel.setValue(0);
        paceUnitWheel.setValue(0);
        repsWheel.setValue(0);
        weightWheel.setValue(0);
        durationPicker.setSeconds(0);
        pacePicker.setSeconds(0);
        viewModel.setState(new RoutineAddExerciseState());
        viewModel.notifyStateChanged();
        setVisible(true);
        SwingUtilities.invokeLater(() -> {
            if (isShowing()) {
                titleField.requestFocusInWindow();
            }
        });
    }

    public void close() {
        setVisible(false);
    }

    @Override
    public void stateChanged() {
        RoutineAddExerciseState state = viewModel.getState();
        titleField.setText(state.getExerciseName());
        descriptionField.setText(state.getExerciseDescription());
        setsField.setText(Integer.toString(state.getSets()));
        repsOrTimeSelector.setSelectedItem(state.getRepsOrTimeLabel());
        weightOrPaceSelector.setSelectedItem(state.getWeightOrPaceLabel());
        // Convert canonical values back to the currently selected display units.
        // Keep inactive picker drafts intact while switching modes.
        if ("Time".equals(state.getRepsOrTimeLabel())) {
            durationPicker.setSeconds(state.getRepsOrTime());
        } else {
            repsWheel.setValue(asWheelInteger(state.getRepsOrTime()));
        }
        if ("Pace".equals(state.getWeightOrPaceLabel())) {
            pacePicker.setSeconds(state.getWeightOrPace()
                    * (paceUnitWheel.getValue() == 0 ? METRES_PER_KM : METRES_PER_MILE));
        } else {
            weightWheel.setValue(asWheelInteger(state.getWeightOrPace()
                    / (weightUnitWheel.getValue() == 0 ? 1.0 : KG_PER_LB)));
        }
        updatePickerModes();
        String error = state.getErrorMessage();
        errorLabel.setText(error == null || error.isEmpty() ? " " : error);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D copy = (Graphics2D) g.create();
        copy.setColor(new Color(0, 0, 0, 100));
        copy.fillRect(0, 0, getWidth(), getHeight());
        copy.dispose();
    }
}



