package use_case.recommendation;

import entity.WorkArrangement;
import java.util.List;
import java.util.Optional;

/** Ranked matches, unavailable boards and the preference used for this search. */
public final class RecommendationOutputData {
  private final List<InternshipMatch> matches;
  private final List<String> failedBoards;
  private final int completedBoards;
  private final int totalBoards;
  private final Optional<WorkArrangement> preferredArrangement;

  /** Creates results for a search with no work arrangement preference. */
  public RecommendationOutputData(List<InternshipMatch> matches, List<String> failedBoards) {
    this(matches, failedBoards, Optional.empty());
  }

  /** Keeps the preference and results together even if the profile changes later. */
  public RecommendationOutputData(
      List<InternshipMatch> matches,
      List<String> failedBoards,
      Optional<WorkArrangement> preferredArrangement) {
    this(matches, failedBoards, preferredArrangement, 0, 0);
  }

  /** A positive board count identifies a preview while the final ranking is pending. */
  RecommendationOutputData(
      List<InternshipMatch> matches,
      List<String> failedBoards,
      Optional<WorkArrangement> preferredArrangement,
      int completedBoards,
      int totalBoards) {
    this.completedBoards = completedBoards;
    this.totalBoards = totalBoards;
    this.preferredArrangement = preferredArrangement;
    this.matches = List.copyOf(matches);
    this.failedBoards = List.copyOf(failedBoards);
  }

  public int getCompletedBoards() {
    return completedBoards;
  }

  public int getTotalBoards() {
    return totalBoards;
  }

  public Optional<WorkArrangement> getPreferredArrangement() {
    return preferredArrangement;
  }

  public List<InternshipMatch> getMatches() {
    return matches;
  }

  public List<String> getFailedBoards() {
    return failedBoards;
  }
}
