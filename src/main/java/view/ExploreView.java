package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.explore.ExploreState;
import interface_adapter.explore.ExploreViewModel;
import interface_adapter.explore.ExploreViewModelListener;
import interface_adapter.logged_in.LoggedInViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * The View for the Explore Use Case: each user's photos, grouped by user.
 * Clicking a photo opens it in full size with its details.
 */
public class ExploreView extends JPanel implements ExploreViewModelListener {

    private static final float TITLE_FONT_SCALE = 1.5f;
    private static final float SMALL_FONT_SCALE = 0.8f;
    private static final int PADDING = 16;
    private static final int GAP = 12;
    private static final int PHOTOS_PER_ROW = 4;
    private static final int THUMBNAIL_WIDTH = 180;
    private static final int THUMBNAIL_HEIGHT = 135;
    private static final int SCROLL_SPEED = 16;

    private final ExploreViewModel exploreViewModel;
    private final JPanel contentPanel = new JPanel();

    private ViewSwitchController viewSwitchController;

    /**
     * Creates an ExploreView with given view model.
     * @param exploreViewModel The view model for this view.
     */
    public ExploreView(ExploreViewModel exploreViewModel) {
        this.exploreViewModel = exploreViewModel;
        exploreViewModel.addListener(this);

        final JLabel title = new JLabel(ExploreViewModel.TITLE_LABEL);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize() * TITLE_FONT_SCALE));

        final JButton back = new JButton(ExploreViewModel.BACK_BUTTON_LABEL);
        back.addActionListener(evt -> viewSwitchController.switchTo(LoggedInViewModel.VIEW_NAME));

        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        topBar.add(title, BorderLayout.WEST);
        topBar.add(back, BorderLayout.EAST);

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, PADDING, PADDING, PADDING));

        // Keep the content at the top of the scroll area instead of stretching it.
        final JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.add(contentPanel, BorderLayout.NORTH);
        final JScrollPane scrollPane = new JScrollPane(contentWrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_SPEED);

        this.setLayout(new BorderLayout());
        this.add(topBar, BorderLayout.NORTH);
        this.add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Rebuilds the page from the latest explore state.
     */
    @Override
    public void stateChanged() {
        final ExploreState state = exploreViewModel.getState();
        contentPanel.removeAll();

        if (state.getMessage() != null) {
            final JLabel message = new JLabel(state.getMessage());
            message.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(message);
        }
        else {
            for (ExploreState.UserSection section : state.getSections()) {
                contentPanel.add(createUserSection(section));
                contentPanel.add(Box.createVerticalStrut(GAP * 2));
            }
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * Creates the section for one user: their username followed by their photos.
     * @param section The user and their photos.
     * @return The panel for the section.
     */
    private JPanel createUserSection(ExploreState.UserSection section) {
        final JLabel username = new JLabel(section.getUsername());
        username.setFont(username.getFont().deriveFont(Font.BOLD));

        final JPanel photos = new JPanel(new GridLayout(0, PHOTOS_PER_ROW, GAP, GAP));
        for (ExploreState.Photo photo : section.getPhotos()) {
            photos.add(createPhotoCard(photo));
        }
        // Fill the last row so the cards keep the same size.
        final int remainder = section.getPhotos().size() % PHOTOS_PER_ROW;
        if (remainder != 0) {
            for (int i = remainder; i < PHOTOS_PER_ROW; i++) {
                photos.add(new JPanel());
            }
        }

        final JPanel panel = new JPanel(new BorderLayout(0, GAP / 2));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(username, BorderLayout.NORTH);
        panel.add(photos, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates the card for one photo: a thumbnail with its title, celestial object and date.
     * Clicking the card opens the photo in full size.
     * @param photo The photo to show.
     * @return The panel for the card.
     */
    private JPanel createPhotoCard(ExploreState.Photo photo) {
        final ImagePreview thumbnail = new ImagePreview(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
        thumbnail.setAlignmentX(Component.LEFT_ALIGNMENT);
        thumbnail.setOpaque(true);
        thumbnail.setBackground(Color.BLACK);
        final BufferedImage image = ImageLoader.load(photo.getImagePath());
        if (image != null) {
            thumbnail.setImage(image);
        }
        else {
            thumbnail.setImage(ImageLoader.placeholder());
        }

        final JLabel title = new JLabel(photo.getTitle());
        final JLabel details = new JLabel(photo.getCelestialObject() + " - " + photo.getDateTaken());
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.setFont(details.getFont().deriveFont(details.getFont().getSize() * SMALL_FONT_SCALE));

        final JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(thumbnail);
        card.add(title);
        card.add(details);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                new PhotoDetailDialog(SwingUtilities.getWindowAncestor(ExploreView.this), photo)
                        .setVisible(true);
            }
        });
        return card;
    }

    /**
     * Sets the controller used when the user clicks Back.
     * @param viewSwitchController The controller for switching views.
     */
    public void setViewSwitchController(ViewSwitchController viewSwitchController) {
        this.viewSwitchController = viewSwitchController;
    }
}
