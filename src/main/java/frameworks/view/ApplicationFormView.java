package frameworks.view;

import interface_adapter.ViewManagerModel;
import interface_adapter.adopter.AdopterViewModel;
import interface_adapter.application_form.ApplicationFormState;
import interface_adapter.application_form.ApplicationFormViewModel;
import interface_adapter.submit_application.SubmitApplicationController;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class ApplicationFormView extends JPanel implements PropertyChangeListener {
    private final ApplicationFormViewModel applicationFormViewModel;
    private final AdopterViewModel adopterViewModel;
    private final ViewManagerModel viewManagerModel;

    private SubmitApplicationController submitApplicationController;

    private final JTextField petIDField = new JTextField(20);
    private final JTextField firstNameField = new JTextField(20);
    private final JTextField lastNameField = new JTextField(20);
    private final JTextField addressField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);

    private final JTextArea reasonField = new JTextArea(4, 20);

    private final JLabel errorLabel = new JLabel("");

    private final JButton submitButton = new JButton("Submit");
    private final JButton cancelButton = new JButton("Cancel");

    public ApplicationFormView(
            ApplicationFormViewModel applicationFormViewModel,
            AdopterViewModel adopterViewModel,
            ViewManagerModel viewManagerModel) {

        this.applicationFormViewModel = applicationFormViewModel;
        this.adopterViewModel = adopterViewModel;
        this.viewManagerModel = viewManagerModel;

        applicationFormViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel title = new JLabel("Adoption Application Form");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        add(title, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel();

        formPanel.setLayout(
                new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        addFormField(formPanel, "Pet ID", petIDField);
        addFormField(formPanel, "First Name", firstNameField);
        addFormField(formPanel, "Last Name", lastNameField);
        addFormField(formPanel, "Address", addressField);
        addFormField(formPanel, "Email", emailField);
        addFormField(formPanel, "Phone Number", phoneField);

        reasonField.setLineWrap(true);
        reasonField.setWrapStyleWord(true);

        addFormField(formPanel, "Reason for Adoption",
                new JScrollPane(reasonField));

        add(new JScrollPane(formPanel), BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel();

        bottomPanel.setLayout(
                new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        bottomPanel.add(errorLabel);
        bottomPanel.add(buttonPanel);

        add(bottomPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {

            ApplicationFormState state =
                    applicationFormViewModel.getState();

            state.setPetID(petIDField.getText());
            state.setFirstName(firstNameField.getText());
            state.setLastName(lastNameField.getText());
            state.setAddress(addressField.getText());
            state.setEmail(emailField.getText());
            state.setPhone(phoneField.getText());
            state.setReason(reasonField.getText());

            applicationFormViewModel.setState(state);

            submitApplicationController.execute(
                    state.getAdopterUsername(),
                    state.getPetID(),
                    state.getFirstName(),
                    state.getLastName(),
                    state.getAddress(),
                    state.getEmail(),
                    state.getPhone(),
                    state.getReason()
            );
        });

        cancelButton.addActionListener(e -> {

            applicationFormViewModel.setState(
                    new ApplicationFormState());

            applicationFormViewModel.firePropertyChanged();

            viewManagerModel.switchTo(
                    adopterViewModel.getViewName());
        });
    }

    private void addFormField(
            JPanel panel,
            String labelText,
            JComponent field) {

        JLabel label = new JLabel(labelText);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (field instanceof JTextField) {
            field.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE,
                    field.getPreferredSize().height));
        }

        panel.add(label);
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    public void setSubmitApplicationController(SubmitApplicationController controller) {
        this.submitApplicationController = controller;
    }

    public String getViewName() {
        return applicationFormViewModel.getViewName();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

        if ("state".equals(evt.getPropertyName())) {

            ApplicationFormState state =
                    (ApplicationFormState) evt.getNewValue();

            petIDField.setText(state.getPetID());
            firstNameField.setText(state.getFirstName());
            lastNameField.setText(state.getLastName());
            addressField.setText(state.getAddress());
            emailField.setText(state.getEmail());
            phoneField.setText(state.getPhone());
            reasonField.setText(state.getReason());

            errorLabel.setText(state.getError());
        }
    }
}
