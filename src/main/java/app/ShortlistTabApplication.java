package app;

import interface_adapter.remove_from_shortlist.RemoveFromShortlistController;
import interface_adapter.remove_from_shortlist.RemoveFromShortlistPresenter;
import interface_adapter.view_shortlist.ViewShortlistController;
import interface_adapter.view_shortlist.ViewShortlistPresenter;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.JTabbedPane;
import use_case.add_to_shortlist.AddToShortlistDataAccessInterface;
import use_case.profile.ProfileRepository;
import use_case.remove_from_shortlist.RemoveFromShortlistDataAccessInterface;
import use_case.remove_from_shortlist.RemoveFromShortlistInteractor;
import use_case.view_shortlist.ViewShortlistInteractor;
import view.LinkOpener;
import view.ShortlistView;

/** Assembles the shortlist use cases and their Swing tab. */
public final class ShortlistTabApplication {

  private ShortlistTabApplication() {}

  /**
   * Adds a View Shortlist tab without removal functionality.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the profile repository
   * @param shortlist the shortlist repository
   * @param worker the background executor
   * @param ui the Swing UI executor
   * @param links the application link opener
   */
  public static void addTab(
      JTabbedPane tabs,
      ProfileRepository profiles,
      AddToShortlistDataAccessInterface shortlist,
      Executor worker,
      Executor ui,
      LinkOpener links) {

    addTabInternal(
        tabs,
        profiles,
        shortlist,
        worker,
        ui,
        links,
        viewModel -> null,
        null);
  }

  /**
   * Adds a Shortlist tab supporting both viewing and removal.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the profile repository
   * @param shortlist the shortlist repository
   * @param removal the removal data-access interface
   * @param worker the background executor
   * @param ui the Swing UI executor
   * @param links the application link opener
   */
  public static void addTab(
      JTabbedPane tabs,
      ProfileRepository profiles,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal,
      Executor worker,
      Executor ui,
      LinkOpener links) {

    addTab(
        tabs,
        profiles,
        shortlist,
        removal,
        worker,
        ui,
        links,
        null);
  }

  /**
   * Adds a Shortlist tab supporting viewing, removal, and AI tailoring.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the profile repository
   * @param shortlist the shortlist repository
   * @param removal the removal data-access interface
   * @param worker the background executor
   * @param ui the Swing UI executor
   * @param links the application link opener
   * @param onTailor action receiving the selected posting ID and title
   */
  public static void addTab(
      JTabbedPane tabs,
      ProfileRepository profiles,
      AddToShortlistDataAccessInterface shortlist,
      RemoveFromShortlistDataAccessInterface removal,
      Executor worker,
      Executor ui,
      LinkOpener links,
      BiConsumer<String, String> onTailor) {

    Objects.requireNonNull(removal);

    addTabInternal(
        tabs,
        profiles,
        shortlist,
        worker,
        ui,
        links,
        viewModel -> {
          RemoveFromShortlistPresenter removePresenter =
              new RemoveFromShortlistPresenter(viewModel, ui);

          RemoveFromShortlistInteractor removeInteractor =
              new RemoveFromShortlistInteractor(
                  removal, removePresenter);

          RemoveFromShortlistController removeController =
              new RemoveFromShortlistController(removeInteractor);

          return new RemoveFromShortlistAction(
              profiles,
              removeController,
              removePresenter,
              worker,
              ui);
        },
        onTailor);
  }

  private static void addTabInternal(
      JTabbedPane tabs,
      ProfileRepository profiles,
      AddToShortlistDataAccessInterface shortlist,
      Executor worker,
      Executor ui,
      LinkOpener links,
      Function<ViewShortlistViewModel, Consumer<String>> removalFactory,
      BiConsumer<String, String> onTailor) {

    Objects.requireNonNull(tabs);
    Objects.requireNonNull(profiles);
    Objects.requireNonNull(shortlist);
    Objects.requireNonNull(worker);
    Objects.requireNonNull(ui);
    Objects.requireNonNull(links);
    Objects.requireNonNull(removalFactory);

    ViewShortlistViewModel viewModel =
        new ViewShortlistViewModel();

    ViewShortlistPresenter presenter =
        new ViewShortlistPresenter(viewModel, ui);

    ViewShortlistInteractor interactor =
        new ViewShortlistInteractor(
            shortlist::getSavedPostings,
            presenter);

    ViewShortlistController controller =
        new ViewShortlistController(interactor);

    ViewShortlistAction action =
        new ViewShortlistAction(
            profiles,
            controller,
            presenter,
            viewModel,
            worker,
            ui);

    Consumer<String> removeAction =
        removalFactory.apply(viewModel);

    ShortlistView view =
        new ShortlistView(
            viewModel,
            links,
            action,
            removeAction,
            onTailor);

    tabs.addTab("Shortlist", view);

    tabs.addChangeListener(
        event -> {
          if (tabs.getSelectedComponent() == view) {
            action.run();
          }
        });
  }
}