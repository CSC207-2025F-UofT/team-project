package view;

import interface_adapter.ViewNames;
import interface_adapter.generate_outfit.GeneratedOutfitViewModel;
import interface_adapter.welcome.WelcomeController;
import use_case.algorithm.AlgorithmOutputData;

import java.util.List;

import javax.annotation.processing.Generated;
import javax.swing.*;
import java.awt.*;

public class GeneratedOutfitView extends JPanel {
    private static final int THUMBNAIL_SIZE = 160;
    private final JPanel outfitPanel = new JPanel(new GridLayout(0, 3, 12, 12));
    private final JButton homeButton = new JButton("Home");
    private WelcomeController navigationController;

    public GeneratedOutfitView (GeneratedOutfitViewModel viewModel) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildHeader(), BorderLayout.NORTH);

        final JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.add(outfitPanel, BorderLayout.NORTH);

        add(new JScrollPane(gridWrapper), BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(event -> {
            if ("state".equals(event.getPropertyName())) {
                showOutfit(viewModel.getState());
            }
        });

        homeButton.addActionListener(
                event -> navigationController.switchTo(ViewNames.WELCOME)
        );;

        showOutfit(viewModel.getState());
    }

    private void showOutfit(List<AlgorithmOutputData.ItemData> items) {
        outfitPanel.removeAll();
        if (items != null) {
            for (AlgorithmOutputData.ItemData item : items) {
                outfitPanel.add(createItemCard(item.getId(), item.getImagePath()));
            }
        }

        outfitPanel.revalidate();
        outfitPanel.repaint();
    }

    private JPanel createItemCard(String id, String imagePath) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        final JLabel photoLabel = new JLabel("No photo", SwingConstants.CENTER);

        if (imagePath != null && !imagePath.isBlank()) {
            final ImageIcon photo = new ImageIcon(imagePath);
            final int originalWidth = photo.getIconWidth();
            final int originalHeight = photo.getIconHeight();

            if (originalWidth > 0 && originalHeight > 0) {
                final double scale = Math.min(1.0,
                        Math.min(140.0 / originalWidth, 130.0 / originalHeight));
                final int width = Math.max(1, (int) Math.round(originalWidth * scale));
                final int height = Math.max(1, (int) Math.round(originalHeight * scale));

                final Image itemThumbnail = photo.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                photoLabel.setIcon(new ImageIcon(itemThumbnail));
                photoLabel.setText(null);
            }
        }
        card.add(photoLabel, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(170, 200));

        return card;
    }

    private JPanel buildHeader() {
        final JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("Generated Outfit"), BorderLayout.WEST);
        header.add(homeButton, BorderLayout.EAST);
        return header;
    }

    public void setNavigationController(WelcomeController navigationController) {
        this.navigationController = navigationController;
    }
}
