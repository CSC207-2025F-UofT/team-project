package app;

import data_access.AvailableQuests;
import data_access.DefaultUserLocationDataAccess;
import data_access.FileQuestLocationDataAccess;
import data_access.FileUserDataAccessObject;
import data_access.FileUserQuestDataAccessObject;
import data_access.JournalEntryStorage;
import data_access.LanguageToolJournalSpellingGateway;
import data_access.RecommendQuestDataAccess;
import data_access.SideQuestDataAccessObject;
import entity.QuestStatus;
import entity.SearchArea;
import entity.User;
import entity.UserQuest;
import interface_adapter.ViewManagerModel;
import interface_adapter.accept_quest.AcceptQuestController;
import interface_adapter.accept_quest.AcceptQuestPresenter;
import interface_adapter.accept_quest.AcceptQuestViewModel;
import interface_adapter.add_side_quest.AddSideQuestController;
import interface_adapter.add_side_quest.AddSideQuestPresenter;
import interface_adapter.add_side_quest.AddSideQuestViewModel;
import interface_adapter.cancel_quest.CancelQuestController;
import interface_adapter.cancel_quest.CancelQuestPresenter;
import interface_adapter.complete_quest.CompleteQuestController;
import interface_adapter.complete_quest.CompleteQuestPresenter;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.find_nearby_quests.FindNearbyQuestsController;
import interface_adapter.find_nearby_quests.FindNearbyQuestsPresenter;
import interface_adapter.find_nearby_quests.FindNearbyQuestsViewModel;
import interface_adapter.journal.JournalEntryController;
import interface_adapter.log_in.LoginController;
import interface_adapter.log_in.LoginPresenter;
import interface_adapter.log_in.LoginViewModel;
import interface_adapter.recommend.*;
import interface_adapter.set_profile_picture.SetProfilePictureController;
import interface_adapter.set_profile_picture.SetProfilePicturePresenter;
import interface_adapter.set_profile_picture.SetProfilePictureViewModel;
import interface_adapter.sign_up.SignUpController;
import interface_adapter.sign_up.SignUpPresenter;
import interface_adapter.sign_up.SignUpViewModel;
import interface_adapter.view_dashboard.ViewDashboardController;
import interface_adapter.view_dashboard.ViewDashboardPresenter;
import interface_adapter.view_profile.ViewProfileController;
import interface_adapter.view_profile.ViewProfilePresenter;
import interface_adapter.view_profile.ViewProfileViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.HierarchyEvent;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.accept_quest.AcceptQuestInteractor;
import use_case.add_side_quest.AddSideQuestInteractor;
import use_case.cancel_quest.CancelQuestInteractor;
import use_case.complete_quest.CompleteQuestInteractor;
import use_case.complete_quest.CompleteQuestUserDataAccessInterface;
import use_case.find_nearby_quests.FindNearbyQuestsInteractor;
import use_case.find_nearby_quests.QuestLocationDataAccessInterface;
import use_case.journal.JournalEntryInteractor;
import use_case.log_in.LoginInteractor;
import use_case.recommend.RecommendInteractor;
import use_case.set_profile_picture.SetProfilePictureInteractor;
import use_case.sign_up.SignupInteractor;
import use_case.view_dashboard.ViewDashboardInteractor;
import use_case.view_profile.ViewProfileInteractor;
import view.MapView;
import view.add_side_quest.AddSideQuestView;
import view.dashboard.HomeCurrentQuestsBinder;
import view.dashboard.QuestHistoryView;
import view.homepage.HomePageView;
import view.homepage.NavigationBar;
import view.homepage.NavigationBar.Tab;
import view.homepage.ProfileCardBinder;
import view.homepage.RecommendedCarouselBinder;
import view.journal.JournalPanel;
import view.journal.JournalStyle;
import view.questionnaire.QuestionnaireView;
import view.recommendation.RecommendationView;
import view.setup.LoginPageView;
import view.setup.SignUpPageView;

/**
 * Creates every object the app needs and connects them. Each teammate's use case
 * gets its own add... method so they can be wired in one place.
 */
