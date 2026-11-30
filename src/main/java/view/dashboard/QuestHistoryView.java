package view.dashboard;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import view.homepage.HomePageStyle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicScrollPaneUI;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * The History page: total EXP earned, then every completed and cancelled
 * quest, newest first (Use Case 2.4). Styled like the homepage's cards.
 */
public final class QuestHistoryView extends JPanel implements PropertyChangeListener {

    private static final int CARD_WIDTH = 378;
    private static final int SUMMARY_Y = 74;
    private static final int SUMMARY_HEIGHT = 60;

    private final JLabel summary = HomePageStyle.label("", HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 16f));
    private final JPanel cards = new JPanel();

    /**
     * Creates the page.
     *
     * @param viewModel the dashboard state, shared with the homepage's current quests
     */
    public QuestHistoryView(DashboardViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);
        setLayout(null);
        setBackground(HomePageStyle.PAPER);
        setPreferredSize(new Dimension(HomePageStyle.WIDTH, HomePageStyle.HEIGHT));
        HomePageStyle.addPageHeader(this, "History");

        JPanel summaryCard = roundedPanel(HomePageStyle.CARD_GREEN, CARD_WIDTH, SUMMARY_HEIGHT);
        summaryCard.setBounds((HomePageStyle.WIDTH - CARD_WIDTH) / 2, SUMMARY_Y, CARD_WIDTH, SUMMARY_HEIGHT);
        summary.setBounds(0, 0, CARD_WIDTH, SUMMARY_HEIGHT);
        summaryCard.add(summary);
        add(summaryCard);

        JScrollPane list = scrollingList(cards);
        int listY = SUMMARY_Y + SUMMARY_HEIGHT + 14;
        list.setBounds(8, listY, HomePageStyle.WIDTH - 16, HomePageStyle.HEIGHT - listY);
        add(list);

        render(viewModel.getState());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        render((DashboardState) event.getNewValue());
    }

    private void render(DashboardState state) {
        summary.setText(state.getSummary().isEmpty() ? "No quests completed yet" : state.getSummary());
        cards.removeAll();
        addSection("Completed", state.getCompleted(), HomePageStyle.CARD_GREEN, HomePageStyle.INK,
                "Completed quests will show up here.");
        cards.add(Box.createVerticalStrut(18));
        addSection("Cancelled", state.getCancelled(), HomePageStyle.XP_TRACK, HomePageStyle.PROFILE_MUTED,
                "No cancelled quests.");
        cards.revalidate();
        cards.repaint();
    }

    private void addSection(String title, List<DashboardState.QuestCard> section, Color fill,
                            Color textColour, String emptyText) {
        cards.add(caption(title + " (" + section.size() + ")"));
        cards.add(Box.createVerticalStrut(6));
        if (section.isEmpty()) {
            JLabel empty = HomePageStyle.label(emptyText, HomePageStyle.UI_FONT.deriveFont(14f));
            empty.setForeground(HomePageStyle.PROFILE_MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            cards.add(Box.createVerticalStrut(8));
            cards.add(empty);
        }
        for (int i = 0; i < section.size(); i++) {
            if (i > 0) {
                cards.add(Box.createVerticalStrut(10));
            }
            cards.add(questCard(section.get(i), fill, textColour));
        }
    }

    private static JPanel questCard(DashboardState.QuestCard card, Color fill, Color textColour) {
        JPanel panel = roundedPanel(fill, CARD_WIDTH, 70);
        Font nameFont = HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 15f);
        JLabel name = leftLabel(fit(card.getName(), nameFont, CARD_WIDTH - 40), nameFont);
        name.setForeground(textColour);
        name.setToolTipText(card.getName());
        name.setBounds(18, 12, CARD_WIDTH - 36, 22);
        panel.add(name);
        JLabel detail = leftLabel(card.getDetail(), HomePageStyle.UI_FONT.deriveFont(13f));
        detail.setForeground(HomePageStyle.PROFILE_MUTED);
        detail.setBounds(18, 36, CARD_WIDTH - 36, 20);
        panel.add(detail);
        return panel;
    }

    private static JPanel caption(String text) {
        JPanel row = new JPanel(null);
        row.setOpaque(false);
        fixSize(row, CARD_WIDTH, 30);
        JLabel label = leftLabel(text, HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 17f));
        label.setBounds(4, 4, CARD_WIDTH - 8, 24);
        row.add(label);
        return row;
    }

    private static JPanel roundedPanel(Color fill, int width, int height) {
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics graphics) {
                HomePageStyle.paintRounded(graphics, fill, getWidth(), getHeight(), 36);
            }
        };
        panel.setOpaque(false);
        fixSize(panel, width, height);
        return panel;
    }

    private static void fixSize(JPanel panel, int width, int height) {
        Dimension size = new Dimension(width, height);
        panel.setMinimumSize(size);
        panel.setPreferredSize(size);
        panel.setMaximumSize(size);
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private static JLabel leftLabel(String text, Font font) {
        JLabel label = HomePageStyle.label(text, font);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    /** Shortens text with "…" so long quest names aren't cut off mid-letter. */
    private static String fit(String text, Font font, int width) {
        FontMetrics metrics = new JLabel().getFontMetrics(font);
        if (metrics.stringWidth(text) <= width) {
            return text;
        }
        String shortened = text;
        while (!shortened.isEmpty() && metrics.stringWidth(shortened + "…") > width) {
            shortened = shortened.substring(0, shortened.length() - 1);
        }
        return shortened.stripTrailing() + "…";
    }

    private static JScrollPane scrollingList(JPanel content) {
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(HomePageStyle.PAPER);
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setUI(new BasicScrollPaneUI());
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(HomePageStyle.PAPER);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scrollPane;
    }
}
