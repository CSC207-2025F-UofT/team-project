package app;

import data_access.DefaultUserLocationDataAccess;
import data_access.InMemorySideQuestDataAccessObject;
import data_access.JournalEntryStorage;
import data_access.LanguageToolJournalSpellingGateway;
import data_access.RecommendQuestDataAccess;
import entity.SearchArea;
import interface_adapter.ViewManagerModel;
import interface_adapter.find_nearby_quests.FindNearbyQuestsController;
import interface_adapter.find_nearby_quests.FindNearbyQuestsPresenter;
import interface_adapter.find_nearby_quests.FindNearbyQuestsViewModel;
import interface_adapter.journal.JournalEntryController;
import interface_adapter.recommend.QuestSummary;
import interface_adapter.recommend.RecommendController;
import interface_adapter.recommend.RecommendPresenter;
import interface_adapter.recommend.RecommendViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import use_case.find_nearby_quests.FindNearbyQuestsInteractor;
import use_case.find_nearby_quests.QuestLocationDataAccessInterface;
import use_case.journal.JournalEntryInteractor;
import use_case.recommend.RecommendInteractor;
import view.MapView;
import view.homepage.HomePageView;
import view.homepage.NavigationBar;
import view.homepage.NavigationBar.Tab;
import view.homepage.RecommendedCarouselBinder;
import view.journal.JournalPanel;
import view.journal.JournalStyle;
import view.questionnaire.QuestionnaireView;
import view.recommendation.RecommendationView;

/**
 * Creates every object the app needs and connects them. Each teammate's use case
 * gets its own add... method so they can be wired in one place.
 */
public class AppBuilder {
    // Sample quests until the CSV storage can load quests. Then switch to:
    // new FileQuestLocationDataAccess(new FileSideQuestDataAccessObject(path))
    private final InMemorySideQuestDataAccessObject sampleQuests =
            InMemorySideQuestDataAccessObject.withSampleQuests();
    private QuestLocationDataAccessInterface questDataAccess = sampleQuests;
    private boolean journalEnabled;
    private boolean homePageEnabled;

    private MapView mapView;
    private FindNearbyQuestsController findNearbyQuestsController;

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private RecommendViewModel recommendViewModel;
    private RecommendController recommendController;
    private RecommendQuestDataAccess recommendDataAccess;

    /**
     * Uses a different source of quests for the map, for example the file-based one.
     *
     * @param dataAccess the quest source
     * @return this builder
     */
    public AppBuilder withQuestDataAccess(QuestLocationDataAccessInterface dataAccess) {
        this.questDataAccess = dataAccess;
        return this;
    }

    /**
     * Adds the Map page (Use Case 4) and wires its use case.
     *
     * @return this builder
     */
    public AppBuilder addFindNearbyQuestsUseCase() {
        FindNearbyQuestsViewModel viewModel =
                new FindNearbyQuestsViewModel(SearchArea.DEFAULT_RADIUS_KM);
        FindNearbyQuestsPresenter presenter = new FindNearbyQuestsPresenter(viewModel);
        FindNearbyQuestsInteractor interactor = new FindNearbyQuestsInteractor(
                questDataAccess, new DefaultUserLocationDataAccess(), presenter);
        findNearbyQuestsController = new FindNearbyQuestsController(interactor);

        mapView = new MapView(viewModel, findNearbyQuestsController);
        // Placeholder until the quest page exists: the quest page's owner replaces this.
        mapView.setOpenQuestAction(questId -> JOptionPane.showMessageDialog(
                mapView, "The quest page for \"" + questId + "\" will open here.",
                "Open quest", JOptionPane.INFORMATION_MESSAGE));
        return this;
    }

