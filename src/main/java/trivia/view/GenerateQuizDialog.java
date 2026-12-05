package trivia.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import trivia.interface_adapter.generate_quiz.GenerateQuizController;
import trivia.interface_adapter.generate_quiz.GenerateQuizViewModel;

/** Form for generating a quiz from the online trivia database. */
public final class GenerateQuizDialog extends JDialog implements PropertyChangeListener {
    private static final int DEFAULT_QUESTIONS = 10;
    private static final int MAX_QUESTIONS = 50;
    private static final int GAP = 8;
    private static final int PADDING = 12;
    private static final int TITLE_COLUMNS = 24;
    private static final int PREVIEW_ROWS = 14;
    private static final int PREVIEW_COLUMNS = 45;
    private static final int FORM_ROWS = 4;
    private static final int FORM_COLUMNS = 2;

    private final GenerateQuizController controller;
    private final GenerateQuizViewModel viewModel;
    private final JComboBox<String> category = new JComboBox<>();
    private final JComboBox<String> difficulty = new JComboBox<>(
            new String[] {GenerateQuizController.ANY_DIFFICULTY, "easy", "medium", "hard"});
    private final JSpinner amount = new JSpinner(
            new SpinnerNumberModel(DEFAULT_QUESTIONS, 1, MAX_QUESTIONS, 1));
    private final JTextField title = new JTextField(TITLE_COLUMNS);
    private final JTextArea preview = new JTextArea(PREVIEW_ROWS, PREVIEW_COLUMNS);
    private final JButton save = new JButton("Save quiz");

    public GenerateQuizDialog(JFrame owner, GenerateQuizController controller,
                              GenerateQuizViewModel viewModel) {
        super(owner, "Generate quiz from Open Trivia DB", true);
        this.controller = controller;
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        JPanel form = new JPanel(new GridLayout(FORM_ROWS, FORM_COLUMNS, GAP, GAP));
        form.add(new JLabel("Title"));
        form.add(title);
        form.add(new JLabel("Category"));
        form.add(category);
        form.add(new JLabel("Difficulty"));
        form.add(difficulty);
        form.add(new JLabel("Number of questions"));
        form.add(amount);

        preview.setEditable(false);
        preview.setLineWrap(true);
        preview.setWrapStyleWord(true);

        JButton generate = new JButton("Generate");
        generate.addActionListener(event -> controller.generate(title.getText(),
                viewModel.getCategoryId(category.getSelectedIndex()),
                (String) difficulty.getSelectedItem(),
                (Integer) amount.getValue()));
        save.setEnabled(false);
        save.addActionListener(event -> controller.confirm());

        JPanel buttons = new JPanel();
        buttons.add(generate);
        buttons.add(save);

        JPanel content = new JPanel(new BorderLayout(GAP, GAP));
        content.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        content.add(form, BorderLayout.NORTH);
        content.add(new JScrollPane(preview), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                // Extension 6a: closing without saving discards the generated quiz.
                controller.discard();
                viewModel.removePropertyChangeListener(GenerateQuizDialog.this);
            }
        });
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        category.addItem(GenerateQuizViewModel.ANY_CATEGORY);
        controller.loadCategories();
        pack();
        setLocationRelativeTo(owner);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void propertyChange(PropertyChangeEvent event) {
        switch (event.getPropertyName()) {
            case GenerateQuizViewModel.CATEGORIES -> {
                category.removeAllItems();
                for (String name : (List<String>) event.getNewValue()) {
                    category.addItem(name);
                }
            }
            case GenerateQuizViewModel.PREVIEW -> {
                preview.setText((String) event.getNewValue());
                preview.setCaretPosition(0);
                save.setEnabled(true);
            }
            case GenerateQuizViewModel.SAVED -> {
                JOptionPane.showMessageDialog(this, event.getNewValue());
                dispose();
            }
            case GenerateQuizViewModel.ERROR -> JOptionPane.showMessageDialog(this,
                    event.getNewValue(), "Generate quiz", JOptionPane.WARNING_MESSAGE);
            default -> {
                // Ignore other properties
            }
        }
    }
}
