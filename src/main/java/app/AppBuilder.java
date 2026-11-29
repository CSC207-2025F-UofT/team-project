package app;

import data_access.DefaultUserLocationDataAccess;
import data_access.InMemorySideQuestDataAccessObject;
import data_access.SideQuestDataAccessObject;
import entity.SearchArea;
import interface_adapter.add_side_quest.AddSideQuestController;
import interface_adapter.add_side_quest.AddSideQuestPresenter;
import interface_adapter.add_side_quest.AddSideQuestViewModel;
import interface_adapter.find_nearby_quests.FindNearbyQuestsController;
import interface_adapter.find_nearby_quests.FindNearbyQuestsPresenter;
import interface_adapter.find_nearby_quests.FindNearbyQuestsViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.add_side_quest.AddSideQuestInteractor;
import use_case.find_nearby_quests.FindNearbyQuestsInteractor;
import use_case.find_nearby_quests.QuestLocationDataAccessInterface;
import view.MapView;
import view.add_side_quest.AddSideQuestView;
import view.homepage.HomePageStyle;
import view.homepage.HomePageView;
import view.homepage.NavigationBar;

/**
 * Creates every object the app needs and connects them. Each teammate's use case
 * gets its own add... method so they can be wired in one place.
 *
 * <p>The window is the home page with the navigation bar along the bottom. Each tab of the bar
 * shows its own page, and tabs whose page isn't built yet show a placeholder.
 */
public class AppBuilder {
    private static final String SIDE_QUEST_CSV = "src/main/resources/database/add-side-quest.csv";

    // Sample quests until the CSV storage can load quests. Then switch to:
    // new FileQuestLocationDataAccess(new FileSideQuestDataAccessObject(path))
    private QuestLocationDataAccessInterface questDataAccess =
            InMemorySideQuestDataAccessObject.withSampleQuests();
    private final SideQuestDataAccessObject sideQuestDataAccess = new SideQuestDataAccessObject(SIDE_QUEST_CSV);

    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final NavigationBar navigationBar = new NavigationBar(this::showPage);

    private HomePageView homePageView;
    private AddSideQuestView addSideQuestView;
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
     * Adds the home page, which is the page the app opens on.
     *
     * @return this builder
     */
    public AppBuilder addHomePage() {
        homePageView = new HomePageView(() -> showPage(NavigationBar.Tab.HOME));
        homePageView.showCurrentQuests(List.of());
        homePageView.showRecommendedQuests(List.of());
        pages.add(homePageView, NavigationBar.Tab.HOME.name());
        return this;
    }

    /**
     * Adds the Add Side Quest page (Use Case 6) and wires its use case to the CSV storage.
     * The back arrow goes to the home page, and the tag suggestions get reloaded after every save
     * so a brand new tag shows up straight away.
     *
     * @return this builder
     */
    public AppBuilder addAddSideQuestUseCase() {
        AddSideQuestViewModel viewModel = new AddSideQuestViewModel();
        AddSideQuestPresenter presenter = new AddSideQuestPresenter(viewModel);
        AddSideQuestInteractor interactor = new AddSideQuestInteractor(sideQuestDataAccess, presenter);
        AddSideQuestController controller = new AddSideQuestController(interactor);

        addSideQuestView = new AddSideQuestView(viewModel, controller, () -> showPage(NavigationBar.Tab.HOME));
        addSideQuestView.setSuggestedTags(sideQuestDataAccess.getAllTags());
        addSideQuestView.setOnQuestAdded(questId ->
                addSideQuestView.setSuggestedTags(sideQuestDataAccess.getAllTags()));
        pages.add(addSideQuestView, NavigationBar.Tab.ADD_SIDE_QUEST.name());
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
        pages.add(mapView, NavigationBar.Tab.MAP.name());
        return this;
    }

    /**
     * Builds the main window: the pages, with the navigation bar along the bottom. It opens on the
     * home page, and is never taller than the screen. Any tab that wasn't added gets a placeholder page.
     *
     * @return the window, not yet visible
     */
    public JFrame build() {
        addPlaceholderIfMissing(NavigationBar.Tab.HOME, homePageView);
        addPlaceholderIfMissing(NavigationBar.Tab.ADD_SIDE_QUEST, addSideQuestView);
        addPlaceholderIfMissing(NavigationBar.Tab.MAP, mapView);
        addPlaceholderIfMissing(NavigationBar.Tab.HISTORY, null);
        addPlaceholderIfMissing(NavigationBar.Tab.CURRENT, null);
        addPlaceholderIfMissing(NavigationBar.Tab.JOUNRAL, null);

        JPanel window = new JPanel(new BorderLayout());
        window.setPreferredSize(new Dimension(HomePageStyle.WIDTH, HomePageStyle.HEIGHT));
        window.add(pages, BorderLayout.CENTER);
        window.add(navigationBar, BorderLayout.SOUTH);
        showPage(NavigationBar.Tab.HOME);

        JFrame frame = new JFrame("Linked Out");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(window);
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

    /**
     * Switches to a tab's page and highlights the tab in the bar. Opening the Map page runs
     * Use Case 4 again (its trigger), so it always shows the latest quests.
     *
     * @param tab the tab to show
     */
    private void showPage(NavigationBar.Tab tab) {
        if (tab == NavigationBar.Tab.MAP && mapView != null) {
            findNearbyQuestsController.execute(mapView.getSelectedRadiusKm());
        }
        pageLayout.show(pages, tab.name());
        navigationBar.select(tab);
    }

    private void addPlaceholderIfMissing(NavigationBar.Tab tab, JPanel page) {
        if (page != null) {
            return;
        }
        JPanel placeholder = new JPanel(new GridBagLayout());
        placeholder.setBackground(HomePageStyle.PAPER);
        placeholder.add(HomePageStyle.label("This page isn't done yet.", HomePageStyle.UI_FONT.deriveFont(16f)));
        pages.add(placeholder, tab.name());
    }
}
