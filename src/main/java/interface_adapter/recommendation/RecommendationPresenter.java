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
    List<RecommendationRow> rows =
        result.getMatches().stream()
            .map(match -> row(match, result))
            .collect(Collectors.toList());
    if (result.getTotalBoards() > 0) {
      String progress =
          "Checked " + result.getCompletedBoards() + " of " + result.getTotalBoards()
              + " boards. Matches so far: " + rows.size() + ". Ranked as results arrive.";
      ui.execute(() -> model.preview(rows, progress));
      return;
    }
    String message =
        rows.isEmpty()
            ? "No matching internships. You can edit your skills or preferences."
            : rows.size() + (rows.size() == 1 ? " matching internship" : " matching internships");
    String warning =
        result.getFailedBoards().isEmpty()
            ? ""
            : "Results are incomplete. Unavailable boards: "
                + String.join(", ", result.getFailedBoards());
    ui.execute(() -> model.display(rows, message, warning));
  }

  @Override
  public void presentRefresh(int checked, int total, boolean failed) {
    if (failed) {
      ui.execute(() -> model.display(model.getState().getRows(), "Showing previous results.",
          "Could not refresh job postings. Please try again."));
    } else {
      String progress = total == 0 ? "" : " Checked " + checked + " of " + total + " boards.";
      ui.execute(() -> model.preview(model.getState().getRows(),
          "Refreshing job postings. Showing previous results." + progress));
    }
  }

  @Override
  public void presentError(String message) {
    ui.execute(() -> model.failed(message));
  }

  private static RecommendationRow row(InternshipMatch match, RecommendationOutputData result) {
    JobPosting job = match.getPosting();
    WorkArrangement mode = job.getWorkArrangement();
    String arrangement = arrangementLabel(mode);
    if (mode != WorkArrangement.UNKNOWN && result.getPreferredArrangement().orElse(null) == mode) {
      arrangement += " (matches your preference)";
    }
    int matched = match.getMatchedSkills().size();
    int total = matched + match.getMissingSkills().size();
    return new RecommendationRow(
        job.getStableId(),
        job.getTitle(),
        job.getCompany(),
        job.getLocation().isBlank() ? "Not specified" : job.getLocation(),
        arrangement,
        String.join(", ", match.getMatchedSkills()),
        job.getApplicationUrl(),
        matched + " of " + total + " (" + match.getCoveragePercent() + "%)",
        String.join(", ", match.getMissingSkills()));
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
        return "Not specified. Check the job posting.";
    }
  }
}
