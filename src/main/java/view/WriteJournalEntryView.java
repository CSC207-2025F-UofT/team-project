package view;

import java.awt.GridLayout;
import entity.JournalEntry;
import interface_adapter.search_location.SearchLocationController;
import interface_adapter.write_journal_entry.WriteJournalEntryController;
import interface_adapter.write_journal_entry.WriteJournalEntryState;
import interface_adapter.write_journal_entry.WriteJournalEntryViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/**
 * Lets the traveller write a journal entry for one day of a trip, attach up to three photos, and tag it with
 * the place it happened.
 */
public class WriteJournalEntryView extends JPanel implements PropertyChangeListener {
    private static final int THUMBNAIL_SIZE = 120;
    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color BACKGROUND = new Color(248, 249, 253);
    private static final Color TEXT_COLOR = new Color(36, 42, 58);
    private static final Color ERROR_COLOR = new Color(176, 0, 32);
    private static final Color STATUS_COLOR = new Color(0, 110, 50);

    private final WriteJournalEntryViewModel viewModel;
    private final WriteJournalEntryController controller;
    private final SearchLocationController searchLocationController;

    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JTextField locationField = new JTextField(28);
    private final JButton findButton = new JButton("Find");
    private final JButton removeLocationButton = new JButton("Remove location");
    private final JLabel locationLabel = new JLabel(" ");
    private final JLabel mapLabel = new JLabel();
    private final JTextArea textArea = new JTextArea(10, 40);
    private final JLabel photoCountLabel = new JLabel();
    private final JPanel thumbnailPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private final JButton addPhotoButton = new JButton("Add photo…");
    private final JButton saveButton = new JButton("Save entry");
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the view.
     * @param viewModel the view model this view displays
     * @param controller the controller the Save button calls
     * @param searchLocationController the controller the Find button calls
     */
    public WriteJournalEntryView(WriteJournalEntryViewModel viewModel, WriteJournalEntryController controller,
                                 SearchLocationController searchLocationController) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.searchLocationController = searchLocationController;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(248, 249, 253));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Header stays at the top.
        add(buildHeader(), BorderLayout.NORTH);
        // Two-column workspace.
        JPanel workspace = new JPanel(new GridLayout(1, 2, 20, 0));
        workspace.setOpaque(false);
        // Left: Journal text editor.
        workspace.add(buildTextArea());
        // Right: Photos and Save button.
        workspace.add(buildFooter());

        add(workspace, BorderLayout.CENTER);


        wireListeners();
        refreshPhotos();
        refreshLocation();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setOpaque(false);
        header.setBorder(
                BorderFactory.createEmptyBorder(0, 5, 5, 5));

        // Left: title and subtitle.
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Travel Journal");
        title.setFont(
                new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(TEXT_COLOR);

        JLabel subtitle = new JLabel(
                "Capture the moments that matter.");
        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(subtitle);

        // Right: date selector.
        dateSpinner.setEditor(
                new JSpinner.DateEditor(
                        dateSpinner, "yyyy-MM-dd"));

        JPanel datePanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 5));
        datePanel.setOpaque(false);

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setFont(
                new Font("SansSerif", Font.BOLD, 14));
        dateLabel.setForeground(TEXT_COLOR);

        datePanel.add(dateLabel);
        datePanel.add(dateSpinner);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(datePanel, BorderLayout.EAST);

        // Below: location search, tag status, and map preview.
        JPanel locationRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        locationRow.setOpaque(false);
        JLabel locationPrompt = new JLabel("Location: ");
        locationPrompt.setFont(new Font("SansSerif", Font.BOLD, 14));
        locationPrompt.setForeground(TEXT_COLOR);
        locationRow.add(locationPrompt);
        locationRow.add(locationField);
        locationRow.add(Box.createHorizontalStrut(6));
        locationRow.add(findButton);
        locationRow.add(Box.createHorizontalStrut(6));
        locationRow.add(removeLocationButton);

        JPanel locationPanel = new JPanel();
        locationPanel.setLayout(new BoxLayout(locationPanel, BoxLayout.Y_AXIS));
        locationPanel.setOpaque(false);
        for (JComponent row : new JComponent[] {locationRow, locationLabel, mapLabel}) {
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        locationPanel.add(locationRow);
        locationPanel.add(Box.createVerticalStrut(4));
        locationPanel.add(locationLabel);
        locationPanel.add(mapLabel);
        header.add(locationPanel, BorderLayout.SOUTH);
        return header;
    }


    private JPanel buildTextArea() {

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel heading = new JLabel("Your Story");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(PURPLE);

        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        textArea.setForeground(TEXT_COLOR);
        textArea.setBackground(new Color(250, 250, 253));
        textArea.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)));

        card.add(heading, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }


    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 15));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Section title.
        JLabel photoTitle = new JLabel("Photo Memories");
        photoTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        photoTitle.setForeground(PURPLE);

        // Photo count and upload button.
        JPanel photoHeader = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5));
        photoHeader.setOpaque(false);

        photoHeader.add(photoCountLabel);
        photoHeader.add(addPhotoButton);

        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setOpaque(false);
        topPanel.add(photoTitle, BorderLayout.NORTH);
        topPanel.add(photoHeader, BorderLayout.CENTER);
        footer.add(topPanel, BorderLayout.NORTH);

        // Photo thumbnails.
        thumbnailPanel.setOpaque(false);

        JScrollPane photoScrollPane = new JScrollPane(
                thumbnailPanel,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        photoScrollPane.setBorder(null);
        photoScrollPane.getViewport().setBackground(Color.WHITE);
        photoScrollPane.getHorizontalScrollBar().setUnitIncrement(16);

        footer.add(photoScrollPane, BorderLayout.CENTER);

        // Bottom: status message and save button.
        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.setOpaque(false);

        saveButton.setText("Save Entry");
        saveButton.setFont(
                new Font("SansSerif", Font.BOLD, 14));
        saveButton.setBackground(PURPLE);
        saveButton.setForeground(Color.WHITE);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        saveButton.setPreferredSize(new Dimension(135, 42));

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveButton);

        actions.add(messageLabel, BorderLayout.CENTER);
        actions.add(buttonPanel, BorderLayout.EAST);

        footer.add(actions, BorderLayout.SOUTH);
        return footer;
    }

    private void wireListeners() {
        dateSpinner.addChangeListener(e -> viewModel.getState().setDate(toLocalDate((Date) dateSpinner.getValue())));

        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                viewModel.getState().setText(textArea.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                viewModel.getState().setText(textArea.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                viewModel.getState().setText(textArea.getText());
            }
        });

        addPhotoButton.addActionListener(e -> choosePhoto());

        findButton.addActionListener(e -> findLocation());
        // Pressing Enter in the Location field searches too.
        locationField.addActionListener(e -> findLocation());
        removeLocationButton.addActionListener(e -> {
            viewModel.getState().clearLocation();
            viewModel.getState().setLocationError(null);
            refreshLocation();
        });

        saveButton.addActionListener(e -> {
            WriteJournalEntryState state = viewModel.getState();
            controller.execute(state.getTripId(), state.getDate(), state.getText(), state.getPhotoPaths(),
                    state.getLocationName(), state.getLatitude(), state.getLongitude());
        });
    }

    private void findLocation() {
        // The lookup is quick but blocks the window, so show a busy cursor while it runs.
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        findButton.setEnabled(false);
        try {
            searchLocationController.execute(locationField.getText());
        }
        finally {
            findButton.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    /**
     * Shows the entry's location, its map preview, and any search error from the state.
     */
    private void refreshLocation() {
        WriteJournalEntryState state = viewModel.getState();
        if (state.getLocationError() != null) {
            locationLabel.setForeground(ERROR_COLOR);
            String keeping = state.getLocationName() == null ? "" : " Keeping the earlier location.";
            locationLabel.setText(state.getLocationError() + keeping);
        }
        else if (state.getLocationName() != null) {
            locationLabel.setForeground(STATUS_COLOR);
            locationLabel.setText("Tagged: " + state.getLocationName());
        }
        else {
            locationLabel.setText(" ");
        }

        byte[] mapImage = state.getMapImage();
        if (mapImage != null) {
            mapLabel.setIcon(new ImageIcon(mapImage));
            mapLabel.setText(null);
            mapLabel.setVisible(true);
        }
        else if (state.getLocationName() != null) {
            mapLabel.setIcon(null);
            mapLabel.setText("Map preview unavailable.");
            mapLabel.setVisible(true);
        }
        else {
            mapLabel.setVisible(false);
        }
        removeLocationButton.setEnabled(state.getLocationName() != null);
        revalidate();
        repaint();
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            viewModel.getState().addPhotoPath(chooser.getSelectedFile().getAbsolutePath());
            refreshPhotos();
        }
    }

    /**
     * Redraws the thumbnails from the state and enables "Add photo" only while there is room.
     */
    private void refreshPhotos() {
        thumbnailPanel.removeAll();
        for (String path : viewModel.getState().getPhotoPaths()) {
            thumbnailPanel.add(buildThumbnail(path));
        }
        int count = viewModel.getState().getPhotoPaths().size();
        photoCountLabel.setText("Photos (" + count + "/" + JournalEntry.MAX_PHOTOS + ")");
        addPhotoButton.setEnabled(count < JournalEntry.MAX_PHOTOS);
        thumbnailPanel.revalidate();
        thumbnailPanel.repaint();
    }

    private JPanel buildThumbnail(String path) {
        JLabel image = new JLabel();
        image.setHorizontalAlignment(SwingConstants.CENTER);
        image.setPreferredSize(new Dimension(THUMBNAIL_SIZE, THUMBNAIL_SIZE));
        ImageIcon icon = new ImageIcon(path);
        if (icon.getIconWidth() > 0) {
            image.setIcon(new ImageIcon(scaleToFit(icon.getImage(), icon.getIconWidth(), icon.getIconHeight())));
        }
        else {
            image.setText(new File(path).getName());
        }
        image.setToolTipText(path);

        JButton remove = new JButton("Remove");
        remove.addActionListener(e -> {
            viewModel.getState().removePhotoPath(path);
            refreshPhotos();
        });

        JPanel thumbnail = new JPanel(new BorderLayout(0, 4));
        thumbnail.add(image, BorderLayout.CENTER);
        thumbnail.add(remove, BorderLayout.SOUTH);
        return thumbnail;
    }

    private static Image scaleToFit(Image image, int width, int height) {
        double scale = Math.min((double) THUMBNAIL_SIZE / width, (double) THUMBNAIL_SIZE / height);
        int scaledWidth = Math.max(1, (int) (width * scale));
        int scaledHeight = Math.max(1, (int) (height * scale));
        return image.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
    }

    private static LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        WriteJournalEntryState state = (WriteJournalEntryState) evt.getNewValue();
        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(ERROR_COLOR);
            messageLabel.setText(state.getErrorMessage());
        }
        else if (state.getStatusMessage() != null) {
            messageLabel.setForeground(STATUS_COLOR);
            messageLabel.setText(state.getStatusMessage());
        }
        else {
            messageLabel.setText(" ");
        }
        refreshPhotos();
        refreshLocation();
    }

    public String getViewName() {
        return viewModel.getViewName();
    }
}
