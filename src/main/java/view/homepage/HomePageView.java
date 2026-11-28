package view.homepage;


import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicScrollPaneUI;
import java.awt.*;
import java.awt.event.MouseWheelEvent;
import java.util.List;

/** The home page: the user's current quests, with the recommended quests below them. */
public final class HomePageView extends JPanel {
    private static final int CURRENT_QUESTS_TOP = 104;
    private static final int CURRENT_QUESTS_HEIGHT = 340;
    private static final int RECOMMENDED_QUESTS_TOP = CURRENT_QUESTS_TOP + CURRENT_QUESTS_HEIGHT + 8;

    public static final class QuestRow {
        private final String questName;
        private final Runnable onViewEntry;

        public QuestRow(String questName, Runnable onViewEntry) {
            this.questName = questName;
            this.onViewEntry = onViewEntry;
        }
    }

    private final JPanel questCardsPanel = new JPanel();
    private final JScrollPane questScrollPane = new JScrollPane(questCardsPanel);
    private final JPanel recommendedQuestsSlot = new JPanel(new BorderLayout());
    private double pendingScrollPixels;

    public HomePageView(final Runnable returnToHome) {
        setLayout(null);
        setBackground(HomePageStyle.PAPER);
        setPreferredSize(new Dimension(HomePageStyle.WIDTH, HomePageStyle.HEIGHT - NavigationBar.BAR_HEIGHT));
        HomePageStyle.addPageHeader(this, "Home", returnToHome);
        JLabel currentQuestsCaption = HomePageStyle.label("Current Quests",
                HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 18f));
        currentQuestsCaption.setBounds(18, 72, HomePageStyle.WIDTH - 36, 28);
        add(currentQuestsCaption);

        configureQuestScrollPane();
        add(questScrollPane);

        recommendedQuestsSlot.setBackground(HomePageStyle.PAPER);
        add(recommendedQuestsSlot);
    }

    /**
     * Shows the recommended quests section in the space below the current quests.
     *
     * @param recommendedQuestsView the component that displays the recommended quests
     */
    public void setRecommendedQuestsView(JComponent recommendedQuestsView) {
        recommendedQuestsSlot.removeAll();
        recommendedQuestsSlot.add(recommendedQuestsView, BorderLayout.CENTER);
        recommendedQuestsSlot.revalidate();
        recommendedQuestsSlot.repaint();
    }

    private void configureQuestScrollPane() {
        questCardsPanel.setLayout(new BoxLayout(questCardsPanel, BoxLayout.Y_AXIS));
        questCardsPanel.setBackground(HomePageStyle.PAPER);
        questCardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        // Keep the scrollbar in its own gutter even on platforms with overlay scrollbars.
        questScrollPane.setUI(new BasicScrollPaneUI());
        questScrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI());
        questScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(16, 0));
        questScrollPane.setBorder(null);
        questScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        questScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        questScrollPane.getVerticalScrollBar().setUnitIncrement(20);
        questScrollPane.setFocusable(true);
        questScrollPane.getAccessibleContext().setAccessibleName("Current quests list");
        InputMap scrollKeyBindings = questScrollPane.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        scrollKeyBindings.put(KeyStroke.getKeyStroke("UP"), "unitScrollUp");
        scrollKeyBindings.put(KeyStroke.getKeyStroke("DOWN"), "unitScrollDown");
        scrollKeyBindings.put(KeyStroke.getKeyStroke("PAGE_UP"), "scrollUp");
        scrollKeyBindings.put(KeyStroke.getKeyStroke("PAGE_DOWN"), "scrollDown");
        scrollKeyBindings.put(KeyStroke.getKeyStroke("HOME"), "scrollHome");
        scrollKeyBindings.put(KeyStroke.getKeyStroke("END"), "scrollEnd");
        // Swing's default wheel handler uses whole notches, losing small trackpad movements.
        questScrollPane.setWheelScrollingEnabled(false);
        questScrollPane.addMouseWheelListener(this::scrollWithWheel);
    }

    private void scrollWithWheel(MouseWheelEvent event) {
        double wheelRotation = event.getPreciseWheelRotation();
        if (wheelRotation == 0 || event.isShiftDown() || event.isControlDown() || event.isMetaDown()) {
            return;
        }
        JScrollBar verticalScrollBar = questScrollPane.getVerticalScrollBar();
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

    @Override
    public void doLayout() {
        super.doLayout();
        questScrollPane.setBounds(0, CURRENT_QUESTS_TOP, getWidth(), CURRENT_QUESTS_HEIGHT);
        recommendedQuestsSlot.setBounds(0, RECOMMENDED_QUESTS_TOP, getWidth(),
                Math.max(0, getHeight() - RECOMMENDED_QUESTS_TOP));
    }

    public void showCurrentQuests(List<QuestRow> quests) {
        pendingScrollPixels = 0;
        questCardsPanel.removeAll();
        if (quests.isEmpty()) {
            JLabel emptyStateLabel = HomePageStyle.label("There are no current quests yet.", HomePageStyle.UI_FONT.deriveFont(14f));
            emptyStateLabel.setAlignmentX(CENTER_ALIGNMENT);
            questCardsPanel.add(Box.createVerticalStrut(24));
            questCardsPanel.add(emptyStateLabel);
        }
        for (int questIndex = 0; questIndex < quests.size(); questIndex++) {
            if (questIndex > 0) {
                questCardsPanel.add(Box.createVerticalStrut(12));
            }
            questCardsPanel.add(createQuestCard(quests.get(questIndex)));
        }
        questScrollPane.getViewport().setViewPosition(new Point());
        questCardsPanel.revalidate();
        questCardsPanel.repaint();
    }

    private JPanel createQuestCard(QuestRow quest) {
        JPanel questCard = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics graphics) {
                HomePageStyle.paintRounded(graphics, HomePageStyle.CARD_GREEN, getWidth(), getHeight(), 36);
            }
        };
        questCard.setOpaque(false);
        questCard.setAlignmentX(CENTER_ALIGNMENT);
        Dimension cardSize = new Dimension(378, 98);
        questCard.setMinimumSize(cardSize);
        questCard.setPreferredSize(cardSize);
        questCard.setMaximumSize(cardSize);

        JLabel questNameLabel = HomePageStyle.label(quest.questName, HomePageStyle.UI_FONT.deriveFont(14f));
        questNameLabel.setToolTipText(quest.questName);
        questNameLabel.setBounds(12, 12, 354, 39);
        questCard.add(questNameLabel);

        JButton viewEntryButton = HomePageStyle.roundedButton("View Entry", HomePageStyle.PAPER, quest.onViewEntry);
        viewEntryButton.setBounds(145, 64, 88, 24);
        questCard.add(viewEntryButton);
        return questCard;
    }
}
