package frameworks.view;

import entity.ApplicationStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.adopter.AdopterState;
import interface_adapter.adopter.AdopterViewModel;
import interface_adapter.application_form.ApplicationFormState;
import interface_adapter.application_form.ApplicationFormViewModel;
import interface_adapter.cancel_application.CancelApplicationController;
import interface_adapter.track_application.TrackApplicationController;
import use_case.track_application.ApplicationSummary;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class AdopterView extends JPanel implements PropertyChangeListener {
    private final AdopterViewModel adopterViewModel;
    private final ApplicationFormViewModel applicationFormViewModel;
    private final ViewManagerModel viewManagerModel;
    private TrackApplicationController trackApplicationController;
    private CancelApplicationController cancelApplicationController;

    private final JLabel welcomeLabel = new JLabel("Welcome!");
    private final JLabel messageLabel = new JLabel("");

    private final JButton petGalleryButton = new JButton("Pet Gallery");
    private final JButton logoutButton = new JButton("Logout");
    private final JButton adoptButton = new JButton("Adopt a Pet!");

    private final JPanel applicationsPanel = new JPanel();

    public AdopterView(AdopterViewModel adopterViewModel,
                       ApplicationFormViewModel applicationFormViewModel,
                       ViewManagerModel viewManagerModel) {
        this.adopterViewModel = adopterViewModel;
        this.applicationFormViewModel = applicationFormViewModel;
        this.viewManagerModel = viewManagerModel;

        adopterViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(petGalleryButton, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);

        // Centre panel
        JPanel centrePanel = new JPanel();

        centrePanel.setLayout(
                new BoxLayout(centrePanel, BoxLayout.Y_AXIS));

        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adoptButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centrePanel.add(welcomeLabel);
        centrePanel.add(Box.createVerticalStrut(20));
        centrePanel.add(adoptButton);
        centrePanel.add(Box.createVerticalStrut(10));
        centrePanel.add(messageLabel);

        // Application status panel
        JPanel statusPanel = new JPanel(new BorderLayout());

        statusPanel.setBorder(
                BorderFactory.createTitledBorder("Application Status"));

        applicationsPanel.setLayout(
                new BoxLayout(applicationsPanel, BoxLayout.Y_AXIS));

        statusPanel.add(
                new JScrollPane(applicationsPanel),
                BorderLayout.CENTER);

        // Add panels to the main view
        add(topPanel, BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);

        // Initialize the displayed applications
        updateApplications(adopterViewModel.getState());

        adoptButton.addActionListener(e -> {

            ApplicationFormState formState =
                    new ApplicationFormState();

            formState.setAdopterUsername(
                    adopterViewModel.getState().getUsername());

            applicationFormViewModel.setState(formState);
            applicationFormViewModel.firePropertyChanged();

            viewManagerModel.switchTo(
                    applicationFormViewModel.getViewName());
        });
    }

    public void setTrackApplicationController(TrackApplicationController controller) {
        this.trackApplicationController = controller;
    }

    public void setCancelApplicationController(CancelApplicationController controller) {
        this.cancelApplicationController = controller;
    }

    public String getViewName() {
        return adopterViewModel.getViewName();
    }

    private void updateApplications(AdopterState state) {

        applicationsPanel.removeAll();

        if (state.getApplications().isEmpty()) {

            applicationsPanel.add(
                    new JLabel("No Application Submitted"));

        } else {

            for (ApplicationSummary application
                    : state.getApplications()) {

                JPanel applicationPanel =
                        new JPanel(new BorderLayout());

                JPanel detailsPanel = new JPanel();

                detailsPanel.setLayout(
                        new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));

                detailsPanel.add(new JLabel(
                        "Pet ID: " + application.getPetID()));

                detailsPanel.add(new JLabel(
                        "Date: " + application.getDate()));

                detailsPanel.add(new JLabel(
                        "Status: " + application.getStatus()));

                applicationPanel.add(
                        detailsPanel, BorderLayout.CENTER);

                // Only pending applications can be cancelled
                if (application.getStatus()
                        == ApplicationStatus.PENDING) {

                    JButton cancelButton =
                            new JButton("Cancel Application");

                    cancelButton.addActionListener(e ->
                            cancelApplicationController.execute(
                                    application.getApplicationID(),
                                    state.getUsername()));

                    applicationPanel.add(
                            cancelButton, BorderLayout.EAST);
                }

                applicationPanel.setBorder(
                        BorderFactory.createEmptyBorder(5, 5, 5, 5));

                applicationsPanel.add(applicationPanel);
            }
        }

        applicationsPanel.revalidate();
        applicationsPanel.repaint();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

        if ("state".equals(evt.getPropertyName())) {

            AdopterState state =
                    (AdopterState) evt.getNewValue();

            welcomeLabel.setText(
                    "Welcome, " + state.getUsername() + "!");

            if (!state.getError().isBlank()) {

                messageLabel.setForeground(Color.RED);
                messageLabel.setText(state.getError());

            } else {

                messageLabel.setForeground(new Color(0, 128, 0));
                messageLabel.setText(state.getMessage());
            }

            updateApplications(state);
        }
    }

    public void refreshApplications() {
        trackApplicationController.execute(adopterViewModel.getState().getUsername());
    }
}