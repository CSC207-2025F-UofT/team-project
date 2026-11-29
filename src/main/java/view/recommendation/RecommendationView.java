package view.recommendation;

import interface_adapter.recommend.QuestSummary;
import interface_adapter.recommend.RecommendViewModel;
import view.homepage.HomePageStyle;
import view.homepage.NavigationBar;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicScrollPaneUI;
import java.awt.*;
import java.awt.event.MouseWheelEvent;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The recommendation page: a scrolling list of recommended quests, best match first.
 * It re-renders whenever the RecommendViewModel changes, so it needs no code of its own
 * to react to the use case.
 */
public final class RecommendationView extends JPanel {

    private static final int LIST_Y = 76;
    private static final int BOTTOM_BAR_HEIGHT = 64;
    private static final int LIST_HEIGHT = HomePageStyle.HEIGHT - NavigationBar.BAR_HEIGHT
            - LIST_Y - BOTTOM_BAR_HEIGHT;
    private static final Dimension CARD_SIZE = new Dimension(378, 118);

    private final JPanel cardsPanel = new JPanel();
    private final JScrollPane scrollPane = new JScrollPane(cardsPanel);
    private final Consumer<QuestSummary> onViewQuest;
    private final BiConsumer<QuestSummary, Boolean> onFavoriteChange;
    private double pendingScrollPixels;

    /**
     * @param viewModel          listened to; the list shows its current quest summaries
     * @param onBack             called when the back arrow is pressed (e.g. return to home)
     * @param onRetakeQuestionnaire called when "Retake questionnaire" is pressed
     * @param onViewQuest        called with the quest whose "View Quest" button was pressed
     * @param onFavoriteChange   called with the quest and its new starred state when a heart is toggled
     */
    public RecommendationView(RecommendViewModel viewModel, Runnable onBack,
                              Runnable onRetakeQuestionnaire,
                              Consumer<QuestSummary> onViewQuest,
                              BiConsumer<QuestSummary, Boolean> onFavoriteChange) {
        this.onViewQuest = onViewQuest;
        this.onFavoriteChange = onFavoriteChange;
        setLayout(null);
        setBackground(HomePageStyle.PAPER);
        setPreferredSize(new Dimension(HomePageStyle.WIDTH,
                HomePageStyle.HEIGHT - NavigationBar.BAR_HEIGHT));
        HomePageStyle.addPageHeader(this, "Recommended");
        addBackButton(onBack);

        configureScrollPane();
        scrollPane.setBounds(0, LIST_Y, HomePageStyle.WIDTH, LIST_HEIGHT);
        add(scrollPane);

        JButton retakeButton = HomePageStyle.roundedButton("Retake questionnaire",
                HomePageStyle.GREEN, onRetakeQuestionnaire);
        retakeButton.setFont(HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 14f));
        retakeButton.setBounds((HomePageStyle.WIDTH - 220) / 2, LIST_Y + LIST_HEIGHT + 12, 220, 40);
        add(retakeButton);