    /**
     * Adds the questionnaire and recommendation pages (the Recommend use case) and wires them.
     * Call it before {@link #addHomePage()}, because the Home page's grey arrow opens them.
     *
     * @return this builder
     */
    public AppBuilder addRecommendUseCase() {
        recommendViewModel = new RecommendViewModel();
        // Sample quests for now; switch to the file-based storage together with the map.
        recommendDataAccess = new RecommendQuestDataAccess(sampleQuests::getAllQuests);
        RecommendPresenter presenter = new RecommendPresenter(recommendViewModel, viewManagerModel);
        recommendController = new RecommendController(
                new RecommendInteractor(recommendDataAccess, presenter));
        return this;
    }

    /** Enables the Journal page in the main window. */
    public AppBuilder addJournal() {
        journalEnabled = true;
        return this;
    }

    /** Enables Home as the startup page. */
    public AppBuilder addHomePage() {
        homePageEnabled = true;
        return this;
    }

    private JournalPanel createJournal(Runnable goBack) {
        Path directory = Path.of(System.getProperty("user.home"), ".linkedout", "journal");
        JournalEntryInteractor interactor = new JournalEntryInteractor(
                new JournalEntryStorage(directory), new LanguageToolJournalSpellingGateway());
        return new JournalPanel(sampleQuests::getAllQuests, new JournalEntryController(interactor), goBack);
    }

    private JPanel buildHomePages() {
        CardLayout layout = new CardLayout();
        JPanel pages = new JPanel(layout);
        JPanel home = new JPanel(new BorderLayout());
        HomePageView homePage = createHomePage();
        home.add(homePage, BorderLayout.CENTER);
        NavigationBar navigation = new NavigationBar(tab -> {
            if (tab == Tab.MAP && mapView != null) {
                findNearbyQuestsController.execute(mapView.getSelectedRadiusKm());
            }
            layout.show(pages, tab.name());
        });
        home.add(navigation, BorderLayout.SOUTH);
        pages.add(home, Tab.HOME.name());

        Runnable showHome = () -> {
            navigation.selectHome();
            layout.show(pages, Tab.HOME.name());
        };
        if (recommendController != null) {
            addRecommendPages(pages, layout, homePage, showHome);
        }
        if (journalEnabled) {
            JournalPanel journal = createJournal(showHome);
            journal.showJournal();
            pages.add(journal, Tab.JOURNAL.name());
        } else {
            pages.add(unavailablePage("Journal", showHome), Tab.JOURNAL.name());
        }
        pages.add(mapView == null ? unavailablePage("Map", showHome) : pageWithHomeButton(mapView, showHome),
                Tab.MAP.name());
        pages.add(unavailablePage("History", showHome), Tab.HISTORY.name());
        pages.add(unavailablePage("Add Side Quest", showHome), Tab.ADD_SIDE_QUEST.name());
        return pages;
    }

    /**
     * Adds the questionnaire and recommendation pages, and makes the Home page's grey arrow
     * open the recommendations, or the questionnaire if there are none yet.
     */
    private void addRecommendPages(JPanel pages, CardLayout layout, HomePageView homePage,
                                   Runnable showHome) {
        Runnable showQuestionnaire = () -> layout.show(pages, RecommendViewModel.QUESTIONNAIRE_VIEW);

        pages.add(new QuestionnaireView(recommendController, recommendViewModel,
                recommendDataAccess.getAllTags(), showHome), RecommendViewModel.QUESTIONNAIRE_VIEW);
        // Placeholder until the quest page exists: the quest page's owner replaces this.
        Consumer<QuestSummary> openQuest = quest -> JOptionPane.showMessageDialog(pages,
                "The quest page for \"" + quest.getName() + "\" will open here.",
                "Open quest", JOptionPane.INFORMATION_MESSAGE);
        // Placeholder until starring exists.
        BiConsumer<QuestSummary, Boolean> starQuest = (quest, starred) -> { };
        pages.add(new RecommendationView(recommendViewModel, showHome, showQuestionnaire,
                openQuest, starQuest), RecommendViewModel.RECOMMENDATION_VIEW);

        // The Home page's "Recommended for you" row follows the same results (or asks for the
        // questionnaire while there are none).
        new RecommendedCarouselBinder(homePage, recommendViewModel, openQuest, starQuest);

        // After a successful questionnaire the presenter asks for the recommendation page.
        viewManagerModel.addPropertyChangeListener(
                event -> layout.show(pages, viewManagerModel.getActiveView()));

        // "Completed" means the last questionnaire produced recommendations.
        homePage.setOpenRecommendationsAction(() -> {
            if (recommendViewModel.getState().getQuestSummaries().isEmpty()) {
                showQuestionnaire.run();
            } else {
                layout.show(pages, RecommendViewModel.RECOMMENDATION_VIEW);
            }
        });
    }

