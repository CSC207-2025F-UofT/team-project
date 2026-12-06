package view;

import interface_adapter.ViewNames;
import interface_adapter.algorithm.AlgorithmController;
import interface_adapter.algorithm.GeneratedOutfitViewModel;
import interface_adapter.welcome.WelcomeController;
import interface_adapter.algorithm.ResultItemDisplayData;

import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.function.Supplier;

public class GeneratedOutfitView extends JPanel {
    private static final int THUMBNAIL_SIZE = 160;
//    private final JPanel outfitPanel = new JPanel(new GridLayout(0, 1, 12, 12));
    private final JPanel outfitPanel = new JPanel();
    private final JButton homeButton = new JButton("Home");
    private final JButton closetButton = new JButton("Closet");
    private final JButton regenerateButton = new JButton("Hmm... Regenerate Random Outfit");
    private WelcomeController navigationController;
    private Supplier<AlgorithmController> algorithmController;

    private final Color darkest = Color.decode("#d45776");
    private final Color lightest = Color.decode("#fffcfd");

    public GeneratedOutfitView (GeneratedOutfitViewModel viewModel) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildHeader(), BorderLayout.NORTH);

        outfitPanel.setLayout(new BoxLayout(outfitPanel, BoxLayout.Y_AXIS));

        final JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.add(outfitPanel, BorderLayout.NORTH);
        outfitPanel.setOpaque(false);
        gridWrapper.setOpaque(false);

//        add(new JScrollPane(gridWrapper), BorderLayout.CENTER);
        JScrollPane scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);

        add(scrollPane, BorderLayout.CENTER);

        add(buildFooter(), BorderLayout.SOUTH);


        viewModel.addPropertyChangeListener(event -> {
            if ("state".equals(event.getPropertyName())) {
                showOutfit(viewModel.getState());
            }
        });

        homeButton.addActionListener(
                event -> navigationController.switchTo(ViewNames.WELCOME)
        );

        closetButton.addActionListener(
                event -> navigationController.switchTo(ViewNames.CLOSET));

        regenerateButton.addActionListener(
                event -> algorithmController.get().generateRandom());

        showOutfit(viewModel.getState());
    }

    private void showOutfit(List<ResultItemDisplayData> items) {
        outfitPanel.removeAll();
        if (items != null) {
            for (ResultItemDisplayData item : items) {
                outfitPanel.add(createItemCard(item.getId(), item.getImagePath()));
                outfitPanel.add(Box.createVerticalStrut(12));
            }
        }

        outfitPanel.revalidate();
        outfitPanel.repaint();

        SwingUtilities.invokeLater(() -> {
            Window window = SwingUtilities.getWindowAncestor(this);

            if (window != null) {
                Dimension size = new Dimension(
                        465, items.size() == 2 ? 580 : 780);

                window.setMinimumSize(size);
                window.setSize(size);
                window.setLocationRelativeTo(null);
            }
        });
    }

    private JPanel createItemCard(String id, String imagePath) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(lightest);
        card.setBorder(BorderFactory.createLineBorder(darkest, 3, true));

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
//        card.setPreferredSize(new Dimension(170, 200));
        card.setPreferredSize(new Dimension(200, 180));
        card.setMaximumSize(new Dimension(200, 180));
        card.setMinimumSize(new Dimension(200, 180));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        return card;
    }

    private JPanel buildHeader() {
        final JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(435, 70));

        JLabel title = new JLabel("Today's Generated Outfit");
        title.setFont(new Font("Apple Chancery", Font.BOLD, 30));
        title.setForeground(darkest);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(title, BorderLayout.CENTER);
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        return header;
    }

    private JPanel buildFooter() {
        final JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        regenerateButton.setForeground(darkest);
        homeButton.setForeground(darkest);
        closetButton.setForeground(darkest);

        footer.add(regenerateButton);
        footer.add(Box.createHorizontalGlue());
        footer.add(homeButton);
        footer.add(closetButton);
        footer.setOpaque(false);

        return footer;
    }

    public void setNavigationController(WelcomeController navigationController) {
        this.navigationController = navigationController;
    }

    public void setAlgorithmController(
            Supplier<AlgorithmController> controller) {
        this.algorithmController = controller;
    }

    private final Image background = new ImageIcon(
            Objects.requireNonNull(getClass().getResource("/background.JPEG"))
    ).getImage();

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    }

}
