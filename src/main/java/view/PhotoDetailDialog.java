package view;

import interface_adapter.explore.ExploreState;
import interface_adapter.explore.ExploreViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * A popup window showing a full-size photo and its details.
 */
class PhotoDetailDialog extends JDialog {

    private static final double MAX_SCREEN_WIDTH_RATIO = 0.7;
    private static final double MAX_SCREEN_HEIGHT_RATIO = 0.6;
    private static final int PADDING = 12;

    /**
     * Creates a PhotoDetailDialog for the given photo.
     * The photo is shown as large as possible, up to part of the screen size, without being enlarged.
     * @param owner The window the dialog belongs to.
     * @param photo The photo to show.
     */
    PhotoDetailDialog(Window owner, ExploreState.Photo photo) {
        super(owner, photo.getTitle(), ModalityType.APPLICATION_MODAL);

        BufferedImage image = ImageLoader.load(photo.getImagePath());
        final boolean loaded = image != null;
        if (!loaded) {
            image = ImageLoader.placeholder();
        }

        final Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        final double scale = Math.min(1.0, Math.min(
                screen.width * MAX_SCREEN_WIDTH_RATIO / image.getWidth(),
                screen.height * MAX_SCREEN_HEIGHT_RATIO / image.getHeight()));
        final ImagePreview preview = new ImagePreview(
                (int) (image.getWidth() * scale), (int) (image.getHeight() * scale));
        preview.setImage(image);

        final JPanel details = new JPanel(new GridLayout(0, 1));
        details.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        if (!loaded) {
            details.add(new JLabel(ExploreViewModel.IMAGE_ERROR_MESSAGE));
        }
        details.add(new JLabel("Title: " + photo.getTitle()));
        details.add(new JLabel("Posted by: " + photo.getUsername()));
        details.add(new JLabel("Celestial object: " + photo.getCelestialObject()));
        details.add(new JLabel("Date taken: " + photo.getDateTaken()));

        final JButton close = new JButton("Close");
        close.addActionListener(evt -> dispose());
        final JPanel buttons = new JPanel();
        buttons.add(close);

        final JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(details, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        final JPanel imagePanel = new JPanel();
        imagePanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, 0, PADDING));
        imagePanel.add(preview);

        this.setLayout(new BorderLayout());
        this.add(imagePanel, BorderLayout.CENTER);
        this.add(bottom, BorderLayout.SOUTH);
        this.pack();
        this.setLocationRelativeTo(owner);
    }
}
