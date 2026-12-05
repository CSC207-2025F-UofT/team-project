package view;

import entity.EphemerisData;
import interface_adapter.get_ephemeris.GetEphemerisController;
import interface_adapter.get_ephemeris.GetEphemerisState;
import interface_adapter.get_ephemeris.GetEphemerisViewModel;
import interface_adapter.get_ephemeris.GetEphemerisViewModelListener;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.ViewSwitchController;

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
import java.util.concurrent.ExecutionException;

/**
 * The View for the Get Ephemeris Use Case.
 */
public class GetEphemerisView extends JPanel implements GetEphemerisViewModelListener {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final GetEphemerisViewModel ephemerisViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private ViewSwitchController viewSwitchController;
    private final JLabel selectedObjectLabel = new JLabel("No object selected");

    private final JTextField longitudeInputField = new JTextField(15);
    private final JTextField latitudeInputField = new JTextField(15);
    private final JTextField startTimeInputField = new JTextField(20);
    private final JTextField endTimeInputField = new JTextField(20);

    private final JTextArea resultsArea = new JTextArea(12, 50);
    private final JButton searchButton = new JButton("Get Ephemeris");
    private final JButton backButton = new JButton("Back to Main");

    private GetEphemerisController ephemerisController;

    public GetEphemerisView(GetEphemerisViewModel ephemerisViewModel, LoggedInViewModel loggedInViewModel) {
        this.ephemerisViewModel = ephemerisViewModel;
        this.loggedInViewModel = loggedInViewModel;

        ephemerisViewModel.addViewModelListener(this);

        loggedInViewModel.addListener(() -> SwingUtilities.invokeLater(this::updateSelectedObject));

        setLayout(new BorderLayout(10, 10));

        final JLabel title = new JLabel("Get Ephemeris");
        title.setHorizontalAlignment(SwingConstants.CENTER);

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

        final JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(searchButton, BorderLayout.SOUTH);

        final JPanel backButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        backButtonPanel.add(backButton);
        topPanel.add(backButtonPanel, BorderLayout.EAST);

        resultsArea.setEditable(false);
        resultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        searchButton.addActionListener(evt -> executeSearch());
        backButton.addActionListener(evt -> viewSwitchController.switchTo(LoggedInViewModel.VIEW_NAME));

        updateSelectedObject();
    }

    private void updateSelectedObject() {
        final String objectId = loggedInViewModel.getState().getSelectedObjectId();

        final String objectName = loggedInViewModel.getState().getSelectedObjectName();

        resultsArea.setText("");

        if (objectId == null || objectId.isBlank()) {
            selectedObjectLabel.setText("No object selected");
        }
        else {
            selectedObjectLabel.setText(objectName + " (" + objectId + ")");
        }
    }

    /**
     * Executes the Get Ephemeris Use Case.
     */
    private void executeSearch() {
        try {
            final String objectId = loggedInViewModel.getState().getSelectedObjectId();
            if (objectId == null || objectId.isBlank()) {
                JOptionPane.showMessageDialog(this, "Please select a celestial object first.");
                return;
            }
            final double longitude =
                    Double.parseDouble(longitudeInputField.getText().trim());
            final double latitude =
                    Double.parseDouble(latitudeInputField.getText().trim());

            final Instant startTime = LocalDateTime.parse(startTimeInputField.getText().trim(), TIME_FORMAT)
                    .toInstant(ZoneOffset.UTC);

            final Instant endTime = LocalDateTime.parse(endTimeInputField.getText().trim(), TIME_FORMAT)
                    .toInstant(ZoneOffset.UTC);

            searchButton.setEnabled(false);
            resultsArea.setText("Retrieving ephemeris data...");

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    ephemerisController.execute(objectId, longitude, latitude, startTime, endTime);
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
            JOptionPane.showMessageDialog(this, "Enter valid coordinates and times (yyyy-MM-dd HH:mm, UTC).");
        }
    }

    /**
     * Updates the displayed results when the View Model changes.
     */
    @Override
    public void stateChanged() {
        if (SwingUtilities.isEventDispatchThread()) {
            updateResults();
        }
        else {
            SwingUtilities.invokeLater(this::updateResults);
        }
    }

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

            results.append(String.format(
                    Locale.US,
                    "%s | %.2f | %.2f\n",
                    time, azimuth, altitude));
        }

        resultsArea.setText(results.toString());
    }

    public void setGetEphemerisController(GetEphemerisController controller) {
        this.ephemerisController = controller;
    }

    public void setViewSwitchController(ViewSwitchController controller) {
        this.viewSwitchController = controller;
    }
}