public class AppBuilder {
  private static final String SIDE_QUEST_CSV = "src/main/resources/database/add-side-quest.csv";
  private static final String USERS_CSV = "src/main/resources/database/users.csv";
  //The page name for everything shown after logging in (Home and the other tabs).
  private static final String LOGGED_IN_VIEW = "logged in";
  private static final String GUEST_USERNAME = "guest";
  // Same size and place as the back arrow in the Journal's header (JournalStyle.addPageHeader).
  private static final int BACK_ICON_SIZE = 32;
  private static final int BACK_BUTTON_SIZE = 36;
  private static final int BACK_BUTTON_X = 17;
  private static final int BACK_BUTTON_Y = 22;

  // Add Side Quest, the Map, and the Journal share the same quest catalog.
  private final SideQuestDataAccessObject sideQuestDataAccess =
      new SideQuestDataAccessObject(SIDE_QUEST_CSV);
  private final QuestLocationDataAccessInterface questDataAccess =
      new FileQuestLocationDataAccess(sideQuestDataAccess);
  // Users' quest progress (Daniel's storage), shared by every page that starts,
  // completes or cancels quests. Saved in ~/.linkedout so it survives restarts.
  private static final Path LINKEDOUT_FOLDER =
      Path.of(System.getProperty("user.home"), ".linkedout");
  private final FileUserQuestDataAccessObject userQuestDataAccess =
      new FileUserQuestDataAccessObject(LINKEDOUT_FOLDER.resolve("user-quests.csv"));
  private boolean dashboardEnabled;
  private DashboardViewModel dashboardViewModel;
  private ViewDashboardController viewDashboardController;
  private CompleteQuestController completeQuestController;
  private CancelQuestController cancelQuestController;
  private AcceptQuestViewModel homeAcceptQuestViewModel;
  private AcceptQuestController homeAcceptQuestController;
  private boolean journalEnabled;
  private boolean homePageEnabled;

  private AddSideQuestView addSideQuestView;
  private MapView mapView;
  private FindNearbyQuestsController findNearbyQuestsController;

  private final ViewManagerModel viewManagerModel = new ViewManagerModel();
  private final ViewManagerModel accountViewManagerModel = new ViewManagerModel();
  private FileUserDataAccessObject userDataAccess;
  private LoginPageView loginPageView;
  private SignUpPageView signUpPageView;
  private RecommendViewModel recommendViewModel;
  private RecommendController recommendController;
  private RecommendQuestDataAccess recommendDataAccess;
    private final Map<String, QuestSummary> startedRecommendations = new LinkedHashMap<>();
    private List<QuestSummary> originalRanking = List.of();
    private List<QuestSummary> lastPublished = List.of();

  /**
   * Adds the Add Side Quest page (Use Case 6) and wires its use case to the CSV storage.
     * The tag suggestions get reloaded after every save so a brand-new tag shows up straight away.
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
        new AcceptQuestController(acceptQuestInteractor, this::currentUsername);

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
    // Hearts show the logged-in user's own stars, not the shared column in the quest CSV.
    recommendDataAccess = new RecommendQuestDataAccess(new AvailableQuests(
        sideQuestDataAccess::getAllQuests, userQuestDataAccess::getUserQuests,
        this::currentUsername));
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

  /**
   * Adds the Setup page (login and sign up). The app then opens on Log In,
   * and the rest of the app only shows up after logging in.
   *
   * @return this builder
   */
  public AppBuilder addAccountPages() {
    userDataAccess = new FileUserDataAccessObject(USERS_CSV);
    LoginViewModel loginViewModel = new LoginViewModel();
    SignUpViewModel signUpViewModel = new SignUpViewModel();

    LoginPresenter loginPresenter =
        new LoginPresenter(loginViewModel, accountViewManagerModel, LOGGED_IN_VIEW);
    loginPageView = new LoginPageView(loginViewModel,
        new LoginController(new LoginInteractor(userDataAccess, loginPresenter)));

    SignUpPresenter signUpPresenter =
        new SignUpPresenter(signUpViewModel, loginViewModel, accountViewManagerModel);
    signUpPageView = new SignUpPageView(signUpViewModel,
        new SignUpController(new SignupInteractor(userDataAccess, signUpPresenter)));

    loginPageView.setOnGoToSignUp(() -> showAccountPage(SignUpViewModel.VIEW_NAME));
    signUpPageView.setOnGoToLogIn(() -> showAccountPage(LoginViewModel.VIEW_NAME));
    return this;
  }

  /** The logged-in user's name, or the guest name if the Login page isn't used. */
  private String currentUsername() {
    if (userDataAccess == null || userDataAccess.getCurrentUsername() == null) {
      return GUEST_USERNAME;
    }
    return userDataAccess.getCurrentUsername();
  }

