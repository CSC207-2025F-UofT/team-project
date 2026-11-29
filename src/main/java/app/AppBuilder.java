package app;

import data_access.DefaultUserLocationDataAccess;
import data_access.FileQuestLocationDataAccess;
import data_access.InMemoryUserQuestDataAccessObject;
import data_access.JournalEntryStorage;
import data_access.LanguageToolJournalSpellingGateway;
import data_access.RecommendQuestDataAccess;
import data_access.SideQuestDataAccessObject;
import entity.SearchArea;
import entity.UserQuest;
import interface_adapter.ViewManagerModel;
import interface_adapter.accept_quest.AcceptQuestController;
import interface_adapter.accept_quest.AcceptQuestPresenter;
import interface_adapter.accept_quest.AcceptQuestViewModel;
import interface_adapter.add_side_quest.AddSideQuestController;
import interface_adapter.add_side_quest.AddSideQuestPresenter;
import interface_adapter.add_side_quest.AddSideQuestViewModel;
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
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.*;

import use_case.accept_quest.AcceptQuestInteractor;
import use_case.add_side_quest.AddSideQuestInteractor;
import use_case.find_nearby_quests.FindNearbyQuestsInteractor;
import use_case.find_nearby_quests.QuestLocationDataAccessInterface;
import use_case.journal.JournalEntryInteractor;
import use_case.recommend.RecommendInteractor;
import view.MapView;
import view.add_side_quest.AddSideQuestView;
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
    private static final String SIDE_QUEST_CSV = "src/main/resources/database/add-side-quest.csv";
    // Placeholder until login is wired: then the controllers ask the login state instead.
    private static final String GUEST_USERNAME = "guest";
    // Same size and place as the back arrow in the Journal's header (JournalStyle.addPageHeader).
    private static final int BACK_ICON_SIZE = 32;
    private static final int BACK_BUTTON_SIZE = 36;
    private static final int BACK_BUTTON_X = 17;
    private static final int BACK_BUTTON_Y = 22;

    // Add Side Quest, the Map, and the Journal share the same quest catalog.
    private final SideQuestDataAccessObject sideQuestDataAccess = new SideQuestDataAccessObject(SIDE_QUEST_CSV);
    private final QuestLocationDataAccessInterface questDataAccess =
            new FileQuestLocationDataAccess(sideQuestDataAccess);
    // Users' quest progress (Daniel's storage), shared by every page that starts quests.
    private final InMemoryUserQuestDataAccessObject userQuestDataAccess =
            new InMemoryUserQuestDataAccessObject();
    private boolean journalEnabled;
    private boolean homePageEnabled;

    private AddSideQuestView addSideQuestView;
    private MapView mapView;
    private FindNearbyQuestsController findNearbyQuestsController;

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private RecommendViewModel recommendViewModel;
    private RecommendController recommendController;
    private RecommendQuestDataAccess recommendDataAccess;

    /**
     * Adds the Add Side Quest page (Use Case 6) and wires its use case to the CSV storage.
     * The tag suggestions get reloaded after every save so a brand new tag shows up straight away.
     *
     * @return this builder
     */
    public AppBuilder addAddSideQuestUseCase() {
        AddSideQuestViewModel viewModel = new AddSideQuestViewModel();
        AddSideQuestPresenter presenter = new AddSideQuestPresenter(viewModel);
        AddSideQuestInteractor interactor = new AddSideQuestInteractor(sideQuestDataAccess, presenter);
        AddSideQuestController controller = new AddSideQuestController(interactor);

        addSideQuestView = new AddSideQuestView(viewModel, controller);
        addSideQuestView.setSuggestedTags(sideQuestDataAccess.getAllTags());
        addSideQuestView.setOnQuestAdded(questId ->
                addSideQuestView.setSuggestedTags(sideQuestDataAccess.getAllTags()));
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

        // "Start Quest" on the preview card runs Accept Quest, a separate use case
        // with its own presenter and view model for this page.
        AcceptQuestViewModel acceptQuestViewModel = new AcceptQuestViewModel();
        AcceptQuestInteractor acceptQuestInteractor = new AcceptQuestInteractor(
                userQuestDataAccess, sideQuestDataAccess::getQuestById,
                new AcceptQuestPresenter(acceptQuestViewModel), Clock.systemDefaultZone());
        AcceptQuestController acceptQuestController =
                new AcceptQuestController(acceptQuestInteractor, () -> GUEST_USERNAME);

        mapView = new MapView(viewModel, findNearbyQuestsController,
                acceptQuestViewModel, acceptQuestController);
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
        return new JournalPanel(sideQuestDataAccess::getAllQuests, quest -> {
            UserQuest progress = userQuestDataAccess.getUserQuest(GUEST_USERNAME, quest.getId());
            return progress == null ? quest.getProgressLevel() : progress.getStatus().name().replace('_', ' ');
        }, new JournalEntryController(interactor), goBack);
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
            journal.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentShown(ComponentEvent event) {
                    journal.showJournal();
                }
            });
            pages.add(journal, Tab.JOURNAL.name());
        } else {
            pages.add(unavailablePage("Journal", showHome), Tab.JOURNAL.name());
        }
        pages.add(mapView == null ? unavailablePage("Map", showHome) : pageWithBackArrow(mapView, showHome),
                Tab.MAP.name());
        pages.add(unavailablePage("History", showHome), Tab.HISTORY.name());
        pages.add(addSideQuestView == null ? unavailablePage("Add Side Quest", showHome)
                : pageWithBackArrow(addSideQuestView, showHome), Tab.ADD_SIDE_QUEST.name());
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

    /**
     * Puts the Journal's round back arrow in the top-left corner of a page, where every
     * page leaves room for it next to its title. Going back to Home is the app's
     * navigation, so it is added here and the page's own view does not need to know
     * about Home.
     */
    private static JComponent pageWithBackArrow(JComponent content, Runnable showHome) {
        JButton backButton = JournalStyle.iconButton("Back",
                JournalStyle.loadScaledIcon("back", BACK_ICON_SIZE, BACK_ICON_SIZE), showHome);
        backButton.setBounds(BACK_BUTTON_X, BACK_BUTTON_Y, BACK_BUTTON_SIZE, BACK_BUTTON_SIZE);

        // A layered pane draws the arrow on top of the page, which fills the whole area.
        JLayeredPane page = new JLayeredPane() {
            @Override
            public void doLayout() {
                content.setBounds(0, 0, getWidth(), getHeight());
            }
        };
        page.setPreferredSize(content.getPreferredSize());
        page.add(content, JLayeredPane.DEFAULT_LAYER);
        page.add(backButton, JLayeredPane.PALETTE_LAYER);
        return page;
    }

    private static JComponent unavailablePage(String feature, Runnable showHome) {
        JLabel message = JournalStyle.label(feature + " is unavailable",
                JournalStyle.UI_FONT.deriveFont(16f));
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(JournalStyle.PAPER);
        page.add(message, BorderLayout.CENTER);
        return pageWithBackArrow(page, showHome);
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