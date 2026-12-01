package view;

import interface_adapter.edit_quiz.EditQuizController;
import interface_adapter.edit_quiz.EditQuizViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class EditQuizView extends JPanel implements PropertyChangeListener {
    private static final int GAP = 8;
    private static final int COLUMN_WIDTH = 66;
    private static final int MAX_POINTS = 5;
    private static final Color ERROR_COLOUR = new Color(0xC62828);
    private static final Color SAVED_COLOUR = new Color(0x1E6B2F);

    private final EditQuizViewModel viewModel;
    private final EditQuizController controller;

    private final JButton backButton = new JButton("Back to quiz");
    private final JButton previousButton = new JButton("Previous");
    private final JButton nextButton = new JButton("Next");
    private final JLabel positionLabel = new JLabel(" ");
    private final JButton addQuestionButton = new JButton("Add question");
    private final JButton removeQuestionButton = new JButton("Remove question");
    private final JTextField questionField = new JTextField(40);
    private final JLabel errorLabel = new JLabel(" ");
    private final JPanel optionsPanel = new JPanel();
    private final JButton addOptionButton = new JButton("Add option");
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton undoButton = new JButton("Undo");
    private final JButton saveButton = new JButton("Save quiz");

    private final List<OptionRow> rows = new ArrayList<>();

    /**
     * For each change the use case has accepted, the question it was made on, newest on top.
     * Undo jumps back to that question.
     */
    private final Deque<Integer> changedQuestions = new ArrayDeque<>();

    private final List<ActionListener> backListeners = new ArrayList<>();

    private int currentIndex;

    /** True while the boxes are being filled from the view model, so their listeners stay quiet. */
    private boolean filling;

    private boolean savedSinceOpened;

    private static final class OptionRow {
        private final JTextField textField;
        private final List<JComboBox<Integer>> pointBoxes;
        private final JButton deleteButton;

        private OptionRow(JTextField textField, List<JComboBox<Integer>> pointBoxes, JButton deleteButton) {
            this.textField = textField;
            this.pointBoxes = pointBoxes;
            this.deleteButton = deleteButton;
        }

        private List<Integer> points() {
            List<Integer> points = new ArrayList<>();
            for (JComboBox<Integer> box : pointBoxes) {
                points.add((Integer) box.getSelectedItem());
            }
            return points;
        }
    }

    public EditQuizView(EditQuizViewModel viewModel, EditQuizController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(GAP * 2, GAP * 2, GAP * 2, GAP * 2));
        for (JComponent part : new JComponent[] {
                buildTopRow(), buildNavigationRow(), buildQuestionRow(), buildErrorRow(),
                buildOptionsBox(), buildBottomRow()}) {
            part.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(part);
            add(Box.createVerticalStrut(GAP));
        }

        previousButton.addActionListener(e -> moveTo(currentIndex - 1));
        nextButton.addActionListener(e -> moveTo(currentIndex + 1));
        addQuestionButton.addActionListener(e -> addQuestion());
        removeQuestionButton.addActionListener(e -> removeQuestion());
        addOptionButton.addActionListener(e -> {
            addRow("", new ArrayList<>());
            redrawRows();
        });
        undoButton.addActionListener(e -> undo());
        saveButton.addActionListener(e -> save());
        backButton.addActionListener(e -> requestBackToQuiz());
        questionField.getDocument().addDocumentListener(onAnyEdit());
    }

    /** Starts editing from the saved quiz. Call this each time the screen is shown. */
    public void open() {
        currentIndex = 0;
        changedQuestions.clear();
        savedSinceOpened = false;
        controller.loadQuiz();
    }

    public boolean savedSinceOpened() {
        return savedSinceOpened;
    }

    /** Runs when the user is done editing and wants to go back to the quiz. */
    public void addBackToQuizListener(ActionListener listener) {
        backListeners.add(listener);
    }

    /**
     * Leaves the editor: sends the current question first, then asks about unsaved changes.
     * Used by the Back to quiz button, and by the Quiz menu's Take quiz item.
     */
    public void requestBackToQuiz() {
        if (!sendCurrentQuestionIfChanged()) {
            return;
        }
        if (viewModel.hasUnsavedChanges()) {
            Object[] choices = {"Save", "Discard", "Cancel"};
            int answer = JOptionPane.showOptionDialog(this,
                    "You have changes that are not saved.\nSave them before going back to the quiz?",
                    "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
            if (answer == 0) {
                save();
            }
            else if (answer != 1) {
                return;   // Cancel, or the dialog was closed
            }
        }
        for (ActionListener listener : backListeners) {
            listener.actionPerformed(null);
        }
    }

    // ---- Buttons ----

    private void moveTo(int index) {
        if (sendCurrentQuestionIfChanged()) {
            currentIndex = index;
            showCurrentQuestion();
        }
    }

    /** Adds a blank question and shows it. */
    private void addQuestion() {
        if (sendCurrentQuestionIfChanged()) {
            changedQuestions.push(currentIndex);
            controller.addQuestionAfter(currentIndex);
            currentIndex++;
            showCurrentQuestion();
        }
    }

    /** Removes the question on screen. Its unsent edits are dropped. */
    private void removeQuestion() {
        changedQuestions.push(currentIndex);
        controller.removeQuestion(currentIndex);
        showCurrentQuestion();
    }

    private void undo() {
        if (hasUnsentEdits()) {
            errorLabel.setText(" ");
            showCurrentQuestion();
            return;
        }
        if (!changedQuestions.isEmpty()) {
            currentIndex = changedQuestions.pop();
        }
        controller.undo();
        showCurrentQuestion();
    }

    private void save() {
        if (sendCurrentQuestionIfChanged()) {
            controller.save();
            savedSinceOpened = true;
        }
    }

    /**
    * Sends the question on screen to the use case if it differs from the draft.
    */
    private boolean sendCurrentQuestionIfChanged() {
        if (!hasUnsentEdits()) {
            return true;
        }
        List<String> optionTexts = new ArrayList<>();
        List<List<Integer>> weights = new ArrayList<>();
        for (OptionRow row : rows) {
            optionTexts.add(row.textField.getText());
            weights.add(row.points());
        }
        controller.updateQuestion(currentIndex, questionField.getText(), optionTexts, weights);

        // The call is synchronous: the presenter has already updated the view model
        if (viewModel.getError() != null) {
            return false;
        }
        changedQuestions.push(currentIndex);
        return true;
    }

    private boolean hasUnsentEdits() {
        if (currentIndex >= viewModel.getQuestionCount()) {
            return false;
        }
        if (!questionField.getText().trim().equals(viewModel.getQuestionTexts().get(currentIndex))) {
            return true;
        }
        List<String> savedOptions = viewModel.getOptionTexts().get(currentIndex);
        List<List<Integer>> savedWeights = viewModel.getWeights().get(currentIndex);
        if (rows.size() != savedOptions.size()) {
            return true;
        }
        for (int o = 0; o < rows.size(); o++) {
            OptionRow row = rows.get(o);
            if (!row.textField.getText().trim().equals(savedOptions.get(o))
                    || !row.points().equals(savedWeights.get(o))) {
                return true;
            }
        }
        return false;
    }

    // ---- Redrawing ----

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (viewModel.getError() != null) {
            // Refused: keep what the user typed, so they can fix it
            errorLabel.setText(viewModel.getError());
            refreshControls();
            return;
        }
        errorLabel.setText(" ");
        showCurrentQuestion();
    }

    /** Fills the boxes with the draft's version of the current question. */
    private void showCurrentQuestion() {
        int count = viewModel.getQuestionCount();
        if (count == 0) {
            return;
        }
        currentIndex = Math.max(0, Math.min(currentIndex, count - 1));

        filling = true;
        questionField.setText(viewModel.getQuestionTexts().get(currentIndex));
        rows.clear();
        List<String> optionTexts = viewModel.getOptionTexts().get(currentIndex);
        for (int o = 0; o < optionTexts.size(); o++) {
            addRow(optionTexts.get(o), viewModel.getWeights().get(currentIndex).get(o));
        }
        filling = false;
        redrawRows();
    }

    /** Adds an option row; missing points start at 0. */
    private void addRow(String text, List<Integer> points) {
        JTextField textField = new JTextField(text, 18);
        textField.getDocument().addDocumentListener(onAnyEdit());

        List<JComboBox<Integer>> pointBoxes = new ArrayList<>();
        for (int l = 0; l < viewModel.getLibraryNames().size(); l++) {
            int value = l < points.size() ? points.get(l) : 0;
            JComboBox<Integer> box = new JComboBox<>(pointChoices(value));
            box.setSelectedItem(value);
            box.setPreferredSize(new Dimension(COLUMN_WIDTH, box.getPreferredSize().height));
            box.addActionListener(e -> refreshControls());
            pointBoxes.add(box);
        }

        JButton deleteButton = new JButton("Delete option");
        OptionRow row = new OptionRow(textField, pointBoxes, deleteButton);
        deleteButton.addActionListener(e -> {
            rows.remove(row);
            redrawRows();
        });
        rows.add(row);
    }

    /** Rebuilds the options table from the rows list. */
    private void redrawRows() {
        optionsPanel.removeAll();
        optionsPanel.add(buildRowPanel(new JLabel("Option"), headerLabels(), new JLabel()));
        for (OptionRow row : rows) {
            List<JComponent> cells = new ArrayList<>(row.pointBoxes);
            optionsPanel.add(buildRowPanel(row.textField, cells, row.deleteButton));
        }
        optionsPanel.revalidate();
        optionsPanel.repaint();
        refreshControls();
    }

    /** Enables or disables buttons, and updates the position and status lines. */
    private void refreshControls() {
        if (filling) {
            return;
        }
        int count = viewModel.getQuestionCount();
        positionLabel.setText("Question " + (currentIndex + 1) + " of " + count);
        previousButton.setEnabled(currentIndex > 0);
        nextButton.setEnabled(currentIndex < count - 1);
        removeQuestionButton.setEnabled(count > 1);
        for (OptionRow row : rows) {
            row.deleteButton.setEnabled(rows.size() > viewModel.getMinOptions());
        }
        addOptionButton.setEnabled(rows.size() < viewModel.getMaxOptions());

        boolean unsent = hasUnsentEdits();
        undoButton.setEnabled(unsent || viewModel.canUndo());

        if (viewModel.getMessage() != null && !unsent) {
            statusLabel.setText(viewModel.getMessage());
            statusLabel.setForeground(SAVED_COLOUR);
        }
        else {
            statusLabel.setText(unsent || viewModel.hasUnsavedChanges()
                    ? "Unsaved changes" : "No unsaved changes");
            statusLabel.setForeground(Color.DARK_GRAY);
        }
    }

    // ---- Layout ----

    private JComponent buildTopRow() {
        JLabel title = new JLabel("Edit quiz");
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 4));
        JPanel row = new JPanel(new BorderLayout());
        row.add(title, BorderLayout.WEST);
        row.add(backButton, BorderLayout.EAST);
        return limitHeight(row);
    }

    private JComponent buildNavigationRow() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, 0));
        left.add(previousButton);
        left.add(positionLabel);
        left.add(nextButton);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, GAP, 0));
        right.add(addQuestionButton);
        right.add(removeQuestionButton);
        JPanel row = new JPanel(new BorderLayout());
        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        return limitHeight(row);
    }

    private JComponent buildQuestionRow() {
        JLabel label = new JLabel("Question:");
        label.setLabelFor(questionField);
        JPanel row = new JPanel(new BorderLayout(GAP, 0));
        row.add(label, BorderLayout.WEST);
        row.add(questionField, BorderLayout.CENTER);
        return limitHeight(row);
    }

    private JComponent buildErrorRow() {
        errorLabel.setForeground(ERROR_COLOUR);
        JPanel row = new JPanel(new BorderLayout());
        row.add(errorLabel, BorderLayout.WEST);
        return limitHeight(row);
    }

    /** The table of options (a header row, then one row per option) and the Add option button. */
    private JComponent buildOptionsBox() {
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        JPanel addRowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        addRowPanel.add(addOptionButton);

        JPanel table = new JPanel(new BorderLayout(0, GAP));
        table.add(optionsPanel, BorderLayout.CENTER);
        table.add(addRowPanel, BorderLayout.SOUTH);

        JPanel box = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                Dimension size = super.getPreferredSize();
                int missingRows = viewModel.getMaxOptions() - rows.size();
                if (missingRows > 0 && !rows.isEmpty()) {
                    // Room for the missing rows, each as tall as the last option row
                    Component lastRow = optionsPanel.getComponent(optionsPanel.getComponentCount() - 1);
                    size.height += missingRows * lastRow.getPreferredSize().height;
                }
                return size;
            }
        };
        box.add(table, BorderLayout.NORTH);
        return box;
    }

    private JComponent buildBottomRow() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, GAP, 0));
        buttons.add(undoButton);
        buttons.add(saveButton);
        JPanel row = new JPanel(new BorderLayout());
        row.add(statusLabel, BorderLayout.WEST);
        row.add(buttons, BorderLayout.EAST);
        return limitHeight(row);
    }


    /** One table row: the option text on the left, one cell per library, then the Delete option button. */
    private JComponent buildRowPanel(JComponent first, List<JComponent> cells, JComponent last) {
        JPanel cellPanel = new JPanel(new GridLayout(1, cells.size(), GAP / 2, 0));
        for (JComponent cell : cells) {
            cellPanel.add(cell);
        }
        JPanel row = new JPanel(new BorderLayout(GAP, 0));
        row.add(first, BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(GAP, 0));
        right.add(cellPanel, BorderLayout.CENTER);
        last.setPreferredSize(new Dimension(new JButton("Delete option").getPreferredSize().width,
                last.getPreferredSize().height));
        right.add(last, BorderLayout.EAST);
        row.add(right, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return limitHeight(row);
    }


    /** Column headers */
    private List<JComponent> headerLabels() {
        List<JComponent> labels = new ArrayList<>();
        for (String name : viewModel.getLibraryNames()) {
            JLabel label = new JLabel(shortName(name));
            label.setToolTipText(name);
            label.setPreferredSize(new Dimension(COLUMN_WIDTH, label.getPreferredSize().height));
            labels.add(label);
        }
        return labels;
    }

    private static Integer[] pointChoices(int current) {
        int top = Math.max(MAX_POINTS, current);
        Integer[] choices = new Integer[top + 1];
        for (int p = 0; p <= top; p++) {
            choices[p] = p;
        }
        return choices;
    }


    static String shortName(String libraryName) {
        String name = libraryName.replace(" Library", "");
        if (name.startsWith("Thomas Fisher")) {
            return "Fisher";
        }
        if (name.equals("University College")) {
            return "UC";
        }
        return name.replace(" College", "");
    }

    /** Stops a row from stretching taller when the window grows. */
    private static JComponent limitHeight(JComponent component) {
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
        return component;
    }

    /** A listener that refreshes the buttons whenever a text box changes. */
    private DocumentListener onAnyEdit() {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshControls();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshControls();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshControls();
            }
        };
    }
}
