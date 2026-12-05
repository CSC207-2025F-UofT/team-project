package view;

import interface_adapter.view_library_map.ViewLibraryMapViewModel;
import use_case.view_library_map.LibraryLocationData;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.URL;

public class LibraryMapView extends JPanel
        implements PropertyChangeListener {

    private static final Color UOFT_BLUE = new Color(0x2D4A8A);
    private static final Color GOLD = new Color(0x9A7B2F);
    private static final Color BACKGROUND = new Color(0xF8F6F0);

    private final ViewLibraryMapViewModel viewModel;

    private final JLabel titleLabel =
            new JLabel("Find your library");

    private final JLabel libraryLabel = new JLabel(" ");
    private final JLabel addressLabel = new JLabel(" ");

    private final JButton backButton = new JButton("Back");

    private final MapPanel mapPanel;

    public LibraryMapView(ViewLibraryMapViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        titleLabel.setFont(
                titleLabel.getFont().deriveFont(Font.BOLD, 26f));
        titleLabel.setForeground(UOFT_BLUE);

        libraryLabel.setFont(
                libraryLabel.getFont().deriveFont(Font.BOLD, 20f));
        libraryLabel.setForeground(UOFT_BLUE);

        addressLabel.setFont(
                addressLabel.getFont().deriveFont(14f));

        mapPanel = new MapPanel();

        JLabel attributionLabel =
                new JLabel("© OpenStreetMap contributors");

        attributionLabel.setFont(
                attributionLabel.getFont().deriveFont(10f));

        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        libraryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        addressLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mapPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        attributionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(titleLabel);
        add(Box.createVerticalStrut(12));

        add(mapPanel);
        add(attributionLabel);
        add(Box.createVerticalStrut(12));

        add(libraryLabel);
        add(Box.createVerticalStrut(5));
        add(addressLabel);
        add(Box.createVerticalStrut(12));

        add(backButton);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

        if (viewModel.getError() != null) {
            libraryLabel.setText(viewModel.getError());
            addressLabel.setText(" ");
        } else {
            LibraryLocationData location =
                    viewModel.getMatchedLocation();

            if (location != null) {
                libraryLabel.setText(
                        location.libraryName());

                addressLabel.setText(location.address());
            }
        }

        mapPanel.repaint();
        revalidate();
        repaint();
    }

    /**
     * Draws the campus map and library markers.
     */
    private class MapPanel extends JPanel {

        private BufferedImage mapImage;

        MapPanel() {
            setPreferredSize(new Dimension(520, 460));
            setBackground(BACKGROUND);

            try {
                URL resource = getClass().getResource(
                        "/campus_map.png");

                if (resource != null) {
                    mapImage = ImageIO.read(resource);
                }
            } catch (IOException e) {
                mapImage = null;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            if (mapImage == null) {
                g2.drawString("Campus map could not be loaded.",
                        20, 30);
                g2.dispose();
                return;
            }

            double scale = Math.min(
                    (double) getWidth() / mapImage.getWidth(),
                    (double) getHeight() / mapImage.getHeight());

            int imageWidth =
                    (int) (mapImage.getWidth() * scale);

            int imageHeight =
                    (int) (mapImage.getHeight() * scale);

            int offsetX = (getWidth() - imageWidth) / 2;
            int offsetY = (getHeight() - imageHeight) / 2;

            g2.drawImage(mapImage,
                    offsetX, offsetY,
                    imageWidth, imageHeight, null);

            LibraryLocationData matchedLocation =
                    viewModel.getMatchedLocation();

            // Draw the non-matched libraries first.
            for (LibraryLocationData location :
                    viewModel.getAllLocations()) {

                if (matchedLocation == null ||
                        !location.libraryId().equals(matchedLocation.libraryId())) {

                    drawMarker(g2, location, false,
                            offsetX, offsetY,
                            imageWidth, imageHeight);
                }
            }

            // Draw the matched library last so it stays visible.
            if (matchedLocation != null) {
                drawMarker(g2, matchedLocation, true,
                        offsetX, offsetY,
                        imageWidth, imageHeight);
            }

            g2.dispose();
        }

        private void drawMarker(
                Graphics2D g2,
                LibraryLocationData location,
                boolean matched,
                int offsetX,
                int offsetY,
                int imageWidth,
                int imageHeight) {

            Point2D.Double position =
                    LibraryMapPositions.getPosition(
                            location.libraryId());
            if (position == null) {
                return;
            }

            int x = offsetX + (int) (position.x * imageWidth);
            int y = offsetY + (int) (position.y * imageHeight);

            int radius = matched ? 10 : 5;

            if (matched) {
                g2.setColor(new Color(45, 74, 138, 65));

                g2.fillOval(x - 18, y - 18, 36, 36);
            }

            g2.setColor(matched ? UOFT_BLUE : GOLD);

            g2.fillOval(
                    x - radius,
                    y - radius,
                    radius * 2,
                    radius * 2);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));

            g2.drawOval(
                    x - radius,
                    y - radius,
                    radius * 2,
                    radius * 2);
        }
    }
}
