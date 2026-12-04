package view;

import interface_adapter.discover_dishes.DishCardData;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class DishCardPanel extends JPanel {
    private final DishCardData dish;
    private final JLabel photo = new JLabel();
    private final JButton star = new JButton();
    private boolean saved;
    private SwingWorker<ImageIcon, Void> imageLoader;

    public DishCardPanel(DishCardData dish, String countryName, boolean saved, Consumer<Boolean> saveChange) {
        this.dish = dish;
        setLayout(null);
        setPreferredSize(new Dimension(270, 180));
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JLabel title = new JLabel(dish.name);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        title.setBounds(15, 0, 245, 50);
        add(title);

        photo.setBounds(10, 40, 150, 130);
        photo.setText(dish.imageUrl == null || dish.imageUrl.isBlank() ? "No Image" : "Loading image…");
        add(photo);

        JLabel country = new JLabel(countryName);
        country.setBounds(175, 60, 90, 20);
        add(country);

        JButton recipe = new JButton("Recipe");
        recipe.setBounds(175, 90, 75, 20);
        recipe.addActionListener(event -> new DishDetailsDialog(SwingUtilities.getWindowAncestor(this),
                dish.name, countryName, dish.imageUrl, dish.instruction).setVisible(true));
        add(recipe);

        star.setFont(new Font("Arial", Font.BOLD, 30));
        star.setBorderPainted(false);
        star.setContentAreaFilled(false);
        star.setFocusPainted(false);
        star.setBounds(170, 120, 85, 40);
        setSaved(saved);
        star.addActionListener(event -> {
            boolean requested = !this.saved;
            try {
                saveChange.accept(requested);
                setSaved(requested);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Could not save your bucket list. Please try again.",
                        "Bucket List", JOptionPane.ERROR_MESSAGE);
            }
        });
        add(star);
    }

    public DishCardData getDish() {
        return dish;
    }

    public void setSaved(boolean saved) {
        this.saved = saved;
        star.setText(saved ? "★" : "☆");
        star.setForeground(saved ? new Color(255, 210, 0) : Color.BLACK);
        star.setToolTipText(saved ? "Remove from my bucket list" : "Add to my bucket list");
        star.getAccessibleContext().setAccessibleName(star.getToolTipText());
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (dish.imageUrl == null || dish.imageUrl.isBlank() || photo.getIcon() != null || imageLoader != null) {
            return;
        }
        // Thumbnails must not block opening or scrolling a large saved list.
        imageLoader = new SwingWorker<>() {
            @Override
            protected ImageIcon doInBackground() throws IOException {
                URLConnection connection = new URL(dish.imageUrl).openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                try (java.io.InputStream input = connection.getInputStream()) {
                    BufferedImage image = ImageIO.read(input);
                    if (image == null) {
                        throw new IOException("Unsupported image");
                    }
                    return new ImageIcon(image.getScaledInstance(150, 130, Image.SCALE_SMOOTH));
                }
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                try {
                    photo.setIcon(get());
                    photo.setText(null);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    photo.setText("Image unavailable");
                }
            }
        };
        imageLoader.execute();
    }

    @Override
    public void removeNotify() {
        if (imageLoader != null) {
            imageLoader.cancel(true);
            imageLoader = null;
        }
        super.removeNotify();
    }
}
