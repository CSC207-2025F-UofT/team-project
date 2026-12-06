package view;

import entity.EphemerisData;
import interface_adapter.DialogActivationController;
import interface_adapter.ViewSwitchController;
import interface_adapter.get_ephemeris.GetEphemerisController;
import interface_adapter.get_ephemeris.GetEphemerisState;
import interface_adapter.get_ephemeris.GetEphemerisViewModel;
import interface_adapter.explore.ExploreController;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logged_in.SelectedBody;
import interface_adapter.upload.UploadViewModel;

import javax.swing.*;
import java.awt.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * The main view of the app, shown after the user logs in.
 * The top bar holds the title and the button to the user view;
 * the content panel in the middle holds the search features.
 */
public class MainView extends JPanel implements LoggedInViewModelListener {

    private static final float TITLE_FONT_SCALE = 1.5f;
    private static final int PADDING = 16;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final LoggedInViewModel loggedInViewModel;
    private final JLabel username = new JLabel();
    private final JButton exploreButton = new JButton("Explore");
    private final JButton uploadButton = new JButton("Upload");
    private final JLabel selectedBody = new JLabel("No body selected");
    private final JButton userButton = new JButton("User");
    private final JPanel contentPanel = new JPanel();

    private ViewSwitchController viewSwitchController;
    private DialogActivationController dialogActivationController;
    private ExploreController exploreController;

    private final GetEphemerisViewModel ephemerisViewModel;

    private final JLabel selectedObjectLabel =
            new JLabel("No object selected");

    private final JTextField longitudeInputField = new JTextField(15);
    private final JTextField latitudeInputField = new JTextField(15);
    private final JTextField startTimeInputField = new JTextField(20);
    private final JTextField endTimeInputField = new JTextField(20);

    private final JTextArea resultsArea = new JTextArea(12, 50);
    private final JButton searchButton = new JButton("Get Ephemeris");

    private GetEphemerisController ephemerisController;
    private String previousSelectedObjectId;

