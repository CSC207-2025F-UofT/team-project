package app;

import data_access.DefaultUserLocationDataAccess;
import data_access.InMemorySideQuestDataAccessObject;
import data_access.FileJournalEntryRepository;
import entity.SearchArea;
import interface_adapter.journal.JournalEntryController;
import interface_adapter.find_nearby_quests.FindNearbyQuestsController;
import interface_adapter.find_nearby_quests.FindNearbyQuestsPresenter;
import interface_adapter.find_nearby_quests.FindNearbyQuestsViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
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
import use_case.journal.JournalEntryRepository;
import view.MapView;
import view.homepage.HomePageView;
import view.homepage.NavigationBar;
import view.homepage.NavigationBar.Tab;
import view.journal.JournalPanel;
import view.journal.JournalStyle;
import view.journal.JournalView;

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

    /** Builds the journal for the supplied account and its quests. */
    public JournalPanel buildJournal(JournalEntryRepository repository, String userId,
                                     Function<JournalView.Tab, List<JournalPanel.Quest>> questsByStatus,
                                     Runnable returnHome) {
        JournalEntryInteractor interactor = new JournalEntryInteractor(repository);
        JournalEntryController controller = new JournalEntryController(userId, interactor, interactor);
        return new JournalPanel(controller, questsByStatus, returnHome);
    }

    private JournalPanel createJournal(Runnable goBack) {
        Path storage = Path.of(System.getProperty("user.home"), ".linkedout", "journal");
        return buildJournal(new FileJournalEntryRepository(storage), "preview",
                JournalPreview::sampleQuests, goBack);
    }

    private JPanel buildHomePages() {
        CardLayout layout = new CardLayout();
        JPanel pages = new JPanel(layout);
        JPanel home = new JPanel(new BorderLayout());
        home.add(createHomePage(), BorderLayout.CENTER);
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
        if (journalEnabled) {
            JournalPanel journal = createJournal(showHome);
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
