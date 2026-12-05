package app;

import interface_adapter.UiTasks;
import interface_adapter.add_to_shortlist.AddToShortlistController;
import interface_adapter.add_to_shortlist.AddToShortlistPresenter;
import interface_adapter.add_to_shortlist.AddToShortlistState;
import interface_adapter.add_to_shortlist.AddToShortlistViewModel;
import interface_adapter.add_to_shortlist.RecommendationPostingOutputDecorator;
import interface_adapter.add_to_shortlist.SearchResultPostingLookup;
import interface_adapter.profile.CreateProfileController;
import interface_adapter.profile.CreateProfilePresenter;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.profile.UpdateProfileController;
import interface_adapter.profile.UpdateProfilePresenter;
import interface_adapter.recommendation.RecommendationController;
import interface_adapter.recommendation.RecommendationPresenter;
import interface_adapter.recommendation.RecommendationViewModel;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import use_case.add_to_shortlist.AddToShortlistDataAccessInterface;
import use_case.add_to_shortlist.AddToShortlistInteractor;
import use_case.create_profile.CreateProfileInteractor;
import use_case.port.JobSource;
import use_case.port.PagedJobSearchSource;
import use_case.profile.ProfileRepository;
import use_case.recommendation.KeywordInternshipMatcher;
import use_case.recommendation.RecommendationInteractor;
import use_case.recommendation.RecommendationOutputBoundary;
import use_case.remove_from_shortlist.RemoveFromShortlistDataAccessInterface;
import use_case.update_profile.UpdateProfileInteractor;
import view.LinkOpener;
import view.ProfileView;
import view.RecommendationView;

/** Wires profile, recommendations, Finder and optional shortlist functionality. */
public final class ProfileApplication {

  private ProfileApplication() {}

