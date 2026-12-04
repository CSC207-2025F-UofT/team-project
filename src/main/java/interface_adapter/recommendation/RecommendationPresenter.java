package interface_adapter.recommendation;

import entity.JobPosting;
import entity.WorkArrangement;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.RecommendationOutputBoundary;
import use_case.recommendation.RecommendationOutputData;

/** Converts matching reasons and source failures into table rows and messages. */
public final class RecommendationPresenter implements RecommendationOutputBoundary {
  private final RecommendationViewModel model;
  private final Executor ui;

  /** Injects the screen and the scheduler on which views observe state changes. */
  public RecommendationPresenter(RecommendationViewModel model, Executor ui) {
    this.model = model;
    this.ui = ui;
  }

  @Override
  public void presentResults(RecommendationOutputData result) {
    presentResults(result, () -> {});
  }

  /** Applies the posting lookup and visible rows together, after formatting on the worker. */
  public void presentResults(RecommendationOutputData result, Runnable beforeDisplay) {
    List<RecommendationRow> rows =
        result.getMatches().stream()
            .map(match -> row(match, result))
            .collect(Collectors.toList());
    if (result.getTotalBoards() > 0) {
      String progress =
          matchCount(rows.size()) + " so far · "
              + boardProgress(result.getCompletedBoards(), result.getTotalBoards());
      publish(beforeDisplay, () -> model.preview(rows, progress));
      return;
    }
    String message =
        rows.isEmpty()
            ? "No matching internships. You can edit your skills or preferences."
            : matchCount(rows.size());
    String warning =
        result.getFailedBoards().isEmpty()
            ? ""
            : "Results are incomplete. Unavailable boards: "
                + String.join(", ", result.getFailedBoards());
    publish(beforeDisplay, () -> model.display(rows, message, warning));
  }

  @Override
  public void presentRefresh(int checked, int total, boolean failed) {
    if (failed) {
      ui.execute(() -> model.display(model.getState().getRows(), "Showing previous results.",
          "Could not refresh job postings. Please try again."));
    } else {
      String progress = total == 0 ? "" : " · " + boardProgress(checked, total);
      ui.execute(() -> model.preview(model.getState().getRows(),
          "Showing previous results while refreshing" + progress));
    }
  }

  @Override
  public void presentError(String message) {
    presentError(message, () -> {});
  }

  /** Clears the lookup only when the corresponding rows disappear. */
  public void presentError(String message, Runnable beforeDisplay) {
    publish(beforeDisplay, () -> model.failed(message));
  }

  private void publish(Runnable beforeDisplay, Runnable display) {
    ui.execute(
        () -> {
          beforeDisplay.run();
          display.run();
        });
  }

  private static String matchCount(int count) {
    return count + (count == 1 ? " matching internship" : " matching internships");
  }

  private static String boardProgress(int checked, int total) {
    return checked + " of " + total + (total == 1 ? " company board" : " company boards")
        + " checked";
  }

  private static RecommendationRow row(InternshipMatch match, RecommendationOutputData result) {
    JobPosting job = match.getPosting();
    WorkArrangement mode = job.getWorkArrangement();
    String arrangement = arrangementLabel(mode);
    if (mode != WorkArrangement.UNKNOWN && result.getPreferredArrangement().orElse(null) == mode) {
      arrangement += " (matches your preference)";
    }
    RecommendationRow.Details details =
        new RecommendationRow.Details(
            arrangement,
            coverage(match),
            String.join(", ", match.getMatchedSkills()),
            String.join(", ", match.getMissingSkills()),
            match.getExcerpt());
    return new RecommendationRow(
        job.getStableId(),
        job.getTitle(),
        job.getCompany(),
        job.getLocation().isBlank() ? "Not specified" : job.getLocation(),
        job.getApplicationUrl(),
        details);
  }

  private static String coverage(InternshipMatch match) {
    int matched = match.getCatalogMatches();
    int total = match.getDetectedCatalogCount();
    if (total == 0) {
      return "Custom match only";
    }
    String count = matched + " of " + total;
    if (match.hasLimitedInfo()) {
      return count + " · Limited info";
    }
    return count + " (" + match.getCoveragePercent() + "%)";
  }

  private static String arrangementLabel(WorkArrangement mode) {
    switch (mode) {
      case REMOTE:
        return "Remote";
      case HYBRID:
        return "Hybrid";
      case ONSITE:
        return "On-site";
      default:
        return "Not specified";
    }
  }
}