        viewModel.addPropertyChangeListener(
                event -> showQuests(viewModel.getState().getQuestSummaries()));
        showQuests(viewModel.getState().getQuestSummaries());
    }

    /** Back arrow in the top-left corner (addPageHeader no longer draws one). */
    private void addBackButton(Runnable onBack) {
        JButton backButton = HomePageStyle.paintedButton("Back", (graphics, width, height) -> {
            graphics.translate(width, 0);
            graphics.scale(-1, 1);   // mirror the right-pointing arrow into a left-pointing one
            HomePageStyle.paintNextArrow(graphics, width, height);
        }, onBack);
        backButton.setBounds(18, 24, 32, 32);
        add(backButton);
    }

    /** Replaces the list with one card per quest, and scrolls back to the top. */
    public void showQuests(List<QuestSummary> quests) {
        pendingScrollPixels = 0;
        cardsPanel.removeAll();
        if (quests.isEmpty()) {
            JLabel emptyLabel = HomePageStyle.label("No recommendations yet. Try the questionnaire!",
                    HomePageStyle.UI_FONT.deriveFont(14f));
            emptyLabel.setAlignmentX(CENTER_ALIGNMENT);
            cardsPanel.add(Box.createVerticalStrut(24));
            cardsPanel.add(emptyLabel);
        }
        for (int index = 0; index < quests.size(); index++) {
            if (index > 0) {
                cardsPanel.add(Box.createVerticalStrut(12));
            }
            cardsPanel.add(createCard(quests.get(index)));
        }
        scrollPane.getViewport().setViewPosition(new Point());
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    // ----- Scrolling (same behaviour as the current quests list on the home page) ---------

    private void configureScrollPane() {
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(HomePageStyle.PAPER);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        scrollPane.setUI(new BasicScrollPaneUI());
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(16, 0));
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.getAccessibleContext().setAccessibleName("Recommended quests list");
        // Swing's default wheel handler uses whole notches, losing small trackpad movements.
        scrollPane.setWheelScrollingEnabled(false);
        scrollPane.addMouseWheelListener(this::scrollWithWheel);
    }

    private void scrollWithWheel(MouseWheelEvent event) {
        double wheelRotation = event.getPreciseWheelRotation();
        if (wheelRotation == 0 || event.isShiftDown() || event.isControlDown() || event.isMetaDown()) {
            return;
        }
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        int direction = wheelRotation < 0 ? -1 : 1;
        int pixelsPerWheelNotch = event.getScrollType() == MouseWheelEvent.WHEEL_BLOCK_SCROLL
                ? verticalScrollBar.getBlockIncrement(direction)
                : event.getScrollAmount() * verticalScrollBar.getUnitIncrement(direction);
        pendingScrollPixels += wheelRotation * pixelsPerWheelNotch;
        int wholePixelsToScroll = (int) pendingScrollPixels;
        pendingScrollPixels -= wholePixelsToScroll;
        verticalScrollBar.setValue(verticalScrollBar.getValue() + wholePixelsToScroll);
        event.consume();
    }

    // ----- One quest card -----------------------------------------------------------------

    private JPanel createCard(QuestSummary quest) {
        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics graphics) {
                HomePageStyle.paintRounded(graphics, HomePageStyle.RECOMMENDED_CARD,
                        getWidth(), getHeight(), 36);
            }
        };
        card.setOpaque(false);
        card.setAlignmentX(CENTER_ALIGNMENT);
        card.setMinimumSize(CARD_SIZE);
        card.setPreferredSize(CARD_SIZE);
        card.setMaximumSize(CARD_SIZE);

        JLabel nameLabel = HomePageStyle.label(quest.getName(),
                HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 15f));
        nameLabel.setToolTipText(quest.getName());
        nameLabel.setBounds(40, 14, CARD_SIZE.width - 80, 28);
        card.add(nameLabel);

        String details = quest.getTimeText() + "  \u00b7  " + quest.getCostText()
                + "  \u00b7  " + quest.getExp() + " XP";
        JLabel detailsLabel = HomePageStyle.label(details, HomePageStyle.UI_FONT.deriveFont(13f));
        detailsLabel.setForeground(HomePageStyle.PROFILE_MUTED);
        detailsLabel.setBounds(12, 46, CARD_SIZE.width - 24, 22);
        card.add(detailsLabel);

        JToggleButton favoriteButton = new JToggleButton() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D heartGraphics = (Graphics2D) graphics.create();
                heartGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                HomePageStyle.paintHeart(heartGraphics, getWidth(), getHeight(), isSelected());
                heartGraphics.dispose();
            }
        };
        favoriteButton.getAccessibleContext().setAccessibleName("Favourite");
        favoriteButton.setToolTipText("Favourite");
        favoriteButton.setOpaque(false);
        favoriteButton.setBorderPainted(false);
        favoriteButton.setContentAreaFilled(false);
        favoriteButton.setFocusPainted(false);
        favoriteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        favoriteButton.setSelected(quest.isStarred());
        favoriteButton.addActionListener(event ->
                onFavoriteChange.accept(quest, favoriteButton.isSelected()));
        favoriteButton.setBounds(CARD_SIZE.width - 36, 10, 22, 22);
        card.add(favoriteButton);

        JButton viewQuestButton = HomePageStyle.roundedButton("Start Quest", Color.WHITE,
                () -> onViewQuest.accept(quest));
        viewQuestButton.setBounds((CARD_SIZE.width - 100) / 2, 80, 100, 28);
        card.add(viewQuestButton);
        return card;
    }
}