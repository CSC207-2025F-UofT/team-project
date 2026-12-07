package View.Routine_Views;

import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationState;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;
import interface_adapter.Routine_Creation.RoutineCreationViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;

/** A reusable, in-window overlay for entering a new routine title. */
public class RoutineCreationView extends JPanel
        implements RoutineCreationViewModelListener {

    private static final Color ACCENT = new Color(252, 82, 0);
    private RoutineCreationController controller;
    private final RoutineCreationViewModel viewModel;
    private final JTextField titleField = new JTextField(22);
    private final JLabel errorLabel = new JLabel(" ");

    public RoutineCreationView(RoutineCreationViewModel viewModel,
                               Runnable onCancel) {
        this.viewModel = viewModel;

        // The full-size overlay centers its smaller form panel.
        setLayout(new GridBagLayout());
        setOpaque(false);
        // Does not allow exiting this routine creation view unless user presses cancel.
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
        JLabel heading = new JLabel("New Routine");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        form.add(heading, BorderLayout.NORTH);

        // Textfield
        JPanel fields = new JPanel(new BorderLayout(0, 8));
        fields.setOpaque(false);
        JLabel titleLabel = new JLabel(RoutineCreationViewModel.TITLE_INPUT_LABEL);
        titleLabel.setLabelFor(titleField);
        titleField.putClientProperty("JTextField.placeholderText", "e.g. Push Day");
        titleField.putClientProperty("FlatLaf.style", "arc: 12");
        errorLabel.setForeground(new Color(180, 30, 30));
        fields.add(titleLabel, BorderLayout.NORTH);
        fields.add(titleField, BorderLayout.CENTER);
        fields.add(errorLabel, BorderLayout.SOUTH);
        form.add(fields, BorderLayout.CENTER);

        // Submit button
        JButton submitButton = new JButton(RoutineCreationViewModel.SUBMIT_BUTTON_LABEL);
        submitButton.setBackground(ACCENT);
        submitButton.setForeground(Color.WHITE);
        submitButton.putClientProperty("JButton.buttonType", "roundRect");
        JButton cancelButton = new JButton("Cancel");
        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 8));
        actions.setOpaque(false);
        actions.add(submitButton);
        actions.add(cancelButton);
        form.add(actions, BorderLayout.SOUTH);
        add(form);

        // Action listeners attached to each component of JPanel
        submitButton.addActionListener(event -> submit());
        titleField.addActionListener(event -> submit()); // Allows enter key to also submit
        cancelButton.addActionListener(event -> onCancel.run());
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getActionMap().put("cancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onCancel.run();
            }
        });

        // One persistent view, one persistent listener.
        viewModel.addListener(this);
        setVisible(false);
    }

    /**
     *
     * @param controller allows controller to be intialized with usecase and added later
     */
    public void setRoutineCreationController(
            RoutineCreationController controller) {

        this.controller = controller;
    }

    private void submit() {
        String routineName = titleField.getText();
        viewModel.getState().setRoutineName(routineName);
        controller.execute(routineName);
    }

    /** Reset and display the same overlay for a new creation attempt. */
    public void open() {
        viewModel.setState(new RoutineCreationState());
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
        RoutineCreationState state = viewModel.getState();
        if (!titleField.getText().equals(state.getRoutineName())) {
            titleField.setText(state.getRoutineName());
        }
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
