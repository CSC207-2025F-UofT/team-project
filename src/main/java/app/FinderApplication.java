package app;

import interface_adapter.add_to_shortlist.SearchResultPostingLookup;
import interface_adapter.add_to_shortlist.SearchResultPostingOutputDecorator;
import interface_adapter.search_jobs.SearchJobsController;
import interface_adapter.search_jobs.SearchJobsPresenter;
import interface_adapter.search_jobs.SearchJobsViewModel;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import use_case.port.CompanyBoardSource;
import use_case.port.JobSource;
import use_case.port.PagedJobSearchSource;
import use_case.search_jobs.SearchJobsInteractor;
import view.FinderView;
import view.LinkOpener;

/** Composition root for UC4; concrete dependencies are chosen only in this outer layer. */
public final class FinderApplication {
  private FinderApplication() {}

  /** Assembles the company-board and Jooble tabs with independent search state. */
  public static JTabbedPane createLiveView(
      JobSource boards,
      Optional<PagedJobSearchSource> jooble,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel) {
    return createLiveView(
        boards,
        jooble,
        worker,
        ui,
        links,
        sourceLabel,
        new SearchResultPostingLookup(),
        new SearchResultPostingLookup());
  }

  /** Assembles both panels with their own posting lookups, without shortlist actions. */
  public static JTabbedPane createLiveView(
      JobSource boards,
      Optional<PagedJobSearchSource> jooble,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      SearchResultPostingLookup boardsLookup,
      SearchResultPostingLookup joobleLookup) {
    return createLiveView(
        boards, jooble, worker, ui, links, sourceLabel, boardsLookup, joobleLookup, null, null);
  }

  /** Assembles both panels with optional shortlist actions provided by the caller. */
  public static JTabbedPane createLiveView(
      JobSource boards,
      Optional<PagedJobSearchSource> jooble,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      SearchResultPostingLookup boardsLookup,
      SearchResultPostingLookup joobleLookup,
      Consumer<String> saveFromBoards,
      Consumer<String> saveFromJooble) {
    JTabbedPane tabs = new JTabbedPane();
    FinderView directory =
        createView(boards, worker, ui, links, sourceLabel, boardsLookup, saveFromBoards);
    JComponent canada = joobleView(jooble, worker, ui, links, joobleLookup, saveFromJooble);
    tabs.addTab("Company boards", directory);
    tabs.addTab("Jooble Canada", canada);
    directory.connectJooble(
        canada instanceof FinderView ? (FinderView) canada : null,
        () -> tabs.setSelectedComponent(canada));
    if (jooble.isPresent()) {
      tabs.setSelectedComponent(canada);
    }
    return tabs;
  }

  private static JComponent joobleView(
      Optional<PagedJobSearchSource> source,
      Executor worker,
      Executor ui,
      LinkOpener links,
      SearchResultPostingLookup lookup,
      Consumer<String> onSaveToShortlist) {
    if (source.isEmpty()) {
      return new JLabel(
          "<html>To search Jooble Canada, set JOOBLE_API_KEY"
              + "<br>in your run configuration and restart Finder.</html>",
          SwingConstants.CENTER);
    }
    SearchJobsViewModel model = new SearchJobsViewModel();
    SearchJobsPresenter presenter = new SearchJobsPresenter(model, ui);
    SearchJobsController controller =
        new SearchJobsController(
            new SearchJobsInteractor(
                source.get(), new SearchResultPostingOutputDecorator(lookup, presenter)),
            model,
            worker,
            ui);
    return new FinderView(
        controller,
        model,
        links,
        "Search internships listed by Jooble",
        FinderView.Source.JOOBLE,
        Map.of(),
        onSaveToShortlist);
  }

  /** Assembles one board-search panel using its own lookup. */
  public static FinderView createView(
      JobSource source, Executor worker, Executor ui, LinkOpener links, String sourceLabel) {
    return createView(
        source, worker, ui, links, sourceLabel, new SearchResultPostingLookup());
  }

  /** Creates a Finder panel with access to its original search-result postings. */
  public static FinderView createView(
      JobSource source,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      SearchResultPostingLookup lookup) {
    return createView(source, worker, ui, links, sourceLabel, lookup, null);
  }

  /** Creates a Finder panel with an optional action for saving a selected posting. */
  public static FinderView createView(
      JobSource source,
      Executor worker,
      Executor ui,
      LinkOpener links,
      String sourceLabel,
      SearchResultPostingLookup lookup,
      Consumer<String> onSaveToShortlist) {
    SearchJobsViewModel model = new SearchJobsViewModel();
    SearchJobsPresenter presenter = new SearchJobsPresenter(model, ui);
    SearchJobsInteractor interactor =
        new SearchJobsInteractor(
            source, new SearchResultPostingOutputDecorator(lookup, presenter));
    SearchJobsController controller = new SearchJobsController(interactor, model, worker, ui);
    Map<String, String> names =
        source instanceof CompanyBoardSource
            ? ((CompanyBoardSource) source).getCompanies()
            : Map.of();
    return new FinderView(
        controller,
        model,
        links,
        sourceLabel,
        FinderView.Source.BOARDS,
        names,
        onSaveToShortlist);
  }
}
