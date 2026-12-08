package view;

import entity.JournalEntry;
import entity.Trip;
import interface_adapter.journal.ExportJournalController;
import interface_adapter.journal.JournalViewModel;
import interface_adapter.journal.SearchLocationController;
import interface_adapter.journal.WriteJournalEntryController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;

/**
 * The journal screen for one trip: write the day's entry, attach photos, tag a location,
 * and export the whole journal.
 */
public class JournalView extends JPanel implements PropertyChangeListener {

    private static final int THUMBNAIL_SIZE = 120;
    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color BACKGROUND = new Color(248, 249, 253);
    private static final Color BORDER = new Color(225, 228, 238);
    private static final Color TEXT_COLOR = new Color(36, 42, 58);
    private static final Color ERROR_COLOR = new Color(176, 0, 32);
    private static final Color SUCCESS_COLOR = new Color(0, 110, 50);

    private final WriteJournalEntryController writeController;
    private final SearchLocationController searchController;
    private final ExportJournalController exportController;
    private final JournalViewModel viewModel;
    private final Supplier<String> userIdSupplier;

    private String tripId;

    private final JSpinner dateSpinner = new JSpinner(
            new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JTextField locationField = new JTextField(28);
    private final JButton findButton = new JButton("Find");
    private final JButton removeLocationButton = new JButton("Remove location");
    private final JLabel locationLabel = new JLabel(" ");
    private final JLabel mapLabel = new JLabel();
    private final JTextArea textArea = new JTextArea(10, 40);
    private final JLabel photoCountLabel = new JLabel();
    private final JPanel thumbnailPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private final JButton addPhotoButton = new JButton("Add photo…");
    private final JButton saveButton = new JButton("Save Entry");
    private final JButton exportButton = new JButton("Export Journal");
    private final JLabel statusLabel = new JLabel(" ");

    public JournalView(
            WriteJournalEntryController writeController,
            SearchLocationController searchController,
            ExportJournalController exportController,
            JournalViewModel viewModel,
            Supplier<String> userIdSupplier) {

        this.writeController = writeController;
        this.searchController = searchController;
        this.exportController = exportController;
        this.viewModel = viewModel;
        this.userIdSupplier = userIdSupplier;

        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        add(buildHeader(), BorderLayout.NORTH);

        // Left: the story. Right: photos and the Save button.
        JPanel workspace = new JPanel(new GridLayout(1, 2, 20, 0));
        workspace.setOpaque(false);
        workspace.add(buildStoryCard());
        workspace.add(buildPhotoCard());
        add(workspace, BorderLayout.CENTER);

        wireListeners();
        updateView();
    }

    // Opens the journal for a trip, starting from an empty entry.
    public void setTripId(String tripId) {
        this.tripId = tripId;

        dateSpinner.setValue(new Date());
        textArea.setText("");
        locationField.setText("");
        viewModel.clear();
        updateView();
    }

    // Opens the journal for a trip on today's date, or on the trip's first day if today is outside it.
    public void openTrip(Trip trip) {
        setTripId(trip.getTripId());
        setDate(trip.dateDuringTrip(LocalDate.now()));
    }

    public void setDate(LocalDate date) {
        dateSpinner.setValue(Date.from(
                date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("Travel Journal");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(TEXT_COLOR);

        JLabel subtitle = new JLabel("Capture the moments that matter.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(subtitle);

        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        dateLabel.setForeground(TEXT_COLOR);

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        datePanel.setOpaque(false);
        datePanel.add(dateLabel);
        datePanel.add(dateSpinner);
        datePanel.add(exportButton);

        // Location search, tag status, and map preview.
        JLabel locationPrompt = new JLabel("Location: ");
        locationPrompt.setFont(new Font("SansSerif", Font.BOLD, 14));
        locationPrompt.setForeground(TEXT_COLOR);

        JPanel locationRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        locationRow.setOpaque(false);
        locationRow.add(locationPrompt);
        locationRow.add(locationField);
        locationRow.add(findButton);
        locationRow.add(removeLocationButton);

        JPanel locationPanel = new JPanel();
        locationPanel.setLayout(new BoxLayout(locationPanel, BoxLayout.Y_AXIS));
        locationPanel.setOpaque(false);

        for (JComponent row : new JComponent[] {locationRow, locationLabel, mapLabel}) {
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            locationPanel.add(row);
        }

        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setOpaque(false);
        header.add(titlePanel, BorderLayout.WEST);
        header.add(datePanel, BorderLayout.EAST);
        header.add(locationPanel, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildStoryCard() {
        JLabel heading = new JLabel("Your Story");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(PURPLE);

        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        textArea.setForeground(TEXT_COLOR);
        textArea.setBackground(new Color(250, 250, 253));
        textArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel card = card();
        card.add(heading, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildPhotoCard() {
        JLabel heading = new JLabel("Photo Memories");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(PURPLE);

        JPanel photoHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        photoHeader.setOpaque(false);
        photoHeader.add(photoCountLabel);
        photoHeader.add(addPhotoButton);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(photoHeader, BorderLayout.CENTER);

        thumbnailPanel.setOpaque(false);

        JScrollPane photoScrollPane = new JScrollPane(thumbnailPanel,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        photoScrollPane.setBorder(null);
        photoScrollPane.getViewport().setBackground(Color.WHITE);

        saveButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        saveButton.setBackground(PURPLE);
        saveButton.setForeground(Color.WHITE);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        saveButton.setPreferredSize(new Dimension(135, 42));

        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.setOpaque(false);
        actions.add(statusLabel, BorderLayout.CENTER);
        actions.add(saveButton, BorderLayout.EAST);

        JPanel card = card();
        card.add(top, BorderLayout.NORTH);
        card.add(photoScrollPane, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private static JPanel card() {
        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(20, 20, 20, 20)));
        return card;
    }

    private void wireListeners() {
        addPhotoButton.addActionListener(e -> choosePhoto());

        findButton.addActionListener(e -> findLocation());
        // Pressing Enter in the Location field searches too.
        locationField.addActionListener(e -> findLocation());

        removeLocationButton.addActionListener(e -> {
            viewModel.clearLocation();
            viewModel.setLocationError("");
            updateView();
        });

        saveButton.addActionListener(e -> saveEntry());
        exportButton.addActionListener(e -> exportJournal());
    }

    private void saveEntry() {
        writeController.execute(
                userIdSupplier.get(),
                tripId,
                selectedDate(),
                textArea.getText(),
                viewModel.getPhotoPaths(),
                viewModel.getLocationName(),
                viewModel.getLatitude(),
                viewModel.getLongitude());
    }

    private void findLocation() {
        // The lookup blocks the window briefly, so show a busy cursor while it runs.
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        findButton.setEnabled(false);

        try {
            searchController.execute(locationField.getText());
        } finally {
            findButton.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void exportJournal() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export journal");
        chooser.setFileFilter(new FileNameExtensionFilter("Web page (html)", "html"));
        chooser.setSelectedFile(new File("travel-journal.html"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".html")) {
            file = new File(file.getPath() + ".html");
        }

        if (file.exists()) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    file.getName() + " already exists. Do you want to replace it?",
                    "Replace File",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        exportController.execute(userIdSupplier.get(), tripId, file.getAbsolutePath());
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Images (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            List<String> photos = viewModel.getPhotoPaths();
            photos.add(chooser.getSelectedFile().getAbsolutePath());
            viewModel.setPhotoPaths(photos);
            updateView();
        }
    }

    private void removePhoto(String path) {
        List<String> photos = viewModel.getPhotoPaths();
        photos.remove(path);
        viewModel.setPhotoPaths(photos);
        updateView();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        updateView();
    }

    private void updateView() {
        if (!viewModel.getError().isEmpty()) {
            statusLabel.setForeground(ERROR_COLOR);
            statusLabel.setText(viewModel.getError());
        } else if (!viewModel.getSuccessMessage().isEmpty()) {
            statusLabel.setForeground(SUCCESS_COLOR);
            statusLabel.setText(viewModel.getSuccessMessage());
        } else {
            statusLabel.setText(" ");
        }

        updatePhotos();
        updateLocation();
        revalidate();
        repaint();
    }

    private void updatePhotos() {
        thumbnailPanel.removeAll();
        List<String> photos = viewModel.getPhotoPaths();

        for (String path : photos) {
            thumbnailPanel.add(buildThumbnail(path));
        }

        photoCountLabel.setText("Photos (" + photos.size() + "/" + JournalEntry.MAX_PHOTOS + ")");
        addPhotoButton.setEnabled(photos.size() < JournalEntry.MAX_PHOTOS);
    }

    private void updateLocation() {
        String place = viewModel.getLocationName();

        if (!viewModel.getLocationError().isEmpty()) {
            locationLabel.setForeground(ERROR_COLOR);
            String keeping = place == null ? "" : " Keeping " + place + ".";
            locationLabel.setText(viewModel.getLocationError() + keeping);
        } else if (place != null) {
            locationLabel.setForeground(SUCCESS_COLOR);
            locationLabel.setText("Tagged: " + place);
        } else {
            locationLabel.setText(" ");
        }

        byte[] map = viewModel.getMapImage();

        if (map != null) {
            mapLabel.setIcon(new ImageIcon(map));
            mapLabel.setText(null);
        } else {
            mapLabel.setIcon(null);
            mapLabel.setText(place == null ? null : "Map preview unavailable.");
        }

        mapLabel.setVisible(place != null);
        removeLocationButton.setEnabled(place != null);
    }

    private JPanel buildThumbnail(String path) {
        JLabel image = new JLabel();
        image.setHorizontalAlignment(SwingConstants.CENTER);
        image.setPreferredSize(new Dimension(THUMBNAIL_SIZE, THUMBNAIL_SIZE));
        image.setToolTipText(path);

        ImageIcon icon = new ImageIcon(path);

        if (icon.getIconWidth() > 0) {
            double scale = Math.min(
                    (double) THUMBNAIL_SIZE / icon.getIconWidth(),
                    (double) THUMBNAIL_SIZE / icon.getIconHeight());
            int width = Math.max(1, (int) (icon.getIconWidth() * scale));
            int height = Math.max(1, (int) (icon.getIconHeight() * scale));
            image.setIcon(new ImageIcon(
                    icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH)));
        } else {
            image.setText(new File(path).getName());
        }

        JButton remove = new JButton("Remove");
        remove.addActionListener(e -> removePhoto(path));

        JPanel thumbnail = new JPanel(new BorderLayout(0, 4));
        thumbnail.setOpaque(false);
        thumbnail.add(image, BorderLayout.CENTER);
        thumbnail.add(remove, BorderLayout.SOUTH);
        return thumbnail;
    }

    private LocalDate selectedDate() {
        Date date = (Date) dateSpinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
