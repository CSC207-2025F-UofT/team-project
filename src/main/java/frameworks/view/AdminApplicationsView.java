package frameworks.view;

import entity.ApplicationStatus;
import interface_adapter.review_application.ReviewApplicationController;
import interface_adapter.view_applications.ViewApplicationsState;
import interface_adapter.review_application.ReviewApplicationViewModel;
import interface_adapter.view_applications.ViewApplicationsController;
import interface_adapter.view_applications.ViewApplicationsViewModel;
import use_case.view_applications.AdminApplicationDetails;
import interface_adapter.review_application.ReviewApplicationState;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.Objects;

/**
 * Displays adoption applications and allows admins to review them.
 */
public class AdminApplicationsView extends JPanel {
    private final ViewApplicationsController viewController;
    private final ViewApplicationsViewModel viewModel;
    private final ReviewApplicationController reviewController;
    private final ReviewApplicationViewModel reviewViewModel;

    private boolean busy = false;

    private final JButton backButton = new JButton("Back to Gallery");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton approveButton = new JButton("Approve");
    private final JButton rejectButton = new JButton("Reject");

    private final JTextArea detailsArea = new JTextArea(10, 40);
    private Function<String, String> petImagePathProvider;
    private SwingWorker<ImageIcon, Void> imageWorker;
    private String requestedPetId;
    private final JLabel petImageLabel = new JLabel("Pet image unavailable", SwingConstants.CENTER);

    private List<AdminApplicationDetails> applications = Collections.emptyList();

    // Creates a read-only table for displaying applications.
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Application ID", "Pet ID", "Applicant",
                    "Date", "Status"
            }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable applicationTable = new JTable(tableModel);

    public AdminApplicationsView(
            ViewApplicationsController viewController,
            ViewApplicationsViewModel viewModel,
            ReviewApplicationController reviewController,
            ReviewApplicationViewModel reviewViewModel) {

        this.viewController = viewController;
        this.viewModel = viewModel;
        this.reviewController = reviewController;
        this.reviewViewModel = reviewViewModel;
        setName(ViewApplicationsViewModel.VIEW_NAME);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createTopBar(), BorderLayout.NORTH);

        applicationTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        applicationTable.setRowHeight(25);

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setText("Select an application to view its details.");

        JPanel detailsPanel = new JPanel(new BorderLayout(5, 5));
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Application Details"));
        detailsPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);

        // Displays the photo of the pet associated with the application.
        petImageLabel.setPreferredSize(new Dimension(180, 180));
        petImageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        detailsPanel.add(petImageLabel, BorderLayout.EAST);

        JPanel reviewButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        reviewButtons.add(rejectButton);
        reviewButtons.add(approveButton);
        detailsPanel.add(reviewButtons, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(applicationTable),
                detailsPanel);

        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);

        approveButton.setEnabled(false);
        rejectButton.setEnabled(false);

        // Updates the details when an application is selected.
        applicationTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedApplication();
            }
        });

        // Connect the buttons to their corresponding actions.
        refreshButton.addActionListener(e -> refreshApplications());

        approveButton.addActionListener(e ->
                reviewApplication(ApplicationStatus.APPROVED));

        rejectButton.addActionListener(e ->
                reviewApplication(ApplicationStatus.REJECTED));

