package app;

import interface_adapter.view_shortlist.ViewShortlistController;
import interface_adapter.view_shortlist.ViewShortlistPresenter;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.util.Objects;
import java.util.concurrent.Executor;
import javax.swing.JTabbedPane;
import use_case.add_to_shortlist.AddToShortlistDataAccessInterface;
import use_case.profile.ProfileRepository;
import use_case.view_shortlist.ViewShortlistInteractor;
import view.LinkOpener;
import view.ShortlistView;

/** Assembles the View Shortlist use case and its Swing tab. */
public final class ShortlistTabApplication {

  private ShortlistTabApplication() {}

  /**
   * Adds a functioning Shortlist tab to the application.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the existing profile repository
   * @param shortlist the shared shortlist repository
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

    Objects.requireNonNull(tabs);
    Objects.requireNonNull(profiles);
    Objects.requireNonNull(shortlist);
    Objects.requireNonNull(worker);
    Objects.requireNonNull(ui);
    Objects.requireNonNull(links);

    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

    ViewShortlistPresenter presenter =
        new ViewShortlistPresenter(viewModel, ui);

    ViewShortlistInteractor interactor =
        new ViewShortlistInteractor(shortlist::getSavedPostings, presenter);

    ViewShortlistController controller =
        new ViewShortlistController(interactor);

    ViewShortlistAction action =
        new ViewShortlistAction(
            profiles, controller, presenter, viewModel, worker, ui);

    ShortlistView view =
        new ShortlistView(viewModel, links, action);

    tabs.addTab("Shortlist", view);

    tabs.addChangeListener(
        event -> {
          if (tabs.getSelectedComponent() == view) {
            action.run();
          }
        });
  }
}