  private void showAccountPage(String viewName) {
    accountViewManagerModel.setActiveView(viewName);
    accountViewManagerModel.firePropertyChanged();
  }

  /**
   * Set Login and Sign Up page in one window, and switches between them
   * when the user clicks the bottom line.
   */
  private JPanel withAccountPages(JPanel loggedInApp) {
    CardLayout layout = new CardLayout();
    JPanel root = new JPanel(layout);
    root.add(loginPageView, LoginViewModel.VIEW_NAME);
    root.add(signUpPageView, SignUpViewModel.VIEW_NAME);
    root.add(loggedInApp, LOGGED_IN_VIEW);
    accountViewManagerModel.addPropertyChangeListener(
        event -> layout.show(root, accountViewManagerModel.getActiveView()));
    showAccountPage(LoginViewModel.VIEW_NAME);
    return root;
  }

  /**
   * Connects the profile at the top of the homepage to View Profile and allows users to
   * set their profile picture.
   */
  private Runnable connectProfileCard(HomePageView homePage) {
    if (userDataAccess == null) {
      return () -> {};
    }
    ViewProfileViewModel viewProfileViewModel = new ViewProfileViewModel();
    SetProfilePictureViewModel setProfilePictureViewModel = new SetProfilePictureViewModel();

    ViewProfileController viewProfileController = new ViewProfileController(
        new ViewProfileInteractor(userDataAccess, new ViewProfilePresenter(viewProfileViewModel)));
    SetProfilePictureController setProfilePictureController = new SetProfilePictureController(
        new SetProfilePictureInteractor(userDataAccess,
            new SetProfilePicturePresenter(setProfilePictureViewModel)));

    new ProfileCardBinder(homePage, viewProfileViewModel, setProfilePictureViewModel,
        setProfilePictureController);

    accountViewManagerModel.addPropertyChangeListener(event -> {
      if (LOGGED_IN_VIEW.equals(accountViewManagerModel.getActiveView())) {
        viewProfileController.execute();
      }
    });
    return viewProfileController::execute;
  }

  /**
   * Adds Daniel's dashboard use cases: the homepage's current quests become the user's real
   * in-progress quests with working Complete and Cancel buttons (Use Cases 2.2, 2.3, 2.4),
     * "Start Quest" on recommended quests accepts them (2.1), and the
   * History tab lists completed and cancelled quests.
   *
   * @return this builder
   */
  public AppBuilder addDashboardUseCases() {
    dashboardEnabled = true;
    Clock clock = Clock.systemDefaultZone();
    dashboardViewModel = new DashboardViewModel();
    viewDashboardController = new ViewDashboardController(new ViewDashboardInteractor(
        userQuestDataAccess, sideQuestDataAccess::getQuestById,
        new ViewDashboardPresenter(dashboardViewModel)), this::currentUsername);
    completeQuestController = new CompleteQuestController(new CompleteQuestInteractor(
        userQuestDataAccess, sideQuestDataAccess::getQuestById, userDataAccessForExp(),
        new CompleteQuestPresenter(dashboardViewModel), clock), this::currentUsername);
    cancelQuestController = new CancelQuestController(new CancelQuestInteractor(
        userQuestDataAccess, new CancelQuestPresenter(dashboardViewModel), clock),
        this::currentUsername);
    // Like the map, the homepage gets its own Accept Quest presenter and view model.
    homeAcceptQuestViewModel = new AcceptQuestViewModel();
    homeAcceptQuestController = new AcceptQuestController(new AcceptQuestInteractor(
        userQuestDataAccess, sideQuestDataAccess::getQuestById,
        new AcceptQuestPresenter(homeAcceptQuestViewModel), clock), this::currentUsername);
    return this;
  }

  /**
   * Where Complete Quest reads and saves users to award EXP: the account storage for logged-in
   * users, or one in-memory guest user when nobody has logged in.
   */
  private CompleteQuestUserDataAccessInterface userDataAccessForExp() {
    Map<String, User> guests = new HashMap<>();
    return new CompleteQuestUserDataAccessInterface() {
      @Override
      public User getUser(String username) {
        if (userDataAccess != null && userDataAccess.existsByName(username)) {
          return userDataAccess.getUser(username);
        }
        // User needs a password; a guest never logs in, so this one is never checked.
        return guests.computeIfAbsent(username, name -> new User(name, "guest-without-login"));
      }

      @Override
      public void saveUser(User user) {
        if (userDataAccess != null && userDataAccess.existsByName(user.getUsername())) {
          userDataAccess.saveUser(user);
        } else {
          guests.put(user.getUsername(), user);
        }
      }
    };
  }