// Enable navigation when the gallery is connected.
        backButton.setEnabled(false);
    }

    /**
     * Creates the navigation bar at the top of the view.
     */
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());

        JLabel title = new JLabel(
                "Adoption Applications", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        topBar.add(backButton, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);
        topBar.add(refreshButton, BorderLayout.EAST);

        return topBar;
    }

    /**
     * Updates the table with the retrieved applications.
     */
    public void displayApplications(
            List<AdminApplicationDetails> applications) {

        this.applications = List.copyOf(applications);

        applicationTable.clearSelection();
        tableModel.setRowCount(0);

        for (AdminApplicationDetails application : applications) {
            tableModel.addRow(new Object[]{
                    application.getApplicationID(),
                    application.getPetID(),
                    application.getFirstName() + " "
                            + application.getLastName(),
                    application.getDate(),
                    application.getStatus()
            });
        }

        displaySelectedApplication();
    }

    /**
     * Returns the currently selected application.
     */
    private AdminApplicationDetails getSelectedApplication() {
        int row = applicationTable.getSelectedRow();

        if (row < 0) {
            return null;
        }

        return applications.get(
                applicationTable.convertRowIndexToModel(row));
    }

    /**
     * Displays the full details of the selected application.
     */
    private void displaySelectedApplication() {
        AdminApplicationDetails application = getSelectedApplication();
        loadPetImage(application == null ? null : application.getPetID());

        if (application == null) {
            detailsArea.setText(
                    "Select an application to view its details.");
            approveButton.setEnabled(false);
            rejectButton.setEnabled(false);
            return;
        }

        detailsArea.setText(
                "Application ID: " + application.getApplicationID()
                        + "\nPet ID: " + application.getPetID()
                        + "\nUsername: " + application.getAdopterUsername()
                        + "\nName: " + application.getFirstName()
                        + " " + application.getLastName()
                        + "\nEmail: " + application.getEmail()
                        + "\nPhone: " + application.getPhone()
                        + "\nAddress: " + application.getAddress()
                        + "\nDate: " + application.getDate()
                        + "\nStatus: " + application.getStatus()
                        + "\n\nReason for adoption:\n" + application.getReason());

        detailsArea.setCaretPosition(0);

        // Only pending applications can be reviewed.
        boolean isPending = !busy && application.getStatus() == ApplicationStatus.PENDING;

        approveButton.setEnabled(isPending);
        rejectButton.setEnabled(isPending);
    }

    /**
     * Retrieves all applications without blocking the GUI.
     */
    public void refreshApplications() {
        runInBackground(
                viewController::viewApplications,
                this::showApplicationsFromState);
    }

    /**
     * Displays the retrieved applications or an error message.
     */
    private void showApplicationsFromState() {
        ViewApplicationsState state = viewModel.getState();

        displayApplications(state.getApplications());

        if (state.getError() != null) {
            JOptionPane.showMessageDialog(
                    this,
                    state.getError(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Confirms and submits the selected review decision.
     */
    private void reviewApplication(ApplicationStatus decision) {
        AdminApplicationDetails application = getSelectedApplication();

        if (busy || application == null
                || application.getStatus() != ApplicationStatus.PENDING) {
            return;
        }

        String action = decision == ApplicationStatus.APPROVED
                ? "approve" : "reject";

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to " + action
                        + " application " + application.getApplicationID() + "?",
                "Confirm Review",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        runInBackground(() -> {
            reviewController.reviewApplication(
                    application.getApplicationID(), decision);

            // Retrieve the latest application statuses after the review.
            viewController.viewApplications();

        }, () -> {
            showApplicationsFromState();

            ReviewApplicationState state = reviewViewModel.getState();

            if (state.getError() != null) {
                JOptionPane.showMessageDialog(
                        this, state.getError(),
                        "Review Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Application " + state.getApplicationID()
                                + " has been " + action + (action.equals("approve") ? "d." : "ed."),
                        "Review Successful",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    /**
     * Executes data access operations in a background thread
     * and updates the GUI when they finish.
     */
    private void runInBackground(Runnable task, Runnable onComplete) {
        if (busy) {
            return;
        }

        setBusy(true);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                task.run();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    onComplete.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            AdminApplicationsView.this,
                            "An unexpected error occurred. Please refresh.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    /**
     * Prevents additional requests while an operation is running.
     */
    private void setBusy(boolean busy) {
        this.busy = busy;
        refreshButton.setEnabled(!busy);
        applicationTable.setEnabled(!busy);
        displaySelectedApplication();
    }

    /**
     * Connects the back button to the gallery navigation action.
     */
    public void setBackAction(Runnable backAction) {
        backButton.addActionListener(e -> backAction.run());
        backButton.setEnabled(true);
    }

    /**
     * Displays the pet image or a placeholder if it is unavailable.
     */
    public void displayPetImage(ImageIcon image) {
        if (image == null || image.getIconWidth() <= 0
                || image.getIconHeight() <= 0) {
            petImageLabel.setIcon(null);
            petImageLabel.setText("Pet image unavailable");
            return;
        }

        // Resize the image while preserving its aspect ratio.
        double scale = Math.min(
                160.0 / image.getIconWidth(),
                160.0 / image.getIconHeight());

        int width = Math.max(1, (int) (image.getIconWidth() * scale));
        int height = Math.max(1, (int) (image.getIconHeight() * scale));

        Image resized = image.getImage().getScaledInstance(
                width, height, Image.SCALE_SMOOTH);

        petImageLabel.setText("");
        petImageLabel.setIcon(new ImageIcon(resized));
    }

    public void setPetImagePathProvider(Function<String, String> provider) {
        this.petImagePathProvider = provider;
    }

    /**
     * Loads the image of the selected pet in the background.
     */
    private void loadPetImage(String petID) {
        if (Objects.equals(requestedPetId, petID)) {
            return;
        }

        requestedPetId = petID;

        if (imageWorker != null) {
            imageWorker.cancel(true);
        }

        displayPetImage(null);

        if (petID == null || petImagePathProvider == null) {
            return;
        }

        imageWorker = new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() {
                String imagePath = petImagePathProvider.apply(petID);

                if (imagePath == null || imagePath.isBlank()) {
                    return null;
                }

                return new ImageIcon(imagePath);
            }

            @Override
            protected void done() {
                if (isCancelled() || imageWorker != this) {
                    return;
                }

                try {
                    displayPetImage(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    displayPetImage(null);
                }
            }
        };

        imageWorker.execute();
    }
}