    private static HomePageView createHomePage() {
        HomePageView home = new HomePageView();
        home.showUserProfile("Username", 1, 40, 120);
        home.showCurrentQuests(List.of(
                        "Visit a new café", "Browse a local bookshop", "Take a sunset walk", "Try a new recipe",
                        "Explore a neighbourhood park", "Visit a farmers market", "Try a new workout", "Sketch a street scene")
                .stream().map(name -> new HomePageView.QuestRow(name, () -> { }, () -> { }))
                .collect(Collectors.toList()));
        home.showRecommendedQuests(List.of(
                        "Try out a new cafe", "Browse a bookshop", "Take a sunset walk",
                        "Find a new trail", "Finish a library book", "Visit the night market")
                .stream().map(name -> new HomePageView.RecommendedQuest(name, () -> { }, null))
                .collect(Collectors.toList()));
        return home;
    }

    private static JPanel pageWithHomeButton(Component content, Runnable showHome) {
        JPanel page = new JPanel(new BorderLayout());
        page.add(content, BorderLayout.CENTER);
        JButton homeButton = new JButton("Home");
        homeButton.addActionListener(event -> showHome.run());
        page.add(homeButton, BorderLayout.SOUTH);
        return page;
    }

    private static JPanel unavailablePage(String feature, Runnable showHome) {
        return pageWithHomeButton(new JLabel(feature + " is unavailable", SwingConstants.CENTER),
                showHome);
    }

    private JPanel buildPages() {
        CardLayout layout = new CardLayout();
        JPanel pages = new JPanel(layout);
        JournalPanel journal = createJournal(() -> layout.show(pages, "map"));

        JPanel mapPage = new JPanel(new BorderLayout());
        JButton openJournal = new JButton("Journal");
        openJournal.addActionListener(event -> {
            journal.showJournal();
            layout.show(pages, "journal");
        });
        mapPage.add(mapView, BorderLayout.CENTER);
        mapPage.add(openJournal, BorderLayout.SOUTH);
        pages.add(mapPage, "map");
        pages.add(journal, "journal");
        return pages;
    }

    /**
     * Builds the main window, sized like the Journal pages but never taller than
     * the screen. Showing the Map page runs Use Case 4 (its trigger).
     *
     * @return the window, not yet visible
     */
    public JFrame build() {
        JFrame frame = new JFrame("Linked Out");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        if (homePageEnabled || (journalEnabled && mapView != null)) {
            JPanel pages = homePageEnabled ? buildHomePages() : buildPages();
            pages.setPreferredSize(new Dimension(JournalStyle.WIDTH, JournalStyle.HEIGHT));
            frame.setContentPane(pages);
        } else if (mapView != null) {
            mapView.setPreferredSize(new Dimension(JournalStyle.WIDTH, JournalStyle.HEIGHT));
            frame.setContentPane(mapView);
        }
        if (mapView != null && !homePageEnabled) {
            findNearbyQuestsController.execute(mapView.getSelectedRadiusKm());
        }
        frame.setResizable(false);
        frame.pack();

        Rectangle usable =
                GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (frame.getHeight() > usable.height) {
            frame.setSize(frame.getWidth(), usable.height);
        }
        frame.setLocationRelativeTo(null);
        return frame;
    }
}