  /** Enables Home as the startup page. */
  public AppBuilder addHomePage() {
    homePageEnabled = true;
    return this;
  }

  private JournalPanel createJournal(Runnable goBack) {
    Path directory = Path.of(System.getProperty("user.home"), ".linkedout", "journal");
    LanguageToolJournalSpellingGateway spelling = new LanguageToolJournalSpellingGateway();
    return new JournalPanel(sideQuestDataAccess::getAllQuests, quest -> {
      UserQuest progress = userQuestDataAccess.getUserQuest(currentUsername(), quest.getId());
      return progress == null
          ? quest.getProgressLevel() : progress.getStatus().name().replace('_', ' ');
    }, this::journalOwner, owner -> new JournalEntryController(new JournalEntryInteractor(
        new JournalEntryStorage(directory.resolve(owner)), spelling)), goBack);
  }

  private String journalOwner() {
    if (userDataAccess == null) {
      return "guest";
    }
    String username = userDataAccess.getCurrentUsername();
    if (username == null) {
      return null;
    }
    try {
      // Use a fixed-length, filesystem-safe name even for long or case-sensitive usernames.
      byte[] hash = MessageDigest.getInstance("SHA-256")
          .digest(username.getBytes(StandardCharsets.UTF_8));
      return String.format("account-%064x", new BigInteger(1, hash));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 is unavailable.", exception);
    }
  }

  private JPanel buildHomePages() {
    CardLayout layout = new CardLayout();
    JPanel pages = new JPanel(layout);
    JPanel home = new JPanel(new BorderLayout());
    HomePageView homePage = createHomePage();
    Runnable refreshProfile = connectProfileCard(homePage);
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
      refreshWhenShown(journal, journal::showJournal);
      pages.add(journal, Tab.JOURNAL.name());
    } else {
      pages.add(unavailablePage("Journal", showHome), Tab.JOURNAL.name());
    }
    pages.add(mapView == null ? unavailablePage("Map", showHome)
        : pageWithBackArrow(mapView, showHome),
        Tab.MAP.name());
    if (dashboardEnabled) {
      connectDashboard(home, homePage, pages, layout, refreshProfile);
      QuestHistoryView history = new QuestHistoryView(dashboardViewModel);
      refreshWhenShown(history, viewDashboardController::execute);
      pages.add(pageWithBackArrow(history, showHome), Tab.HISTORY.name());
    } else {
      pages.add(unavailablePage("History", showHome), Tab.HISTORY.name());
    }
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
    // "Start Quest" accepts the quest (Use Case 2.1)
    // on both the Home page's carousel and the recommendation page.
    Consumer<QuestSummary> openQuest = dashboardEnabled
        ? quest -> {
          homeAcceptQuestController.execute(quest.getId());
          removeIfStarted(quest);
        }
        : quest -> JOptionPane.showMessageDialog(pages,
            "Starting \"" + quest.getName() + "\" needs the dashboard use cases.",
            "Start quest", JOptionPane.INFORMATION_MESSAGE);
    pages.add(new RecommendationView(recommendViewModel, showHome, showQuestionnaire,
        openQuest), RecommendViewModel.RECOMMENDATION_VIEW);

    // The Home page's "Recommended for you" row follows the same results (or asks for the
    // questionnaire while there are none).
    new RecommendedCarouselBinder(homePage, recommendViewModel, openQuest);
    if (dashboardEnabled) {
      // A cancel (or any other dashboard change) re-checks which started quests are cancelled again.
      dashboardViewModel.addPropertyChangeListener(event -> restoreCancelledRecommendations());
    }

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

  /** Drops the quest from the recommendations once it is in progress, so its card disappears. */
  private void removeIfStarted(QuestSummary quest) {
    UserQuest progress = userQuestDataAccess.getUserQuest(currentUsername(), quest.getId());
    if (progress == null || progress.getStatus() == QuestStatus.CANCELLED) {
      return;
    }
    RecommendState state = recommendViewModel.getState();
    List<QuestSummary> current = state.getQuestSummaries();
    if (current != lastPublished) {
      // These are fresh questionnaire results, so start tracking from them.
      originalRanking = new ArrayList<>(current);
      startedRecommendations.clear();
    }
    startedRecommendations.put(quest.getId(), quest);
    List<QuestSummary> remaining = new ArrayList<>(current);
    remaining.removeIf(summary -> summary.getId().equals(quest.getId()));
    publishRecommendations(remaining);
  }

