package view.homepage;


import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Standalone preview with sample data and a placeholder page for each navigation bar tab. */
public final class HomePagePreview {
    private final CardLayout screenLayout = new CardLayout();
    private final JPanel screenContainer = new JPanel(screenLayout);
    private final JPanel window = new JPanel(new BorderLayout());
    private final HomePageView homePageView = new HomePageView(() -> screenLayout.show(screenContainer, "home"));

    private HomePagePreview() {
        screenContainer.add(createHomePanel(), "home");
        screenContainer.add(homePageView, NavigationBar.Tab.HOME.name());
        for (NavigationBar.Tab tab : NavigationBar.Tab.values()) {
            if (tab != NavigationBar.Tab.HOME) {
                screenContainer.add(createPlaceholderPage(tab), tab.name());
            }
        }
        homePageView.showUserProfile("Username", 1, 40, 120);
        showSampleCurrentQuests();
        homePageView.showRecommendedQuests(Arrays.asList(
                new HomePageView.RecommendedQuest("Try out a new cafe", () -> { }, null),
                new HomePageView.RecommendedQuest("Browse a bookshop", () -> { }, null),
                new HomePageView.RecommendedQuest("Take a sunset walk", () -> { }, null),
                new HomePageView.RecommendedQuest("Find a new trail", () -> { }, null),
                new HomePageView.RecommendedQuest("Finish a library book", () -> { }, null),
                new HomePageView.RecommendedQuest("Visit the night market", () -> { }, null)));
        screenLayout.show(screenContainer, NavigationBar.Tab.HOME.name());

        window.add(screenContainer, BorderLayout.CENTER);
        window.add(new NavigationBar(tab -> screenLayout.show(screenContainer, tab.name())), BorderLayout.SOUTH);
    }

    private JPanel createHomePanel() {
        final JPanel homePanel = new JPanel(new GridBagLayout());
        homePanel.setBackground(HomePageStyle.PAPER);
        final GridBagConstraints buttonLayout = new GridBagConstraints();
        buttonLayout.ipadx = 50;
        buttonLayout.ipady = 12;
        homePanel.add(HomePageStyle.roundedButton("Journal", HomePageStyle.PHOTO_BUTTON,
                () -> screenLayout.show(screenContainer, NavigationBar.Tab.HOME.name())), buttonLayout);
        return homePanel;
    }

    private static JPanel createPlaceholderPage(NavigationBar.Tab tab) {
        final JPanel placeholderPage = new JPanel(new GridBagLayout());
        placeholderPage.setBackground(HomePageStyle.PAPER);
        placeholderPage.add(HomePageStyle.label(tab.name() + " page goes here", HomePageStyle.UI_FONT.deriveFont(16f)));
        return placeholderPage;
    }

    private void showSampleCurrentQuests() {
        List<String> questNames = Arrays.asList("Visit a new café", "Browse a local bookshop", "Take a sunset walk",
                "Try a new recipe", "Explore a neighbourhood park", "Visit a farmers market",
                "Try a new workout", "Sketch a street scene");
        homePageView.showCurrentQuests(questNames.stream()
                .map(questName -> new HomePageView.QuestRow(questName, () -> { }))
                .collect(Collectors.toList()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final HomePagePreview preview = new HomePagePreview();
            final JFrame frame = new JFrame("Linked Out · Home Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            preview.window.setPreferredSize(new Dimension(HomePageStyle.WIDTH, HomePageStyle.HEIGHT));
            frame.setContentPane(preview.window);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
