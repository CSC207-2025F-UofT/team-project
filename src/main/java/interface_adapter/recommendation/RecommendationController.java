package interface_adapter.recommendation;

import interface_adapter.UiTasks;
import use_case.recommendation.RecommendationInputBoundary;

/** Distinguishes opening the tab and saving a profile from requesting fresh postings. */
public final class RecommendationController {
  private final RecommendationInputBoundary recommend;
  private final RecommendationViewModel model;
  private final UiTasks tasks;
  private boolean opened;

  /** Schedules matching off the UI thread. */
  public RecommendationController(
      RecommendationInputBoundary recommend, RecommendationViewModel model, UiTasks tasks) {
    this.recommend = recommend;
    this.model = model;
    this.tasks = tasks;
  }

  /** Checks for a newer saved profile without clearing the current selection. */
  public void open() {
    if (!opened) {
      opened = true;
      model.loading();
    }
    run(false);
  }

  /** Avoids downloading the directory before the student first visits Recommendations. */
  public void profileChanged() {
    if (opened) {
      run(false);
    }
  }

  /** Explicitly requests another directory search. */
  public void execute() {
    if (!model.getState().isLoading()) {
      model.preview(model.getState().getRows(), "Refreshing job postings…");
      run(true);
    }
  }

  private void run(boolean refreshPostings) {
    tasks.run(
        () -> recommend.execute(refreshPostings),
        () -> model.failed("Could not get recommendations. Please refresh."));
  }
}
