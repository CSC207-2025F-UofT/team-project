package View.Routine_Views;

import View.WheelPicker;
import View.Exercise_Views.ExerciseSearchView;
import View.Exercise_Views.ExerciseApiWorker;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsController;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsViewModel;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsViewModelListener;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsState;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.HierarchyEvent;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import interface_adapter.Search_exercise.SearchExerciseController;
import interface_adapter.Search_exercise.SearchExerciseViewModel;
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
import java.util.Locale;
public class RoutineAddExerciseView extends JPanel implements RoutineAddExerciseViewModelListener,
        SearchExerciseInstructionsViewModelListener {

    private static final Color ACCENT = new Color(252, 82, 0);
    private RoutineAddExerciseController controller;
    private final RoutineAddExerciseViewModel viewModel;
    private final JTextField titleField = new JTextField(22);
    private final JTextArea descriptionField = new JTextArea(5, 22);
    private final ExerciseSearchView exerciseSearchView = new ExerciseSearchView(
            "routine add exercise", RoutineAddExerciseViewModel.EXERCISE_LABEL, titleField);
    private SearchExerciseInstructionsViewModel instructionsViewModel;
    private SearchExerciseInstructionsController instructionsController;
    private volatile String pendingInstructionRequest;
    private String autoFilledDescription;
    private final JTextField setsField = new JTextField(10);
    private static final double KG_PER_LB = 0.45359237;
    private static final double METRES_PER_MILE = 1609.344;
    private static final double METRES_PER_KM = 1000.0;

    private final WheelPicker repsWheel = integerWheel("Reps");
    private final WheelPicker distanceWheel = integerWheel("Distance whole units");
    private final WheelPicker distanceFractionWheel =
            new WheelPicker("Distance hundredths", 99, true, 48, i -> String.format(Locale.ROOT, "%02d", i));
    private final WheelPicker distanceUnitWheel = unitWheel("Distance unit", "km", "miles", 62);
    private final WheelPicker weightWheel = integerWheel("Weight");
    private final WheelPicker weightUnitWheel = unitWheel("Weight unit", "kg", "lbs", 52);
    private final TimePicker durationPicker = new TimePicker("Duration");
    private final CardLayout repsOrDistanceLayout = new CardLayout();
    private final JPanel repsOrDistanceCards = new JPanel(repsOrDistanceLayout);
    private final CardLayout weightOrTimeLayout = new CardLayout();
    private final JPanel weightOrTimeCards = new JPanel(weightOrTimeLayout);
    private final JComboBox<String> repsOrDistanceSelector =
            new JComboBox<>(new String[]{"Reps", "Distance"});
    private final JComboBox<String> weightOrTimeSelector =
            new JComboBox<>(new String[]{"Weight", "Time"});
    private String routineName;
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel paceLabel = new JLabel(" ");
    private final JPanel pacePanel = new JPanel(new BorderLayout(0, 3));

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
            public Dimension getPreferredSize() {
                Dimension preferred = super.getPreferredSize();
                // Fit the preferred card inside the overlay before GridBagLayout
                // can fall back to the much smaller minimum size.
                int width = Math.max(360, Math.min(420, preferred.width));
                int height = preferred.height;
                int availableWidth = RoutineAddExerciseView.this.getWidth();
                int availableHeight = RoutineAddExerciseView.this.getHeight();
                if (availableWidth > 0) width = Math.min(width, Math.max(1, availableWidth - 32));
                if (availableHeight > 0) height = Math.min(height, Math.max(1, availableHeight - 32));
                return new Dimension(width, height);
            }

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
        JPanel fields = new ScrollableFields();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);
        titleField.putClientProperty("JTextField.placeholderText", "e.g. Bench Press");
        descriptionField.putClientProperty("JTextField.placeholderText", "Exercise description");
        fields.add(exerciseSearchView);
        fields.add(Box.createVerticalStrut(8));
        addDescriptionField(fields);
        addField(fields, RoutineAddExerciseViewModel.SET_LABEL, setsField);
        repsOrDistanceCards.setOpaque(false);
        repsOrDistanceCards.add(wheelRow(repsWheel), "Reps");
        repsOrDistanceCards.add(wheelRow(distanceWheel, new JLabel("."),
                distanceFractionWheel, distanceUnitWheel), "Distance");
        weightOrTimeCards.setOpaque(false);
        weightOrTimeCards.add(wheelRow(weightWheel, weightUnitWheel), "Weight");
        weightOrTimeCards.add(durationPicker, "Time");
        addPickerField(fields, "Reps or distance", repsOrDistanceSelector, repsOrDistanceCards);
        addPickerField(fields, "Weight or time", weightOrTimeSelector, weightOrTimeCards);
        repsOrDistanceSelector.addActionListener(event -> updatePickerModes());
        weightOrTimeSelector.addActionListener(event -> updatePickerModes());
        // A derived, read-only value; no controller call is needed when wheels move.
        pacePanel.setBackground(new Color(255, 237, 226));
        pacePanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel paceHeading = new JLabel("Estimated pace");
        paceHeading.setFont(paceHeading.getFont().deriveFont(Font.BOLD, 12f));
        paceLabel.setFont(paceLabel.getFont().deriveFont(Font.BOLD, 16f));
        pacePanel.add(paceHeading, BorderLayout.NORTH);
        pacePanel.add(paceLabel, BorderLayout.CENTER);
        addFormRow(fields, pacePanel);
        for (WheelPicker wheel : new WheelPicker[]{distanceWheel, distanceFractionWheel, distanceUnitWheel}) {
            wheel.addPropertyChangeListener("value", event -> updatePace());
        }
        durationPicker.addValueChangeListener(this::updatePace);
        errorLabel.setForeground(new Color(180, 30, 30));
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(errorLabel);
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
        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.weightx = 1.0;
        formConstraints.weighty = 1.0;
        formConstraints.insets = new Insets(16, 16, 16, 16);
        add(form, formConstraints);

        // Action listeners attached to each component of JPanel
        submitButton.addActionListener(event -> submit());
        // Enter submits from single-line fields; in the description it inserts a newline.
        for (JTextField field : new JTextField[]{titleField, setsField}) {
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

        exerciseSearchView.setExerciseSelectedAction(this::requestInstructions);
        // A manual edit invalidates an in-flight description lookup.
        titleField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { nameEdited(); }
            @Override public void removeUpdate(DocumentEvent event) { nameEdited(); }
            @Override public void changedUpdate(DocumentEvent event) { nameEdited(); }
        });
        descriptionField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { descriptionEdited(); }
            @Override public void removeUpdate(DocumentEvent event) { descriptionEdited(); }
            @Override public void changedUpdate(DocumentEvent event) { descriptionEdited(); }
        });
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !isShowing()) {
                pendingInstructionRequest = null;
            }
        });

        // One persistent view, one persistent listener.
        viewModel.addListener(this);
        stateChanged();
        setVisible(false);
    }

    public void setSearchExerciseUseCase(SearchExerciseController controller,
                                         SearchExerciseViewModel searchViewModel) {
        exerciseSearchView.setSearchExerciseUseCase(controller, searchViewModel);
    }

    public void setSearchExerciseInstructionsUseCase(
            SearchExerciseInstructionsController controller,
            SearchExerciseInstructionsViewModel viewModel) {
        Objects.requireNonNull(controller);
        Objects.requireNonNull(viewModel);
        if (instructionsViewModel != null) {
            if (instructionsViewModel == viewModel && instructionsController == controller) return;
            throw new IllegalStateException("Instructions use case is already connected.");
        }
        instructionsController = controller;
        instructionsViewModel = viewModel;
        viewModel.addListener(this);
    }

    private void nameEdited() {
        pendingInstructionRequest = null;
        // Do not keep an automatically supplied description for a different exercise.
        // Preserve any description the user has manually edited.
        if (autoFilledDescription != null && autoFilledDescription.equals(descriptionField.getText())) {
            autoFilledDescription = null;
            descriptionField.setText("");
        }
    }

    private void descriptionEdited() {
        pendingInstructionRequest = null;
        autoFilledDescription = null;
    }

    /** Called once per selected suggestion, not on every keystroke. */
    private void requestInstructions(String exerciseName) {
        if (instructionsController == null) return;
        String requestId = UUID.randomUUID().toString();
        pendingInstructionRequest = requestId;
        SearchExerciseInstructionsController useCase = instructionsController;
        ExerciseApiWorker.execute(() -> {
            if (!requestId.equals(pendingInstructionRequest)) return;
            try {
                useCase.execute(exerciseName, requestId);
            } catch (RuntimeException exception) {
                Logger.getLogger(getClass().getName()).log(Level.WARNING,
                        "Exercise instructions lookup failed", exception);
            } finally {
                // The interactor is synchronous and the presenter queues its EDT update first.
                SwingUtilities.invokeLater(() -> {
                    if (requestId.equals(pendingInstructionRequest)) pendingInstructionRequest = null;
                });
            }
        });
    }

    @Override
    public void instructionsChanged() {
        SearchExerciseInstructionsState state = instructionsViewModel.getState();
        if (pendingInstructionRequest == null
                || !pendingInstructionRequest.equals(state.getRequestId())) return;
        pendingInstructionRequest = null;
        String instructions = state.getExerciseInstructions();
        if (instructions != null && !instructions.isBlank()) {
            descriptionField.setText(instructions);
            descriptionField.setCaretPosition(0);
            autoFilledDescription = descriptionField.getText();
        }
    }

    public void setRoutineAddExerciseController(RoutineAddExerciseController routineAddExerciseController) {
        this.controller = routineAddExerciseController;
    }

    /** A bounded, multiline description with its own vertical scrollbar. */
    private void addDescriptionField(JPanel fields) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setOpaque(false);
        JLabel label = new JLabel("Description");
        label.setLabelFor(descriptionField);
        row.add(label, BorderLayout.NORTH);

        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        descriptionField.setFont(titleField.getFont());
        descriptionField.setMargin(new Insets(6, 8, 6, 8));

        JScrollPane descriptionScroll = new JScrollPane(descriptionField,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        descriptionScroll.getVerticalScrollBar().setUnitIncrement(16);
        // Keep the editor at five visible rows even when instructions are long.
        descriptionScroll.setPreferredSize(descriptionScroll.getPreferredSize());
        row.add(descriptionScroll, BorderLayout.CENTER);
        addFormRow(fields, row);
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

    /** The form follows the viewport width instead of clipping its right edge. */
    private static final class ScrollableFields extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }
        @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }
        @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(16, (orientation == SwingConstants.VERTICAL ? visible.height : visible.width) - 16);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private void addFormRow(JPanel fields, JPanel row) {
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        fields.add(row);
        fields.add(Box.createVerticalStrut(8));
    }

    private void updatePickerModes() {
        repsOrDistanceLayout.show(repsOrDistanceCards, (String) repsOrDistanceSelector.getSelectedItem());
        weightOrTimeLayout.show(weightOrTimeCards, (String) weightOrTimeSelector.getSelectedItem());
        updatePace();
        revalidate();
        repaint();
    }

    private double getDistanceInDisplayUnits() {
        return distanceWheel.getValue() + distanceFractionWheel.getValue() / 100.0;
    }

    private double metresPerDistanceUnit() {
        return distanceUnitWheel.getValue() == 0 ? METRES_PER_KM : METRES_PER_MILE;
    }

    private void setDistanceFromMetres(double metres) {
        // Round only for display, to the nearest hundredth of the chosen unit.
        long max = 100L * Integer.MAX_VALUE + 99;
        long hundredths = Math.max(0L, Math.min(max,
                Math.round(metres / metresPerDistanceUnit() * 100.0)));
        distanceWheel.setValue((int) (hundredths / 100));
        distanceFractionWheel.setValue((int) (hundredths % 100));
    }

    private void updatePace() {
        boolean show = "Distance".equals(repsOrDistanceSelector.getSelectedItem())
                && "Time".equals(weightOrTimeSelector.getSelectedItem());
        pacePanel.setVisible(show);
        if (!show) return;

        double distance = getDistanceInDisplayUnits();
        long seconds = durationPicker.getSeconds();
        String unit = distanceUnitWheel.getValue() == 0 ? "/km" : "/mile";
        if (distance <= 0 || seconds <= 0) {
            paceLabel.setText("— " + unit);
            return;
        }
        long paceSeconds = Math.round(seconds / distance);
        paceLabel.setText(formatPace(paceSeconds) + " " + unit);
    }

    private static String formatPace(long seconds) {
        if (seconds >= 3600) {
            return String.format(Locale.ROOT, "%d:%02d:%02d",
                    seconds / 3600, seconds / 60 % 60, seconds % 60);
        }
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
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

        void addValueChangeListener(Runnable listener) {
            for (WheelPicker wheel : new WheelPicker[]{hours, minutes, seconds}) {
                wheel.addPropertyChangeListener("value", event -> listener.run());
            }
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
        exerciseSearchView.dismissResults();
        pendingInstructionRequest = null;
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

        final boolean distanceSelected = "Distance".equals(repsOrDistanceSelector.getSelectedItem());
        final boolean timeSelected = "Time".equals(weightOrTimeSelector.getSelectedItem());
        // Canonical values: metres for distance, kg for weight, seconds for time.
        final double repsOrDistance = distanceSelected
                ? getDistanceInDisplayUnits() * metresPerDistanceUnit() : repsWheel.getValue();
        final double weightOrTime = timeSelected
                ? durationPicker.getSeconds()
                : weightWheel.getValue() * (weightUnitWheel.getValue() == 0 ? 1.0 : KG_PER_LB);

        RoutineAddExerciseState state = viewModel.getState();
        state.setExerciseName(titleField.getText());
        state.setExerciseDescription(descriptionField.getText());
        state.setSets(sets);
        state.setRepsOrDistance(repsOrDistance);
        state.setWeightOrTime(weightOrTime);
        state.setRepsOrDistance((String) repsOrDistanceSelector.getSelectedItem());
        state.setWeightOrTime((String) weightOrTimeSelector.getSelectedItem());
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
        distanceUnitWheel.setValue(0);
        distanceWheel.setValue(0);
        distanceFractionWheel.setValue(0);
        repsWheel.setValue(0);
        weightWheel.setValue(0);
        durationPicker.setSeconds(0);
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
        pendingInstructionRequest = null;
        exerciseSearchView.dismissResults();
        setVisible(false);
    }

    @Override
    public void stateChanged() {
        pendingInstructionRequest = null;
        autoFilledDescription = null;
        RoutineAddExerciseState state = viewModel.getState();
        exerciseSearchView.setSearchTextSilently(state.getExerciseName());
        descriptionField.setText(state.getExerciseDescription());
        descriptionField.setCaretPosition(0);
        setsField.setText(Integer.toString(state.getSets()));
        repsOrDistanceSelector.setSelectedItem(state.getRepsOrDistanceLabel());
        weightOrTimeSelector.setSelectedItem(state.getWeightOrTimeLabel());
        // Convert canonical values back to the currently selected display units.
        // Keep inactive picker drafts intact while switching modes.
        if ("Distance".equals(state.getRepsOrDistanceLabel())) {
            setDistanceFromMetres(state.getRepsOrDistance());
        } else {
            repsWheel.setValue(asWheelInteger(state.getRepsOrDistance()));
        }
        if ("Time".equals(state.getWeightOrTimeLabel())) {
            durationPicker.setSeconds(state.getWeightOrTime());
        } else {
            weightWheel.setValue(asWheelInteger(state.getWeightOrTime()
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