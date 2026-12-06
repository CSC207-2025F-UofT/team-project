/**
 * The Swing screen for showing the closet filtered by category, plus counts and stats.
 * The closet screen: category tabs or a dropdown (All, Tops, Bottoms),
 * a grid of item pictures, counts beside each category, and an "Add Item" button.
 * Only shows things and passes clicks to the Controller; no logic here.
 *TODO: for Rie
 */

package view;
import java.awt.*;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import interface_adapter.ViewNames;
import interface_adapter.browse_closet.ClosetItemDisplayData;
import interface_adapter.browse_closet.BrowseClosetController;
import interface_adapter.browse_closet.BrowseClosetState;

import interface_adapter.browse_closet.BrowseClosetViewModel;
import java.util.List;
import interface_adapter.welcome.WelcomeController;

import java.util.Objects;
import javax.swing.ImageIcon;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class ClosetView extends JPanel {
    private BrowseClosetController viewClosetController;
    private WelcomeController navigationController;

    private final JButton allButton = new JButton("All");
    private final JButton topsButton = new JButton("Tops");
    private final JButton bottomsButton = new JButton("Bottoms");
    private final JButton backToHomeButton = new JButton("Home");
    private final JButton addItemButton = new JButton("Add Item");

    private final JPanel itemsPanel = new JPanel();

    private final Color darkest = Color.decode("#d45776");
    private final Color lightest = Color.decode("#fffcfd");

    public ClosetView(BrowseClosetViewModel viewModel) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Heading and category buttons.
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(435, 83));

        JLabel title = new JLabel("My Closet");
        title.setFont(new Font("Apple Chancery", Font.BOLD, 30));
        title.setForeground(darkest);
        headerPanel.add(title, BorderLayout.NORTH);

        JPanel categoryPanel = new JPanel(new FlowLayout());
        categoryPanel.add(allButton);
        categoryPanel.add(topsButton);
        categoryPanel.add(bottomsButton);
        categoryPanel.setOpaque(false);

        allButton.addActionListener(e -> viewClosetController.execute(BrowseClosetController.ALL));
        topsButton.addActionListener(e -> viewClosetController.execute(BrowseClosetController.TOPS));
        bottomsButton.addActionListener(e -> viewClosetController.execute(BrowseClosetController.BOTTOMS));

        headerPanel.add(categoryPanel, BorderLayout.CENTER);
        headerPanel.setOpaque(false);
        add(headerPanel, BorderLayout.NORTH);

        // Scrollable clothing grid.
        itemsPanel.setLayout(new GridLayout(0, 2, 3, 3));
        itemsPanel.setBackground(lightest);
        final JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.add(itemsPanel, BorderLayout.NORTH);

        emptyMessage.setVisible(false);
        gridWrapper.add(emptyMessage, BorderLayout.CENTER);

        final JScrollPane scrollPane = new JScrollPane(gridWrapper);

        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = darkest;
                this.trackColor = lightest;
            }
        });
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));

        scrollPane.setPreferredSize(new Dimension(600, 350));
        add(scrollPane, BorderLayout.CENTER);

        // Add Item button.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(backToHomeButton);
        bottomPanel.add(addItemButton);
        bottomPanel.setOpaque(false);
        add(bottomPanel, BorderLayout.SOUTH);

        backToHomeButton.addActionListener(
                e -> navigationController.switchTo(ViewNames.WELCOME));
        addItemButton.addActionListener(
                e -> navigationController.switchTo(ViewNames.ADD_CLOTHING));

        viewModel.addPropertyChangeListener(event -> {
            if ("state".equals(event.getPropertyName())) {
                final BrowseClosetState state = viewModel.getState();
                updateGrid(state.getItems());

                if (state.getTotalCount() == 0) {
                    emptyMessage.setText("Your closet is empty!");
                } else if (state.getItems().isEmpty()) {
                    emptyMessage.setText("There are no clothing items in this category. Click *Add Item* to add one!");
                }

                emptyMessage.setVisible(state.getItems().isEmpty());

                allButton.setText("All (" + state.getTotalCount() + ")");
                topsButton.setText("Tops (" + state.getTopCount() + ")");
                bottomsButton.setText("Bottoms (" + state.getBottomCount() + ")");
            }
        });
    }

    private void updateGrid(List<ClosetItemDisplayData> items) {
        itemsPanel.removeAll();
        for (ClosetItemDisplayData item : items) {
            itemsPanel.add(createItemCard(
                    item.getName(), item.getCategory(), item.getColor(), item.getImagePath()));
        }
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private final JLabel emptyMessage = new JLabel("", SwingConstants.CENTER);

    private JPanel createItemCard(String name, String category, String colour, String imagePath) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(lightest);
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
        card.add(new JLabel(name, SwingConstants.CENTER), BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(170, 200));

        return card;
    }


    public void setViewClosetController(BrowseClosetController controller) {
        this.viewClosetController = controller;
    }
    public void setNavigationController(WelcomeController navigationController) {
        this.navigationController = navigationController;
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