  /** Builds desktop tabs with a single board or offline Finder. */
  public static JTabbedPane createTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel) {

    JComponent finder =
        FinderApplication.createView(jobs, worker, ui, links, sourceLabel);

    return withFinder(
        finder, jobs, profiles, worker, ui, links, sourceLabel, null);
  }

  /** Builds desktop tabs with an enabled shortlist action for the offline Finder. */
  public static JTabbedPane createTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      AddToShortlistDataAccessInterface shortlist) {

    ShortlistConnections connections =
        new ShortlistConnections(profiles, shortlist, worker, ui);

    JComponent finder =
        FinderApplication.createView(
            jobs,
            worker,
            ui,
            links,
            sourceLabel,
            connections.boardsLookup,
            connections.saveFromBoards);

    JTabbedPane tabs = withFinder(
        finder, jobs, profiles, worker, ui, links, sourceLabel, connections);

    ShortlistTabApplication.addTab(
        tabs, profiles, shortlist, worker, ui, links);

    return tabs;
  }

  /** Builds offline Finder tabs with saving, viewing and removal enabled. */
  public static JTabbedPane createTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal) {

    return createTabs(
        jobs, profiles, worker, ui, links, sourceLabel,
        shortlist, removal, null);
  }

  /** Builds offline Finder tabs with optional AI resume tailoring. */
  public static JTabbedPane createTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal,
      BiConsumer<String, String> onTailor) {

    return createTabs(
        jobs, profiles, worker, ui, links, sourceLabel,
        shortlist, removal, onTailor, worker);
  }

  /** Builds offline Finder tabs with an independent search executor. */
  public static JTabbedPane createTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal,
      BiConsumer<String, String> onTailor,
      Executor searchWorker) {

    ShortlistConnections connections =
        new ShortlistConnections(profiles, shortlist, worker, ui);

    JComponent finder =
        FinderApplication.createView(
            jobs,
            searchWorker,
            ui,
            links,
            sourceLabel,
            connections.boardsLookup,
            connections.saveFromBoards);

    JTabbedPane tabs =
        withFinder(
            finder, jobs, profiles, worker, ui,
            links, sourceLabel, connections);

    ShortlistTabApplication.addTab(
        tabs, profiles, shortlist, removal,
        worker, ui, links, onTailor);

    return tabs;
  }

  /** Builds desktop tabs with both live search sources inside Finder. */
  public static JTabbedPane createLiveTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      Optional<PagedJobSearchSource> jooble) {

    JComponent finder =
        FinderApplication.createLiveView(
            jobs, jooble, worker, ui, links, sourceLabel);

    return withFinder(
        finder, jobs, profiles, worker, ui, links, sourceLabel, null);
  }

  /** Builds live Finder tabs with shortlist actions for both search sources. */
  public static JTabbedPane createLiveTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      Optional<PagedJobSearchSource> jooble,
      AddToShortlistDataAccessInterface shortlist) {

    ShortlistConnections connections =
        new ShortlistConnections(profiles, shortlist, worker, ui);

    JComponent finder =
        FinderApplication.createLiveView(
            jobs,
            jooble,
            worker,
            ui,
            links,
            sourceLabel,
            connections.boardsLookup,
            connections.joobleLookup,
            connections.saveFromBoards,
            connections.saveFromJooble);

    JTabbedPane tabs = withFinder(
        finder, jobs, profiles, worker, ui, links, sourceLabel, connections);

    ShortlistTabApplication.addTab(
        tabs, profiles, shortlist, worker, ui, links);

    return tabs;
  }

  /** Builds live Finder tabs with saving, viewing and removal enabled. */
  public static JTabbedPane createLiveTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      Optional<PagedJobSearchSource> jooble,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal) {

    return createLiveTabs(
        jobs, profiles, worker, ui, links, sourceLabel,
        jooble, shortlist, removal, null);
  }

  /** Builds live Finder tabs with optional AI resume tailoring. */
  public static JTabbedPane createLiveTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      Optional<PagedJobSearchSource> jooble,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal,
      BiConsumer<String, String> onTailor) {

    return createLiveTabs(
        jobs, profiles, worker, ui, links, sourceLabel,
        jooble, shortlist, removal, onTailor, worker);
  }

  /** Builds live Finder tabs with an independent search executor. */
  public static JTabbedPane createLiveTabs(
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      Optional<PagedJobSearchSource> jooble,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal,
      BiConsumer<String, String> onTailor,
      Executor searchWorker) {

    ShortlistConnections connections =
        new ShortlistConnections(profiles, shortlist, worker, ui);

    JComponent finder =
        FinderApplication.createLiveView(
            jobs,
            jooble,
            searchWorker,
            ui,
            links,
            sourceLabel,
            connections.boardsLookup,
            connections.joobleLookup,
            connections.saveFromBoards,
            connections.saveFromJooble);

    JTabbedPane tabs =
        withFinder(
            finder, jobs, profiles, worker, ui,
            links, sourceLabel, connections);

    ShortlistTabApplication.addTab(
        tabs, profiles, shortlist, removal,
        worker, ui, links, onTailor);

    return tabs;
  }

  private static JTabbedPane withFinder(
      JComponent finder,
      JobSource jobs,
      ProfileRepository profiles,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      ShortlistConnections connections) {

    UiTasks tasks = new UiTasks(worker, ui);
    ProfileViewModel profile = new ProfileViewModel();

    CreateProfileController create =
        new CreateProfileController(
            new CreateProfileInteractor(
                profiles, new CreateProfilePresenter(profile, ui)),
            profile,
            tasks);

    UpdateProfileController update =
        new UpdateProfileController(
            new UpdateProfileInteractor(
                profiles, new UpdateProfilePresenter(profile, ui)),
            profile,
            tasks);

    RecommendationViewModel results = new RecommendationViewModel();

    RecommendationOutputBoundary recommendationOutput =
        new RecommendationPresenter(results, ui);

    if (connections != null) {
      recommendationOutput =
          new RecommendationPostingOutputDecorator(
              connections.recommendationLookup, recommendationOutput);
    }

    RecommendationController recommend =
        new RecommendationController(
            new RecommendationInteractor(
                profiles,
                jobs,
                new KeywordInternshipMatcher(),
                recommendationOutput),
            results,
            tasks);

    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("Finder", finder);

    ProfileView profileView =
        new ProfileView(
            create,
            update,
            profile,
            () -> tabs.setSelectedIndex(tabs.indexOfTab("Recommendations")));

    RecommendationView recommendationView =
        new RecommendationView(
            recommend,
            results,
            links,
            sourceLabel,
            () -> tabs.setSelectedComponent(profileView),
            connections == null ? null : connections.saveFromRecommendations);

    tabs.addTab("Profile", profileView);
    tabs.addTab("Recommendations", recommendationView);

    tabs.addChangeListener(
        event -> {
          if (tabs.getSelectedComponent() == recommendationView) {
            recommend.execute();
          }
        });

    update.loadProfile();
    return tabs;
  }

  /** Connects independent Finder panels and Recommendations to one shared shortlist use case. */
  private static final class ShortlistConnections {

    private final SearchResultPostingLookup boardsLookup =
        new SearchResultPostingLookup();

    private final SearchResultPostingLookup joobleLookup =
        new SearchResultPostingLookup();

    private final SearchResultPostingLookup recommendationLookup =
        new SearchResultPostingLookup();

    private final Consumer<String> saveFromBoards;
    private final Consumer<String> saveFromJooble;
    private final Consumer<String> saveFromRecommendations;

    private ShortlistConnections(
        ProfileRepository profiles,
        AddToShortlistDataAccessInterface shortlist,
        Executor worker,
        Executor ui) {

      AddToShortlistViewModel model = new AddToShortlistViewModel();

      AddToShortlistPresenter presenter =
          new AddToShortlistPresenter(model, ui);

      AddToShortlistController controller =
          new AddToShortlistController(
              new AddToShortlistInteractor(shortlist, presenter));

      model.addPropertyChangeListener(
          event -> {
            AddToShortlistState state = model.getState();
            boolean success = !state.getSuccessMessage().isEmpty();
            String message =
                success ? state.getSuccessMessage() : state.getErrorMessage();

            if (!message.isEmpty()) {
              JOptionPane.showMessageDialog(
                  null,
                  message,
                  "Shortlist",
                  success
                      ? JOptionPane.INFORMATION_MESSAGE
                      : JOptionPane.WARNING_MESSAGE);
            }
          });

      saveFromBoards =
          new SaveToShortlistAction(
              boardsLookup, profiles, controller, presenter, worker, ui);

      saveFromJooble =
          new SaveToShortlistAction(
              joobleLookup, profiles, controller, presenter, worker, ui);

      saveFromRecommendations =
          new SaveToShortlistAction(
              recommendationLookup, profiles, controller, presenter, worker, ui);
    }
  }
}