    public MainView(LoggedInViewModel loggedInViewModel,
                    GetEphemerisViewModel ephemerisViewModel) {
        this.loggedInViewModel = loggedInViewModel;
        this.loggedInViewModel.addListener(this);

        // Subscribe to ephemeris result updates.
        this.ephemerisViewModel = ephemerisViewModel;
        this.ephemerisViewModel.addViewModelListener(() -> SwingUtilities.invokeLater(this::updateResults));

        final JLabel title = new JLabel("Azimuth");
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize() * TITLE_FONT_SCALE));

        final JPanel userArea = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userArea.add(exploreButton);
        userArea.add(uploadButton);
        userArea.add(username);
        userArea.add(userButton);

        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        topBar.add(title, BorderLayout.WEST);
        topBar.add(userArea, BorderLayout.EAST);

        // Search features (Use Cases 4 and 5) are added to this panel.
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        JButton searchButton = new JButton("Celestial Body Search");
        searchButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(searchButton);
        selectedBody.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(selectedBody);

        // Get Ephemeris input fields.
        final JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        inputPanel.add(new JLabel("Selected Celestial Object:"));
        inputPanel.add(selectedObjectLabel);

        inputPanel.add(new JLabel("Longitude:"));
        inputPanel.add(longitudeInputField);

        inputPanel.add(new JLabel("Latitude:"));
        inputPanel.add(latitudeInputField);

        inputPanel.add(new JLabel("Start Time (UTC):"));
        inputPanel.add(startTimeInputField);

        inputPanel.add(new JLabel("End Time (UTC):"));
        inputPanel.add(endTimeInputField);

        final JPanel ephemerisInputPanel = new JPanel(new BorderLayout(5, 5));

        ephemerisInputPanel.add(inputPanel, BorderLayout.CENTER);
        ephemerisInputPanel.add(searchButton, BorderLayout.SOUTH);

        resultsArea.setEditable(false);
        resultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        final JPanel ephemerisPanel = new JPanel(new BorderLayout(10, 10));

        ephemerisPanel.add(ephemerisInputPanel, BorderLayout.NORTH);
        ephemerisPanel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        ephemerisPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(ephemerisPanel);

        // Explore goes through its use case, so the latest photos are loaded every time.
        exploreButton.addActionListener(evt -> exploreController.execute());
        uploadButton.addActionListener(evt -> viewSwitchController.switchTo(UploadViewModel.VIEW_NAME));
        userButton.addActionListener(evt -> viewSwitchController.switchTo(LoggedInViewModel.USER_VIEW_NAME));
        searchButton.addActionListener(evt -> dialogActivationController.activateDialog());

        // Get Ephemeris search action.
        searchButton.addActionListener(evt -> executeSearch());

        this.setLayout(new BorderLayout());
        this.add(topBar, BorderLayout.NORTH);
        this.add(contentPanel, BorderLayout.CENTER);

        updateSelectedObject();
    }

    public void setGetEphemerisController(GetEphemerisController controller) {
        this.ephemerisController = controller;
    }

    /**
     * Sets the controller used when the user clicks Explore.
     * @param exploreController The controller for the Explore Use Case.
     */
    public void setExploreController(ExploreController exploreController) {
        this.exploreController = exploreController;
    }

    public void setViewSwitchController(ViewSwitchController viewSwitchController) {
        this.viewSwitchController = viewSwitchController;
    }

    public void setDialogActivationController(DialogActivationController dialogActivationController) {
        this.dialogActivationController = dialogActivationController;
    }

    /**
     * The logged-in state was updated.
     */
    @Override
    public void stateChanged() {
        final LoggedInState state = loggedInViewModel.getState();
        username.setText(state.getUsername());
        SelectedBody body = state.getSelectedBody();
        selectedBody.setText(body == null
            ? "No body selected"
            : body.nameOrDesignation() + " (ID: " + body.id() + ")");

        // Also refresh the selected celestial object.
        if (SwingUtilities.isEventDispatchThread()) {
            updateSelectedObject();
        }
        else {
            SwingUtilities.invokeLater(this::updateSelectedObject);
        }
    }

    /**
     * Updates the selected celestial object.
     */
    private void updateSelectedObject() {
        final String objectId =
                loggedInViewModel.getState().getSelectedObjectId();

        final String objectName =
                loggedInViewModel.getState().getSelectedObjectName();

        // Clear previous results only when a different object is selected.
        if (!Objects.equals(previousSelectedObjectId, objectId)) {
            resultsArea.setText("");
            previousSelectedObjectId = objectId;
        }

        if (objectId == null || objectId.isBlank()) {
            selectedObjectLabel.setText("No object selected");
        }
        else {
            selectedObjectLabel.setText(objectName + " (" + objectId + ")");
        }
    }

    /**
     * Executes the Get Ephemeris use case.
     */
    private void executeSearch() {
        try {
            final String objectId =
                    loggedInViewModel.getState().getSelectedObjectId();

            if (objectId == null || objectId.isBlank()) {
                JOptionPane.showMessageDialog(
                        this, "Please select a celestial object first.");
                return;
            }

            final double longitude =
                    Double.parseDouble(longitudeInputField.getText().trim());

            final double latitude =
                    Double.parseDouble(latitudeInputField.getText().trim());

            final Instant startTime =
                    LocalDateTime.parse(startTimeInputField.getText().trim(), TIME_FORMAT)
                            .toInstant(ZoneOffset.UTC);

            final Instant endTime =
                    LocalDateTime.parse(endTimeInputField.getText().trim(), TIME_FORMAT)
                            .toInstant(ZoneOffset.UTC);

            searchButton.setEnabled(false);
            resultsArea.setText("Retrieving ephemeris data...");

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    ephemerisController.execute(
                            objectId, longitude, latitude, startTime, endTime);
                    return null;
                }

                @Override
                protected void done() {
                    searchButton.setEnabled(true);

                    try {
                        get();
                    }
                    catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        resultsArea.setText("Search interrupted.");
                    }
                    catch (ExecutionException ex) {
                        resultsArea.setText(
                                "Error retrieving ephemeris data: "
                                        + ex.getCause().getMessage());
                    }
                }
            }.execute();
        }
        catch (NumberFormatException | DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid coordinates and times (yyyy-MM-dd HH:mm, UTC).");
        }
    }

    /**
     * Updates the displayed ephemeris results.
     */
    private void updateResults() {
        final GetEphemerisState state = ephemerisViewModel.getState();

        if (state.getEphemerisError() != null) {
            resultsArea.setText(state.getEphemerisError());
            return;
        }

        final List<EphemerisData> data = state.getEphemerisData();
        final StringBuilder results = new StringBuilder();

        results.append("UTC Time | Azimuth | Altitude\n");
        results.append("----------------------------------------\n");

        for (EphemerisData observation : data) {
            final Instant time =
                    Instant.ofEpochSecond(observation.getTime());

            final float azimuth =
                    observation.getObservedObjectLocation().get(0);

            final float altitude =
                    observation.getObservedObjectLocation().get(1);

            results.append(String.format(Locale.US, "%s | %.2f | %.2f\n", time, azimuth, altitude));
        }

        resultsArea.setText(results.toString());
    }
}