  /** Puts cancelled quests back into the recommendations at their original rank. */
  private void restoreCancelledRecommendations() {
    RecommendState state = recommendViewModel.getState();
    List<QuestSummary> current = state.getQuestSummaries();
    if (current != lastPublished) {
      // A new questionnaire run already includes cancelled quests, so there is nothing to restore.
      startedRecommendations.clear();
      return;
    }
    Set<String> visible = new HashSet<>();
    for (QuestSummary summary : current) {
      visible.add(summary.getId());
    }
    boolean restoredAny = false;
    for (Iterator<QuestSummary> it = startedRecommendations.values().iterator(); it.hasNext();) {
      QuestSummary summary = it.next();
      UserQuest progress = userQuestDataAccess.getUserQuest(currentUsername(), summary.getId());
      if (progress != null && progress.getStatus() == QuestStatus.CANCELLED) {
        visible.add(summary.getId());
        it.remove();
        restoredAny = true;
      }
    }
    if (!restoredAny) {
      return;
    }
    List<QuestSummary> rebuilt = new ArrayList<>();
    for (QuestSummary summary : originalRanking) {
      if (visible.contains(summary.getId())) {
        rebuilt.add(summary);
      }
    }
    publishRecommendations(rebuilt);
  }

  private void publishRecommendations(List<QuestSummary> summaries) {
    RecommendState state = recommendViewModel.getState();
    state.setQuestSummaries(summaries);
    lastPublished = state.getQuestSummaries();
    recommendViewModel.firePropertyChanged();
  }

  private static HomePageView createHomePage() {
    HomePageView home = new HomePageView();
    home.showUserProfile("Username", 1, 40, 120);
    home.showCurrentQuests(List.of(
        "Visit a new café", "Browse a local bookshop", "Take a sunset walk", "Try a new recipe",
        "Explore a neighbourhood park", "Visit a farmers market", "Try a new workout",
        "Sketch a street scene")
        .stream().map(name -> new HomePageView.QuestRow(name, () -> {}, () -> {}))
        .collect(Collectors.toList()));
    home.showRecommendedQuests(List.of(
        "Try out a new cafe", "Browse a bookshop", "Take a sunset walk",
        "Find a new trail", "Finish a library book", "Visit the night market")
        .stream().map(name -> new HomePageView.RecommendedQuest(name, () -> {}))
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

  /**
   * Fills the Home page's current quests with the user's real quests, with working Complete and
   * Cancel buttons, and reports "Start Quest" results. The list reloads every time Home is shown,
   * so quests started on the map show up straight away.
   */
  private void connectDashboard(JComponent home, HomePageView homePage, JPanel pages,
      CardLayout layout, Runnable refreshProfile) {
    HomeCurrentQuestsBinder currentQuests = new HomeCurrentQuestsBinder(homePage,
        dashboardViewModel, viewDashboardController, completeQuestController,
        cancelQuestController);
    currentQuests.setOnQuestCompleted(refreshProfile);
    if (journalEnabled) {
      // After completing a quest, "Yes" to journaling opens the Journal tab.
      currentQuests.setOpenJournalAction(questId -> layout.show(pages, Tab.JOURNAL.name()));
    }
    homeAcceptQuestViewModel.addPropertyChangeListener(event -> {
      boolean failed = homeAcceptQuestViewModel.isError();
      JOptionPane.showMessageDialog(pages, homeAcceptQuestViewModel.getMessage(),
          failed ? "Couldn't start quest" : "Quest started",
          failed ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
      currentQuests.refresh();
    });
    refreshWhenShown(home, currentQuests::refresh);
    currentQuests.refresh();
  }

  /** Runs refresh every time the page appears on screen, e.g. when its tab is opened. */
  private static void refreshWhenShown(JComponent page, Runnable refresh) {
    page.addHierarchyListener(event -> {
      if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && page.isShowing()) {
        refresh.run();
      }
    });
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
      if (loginPageView != null) {
        pages = withAccountPages(pages);
      }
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
