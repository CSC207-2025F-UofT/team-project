package use_case.recommendation;

import entity.JobPosting;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.profile.SavedProfile;

/** Keeps downloaded postings available for profile edits throughout a directory search. */
public final class RecommendationInteractor implements RecommendationInputBoundary {
  private static final int PROGRESS_INTERVAL = 10;

  private final ProfileRepository profiles;
  private final JobSource jobs;
  private final InternshipMatcher matcher;
  private final RecommendationOutputBoundary output;

  // Guarded by this interactor. Retain even postings that did not match the previous profile.
  private final List<JobPosting> received = new ArrayList<>();
  private final Map<String, InternshipMatch> preview = new LinkedHashMap<>();
  private SavedProfile current;
  private JobFetchResult completed;
  private boolean fetching;
  private int checked;
  private int total;

  /** Injects both data sources, the matching strategy and the presentation boundary. */
  public RecommendationInteractor(
      ProfileRepository profiles,
      JobSource jobs,
      InternshipMatcher matcher,
      RecommendationOutputBoundary output) {
    this.profiles = profiles;
    this.jobs = jobs;
    this.matcher = matcher;
    this.output = output;
  }

  @Override
  public void execute(boolean refreshPostings) {
    if (!prepare(refreshPostings)) {
      return;
    }
    // Never hold the lock during network waits. A save can rematch between any two boards.
    try {
      finish(refreshPostings ? jobs.refresh(this::onBoard) : jobs.fetch(this::onBoard));
    } catch (JobSourceException | RuntimeException exception) {
      failSearch();
    }
  }

  private synchronized boolean prepare(boolean refreshPostings) {
    SavedProfile latest;
    try {
      latest = profiles.loadSnapshot().orElse(null);
    } catch (ProfileStorageException exception) {
      current = null;
      output.presentError(exception.getMessage());
      return false;
    }
    if (latest == null) {
      current = null;
      output.presentError("Create and save a profile to get internship recommendations.");
      return false;
    }
    boolean changed = current == null || !latest.getRevision().equals(current.getRevision());
    current = latest;
    if (fetching) {
      if (changed && completed != null) {
        showCompleted();
        output.presentRefresh(checked, total, false);
      } else if (changed && total > 0) {
        preview.clear();
        addMatches(received);
        showPreview();
      }
      return false;
    }
    if (completed != null && !refreshPostings) {
      if (changed) {
        showCompleted();
      }
      return false;
    }
    if (changed && completed != null) {
      showCompleted();
      output.presentRefresh(0, 0, false);
    }
    fetching = true;
    total = 0;
    checked = 0;
    return true;
  }

  private synchronized void onBoard(List<JobPosting> postings, int done, int count) {
    // Only the initial search rematches partial results. Refresh keeps the last complete list.
    if (completed == null) {
      received.addAll(postings);
    }
    checked = done;
    total = count;
    // A missing profile has already produced an error. Progress must not restart the spinner.
    if (current == null) {
      return;
    }
    boolean reportProgress = done == 1 || done % PROGRESS_INTERVAL == 0;
    if (completed != null) {
      if (reportProgress) {
        output.presentRefresh(done, count, false);
      }
      return;
    }
    boolean wasEmpty = preview.isEmpty();
    addMatches(postings);
    if (reportProgress || (wasEmpty && !preview.isEmpty())) {
      showPreview();
    }
  }

  private void addMatches(List<JobPosting> postings) {
    if (postings.isEmpty()) {
      return;
    }
    for (InternshipMatch match : matcher.rank(current.getProfile(), postings)) {
      preview.putIfAbsent(match.getPosting().getStableId(), match);
    }
  }

  private void showPreview() {
    output.presentResults(
        new RecommendationOutputData(
            InternshipMatch.ranked(preview.values()), List.of(),
            current.getProfile().getPreferredArrangement(), checked, total));
  }

  private synchronized void finish(JobFetchResult result) {
    boolean firstLoad = completed == null;
    completed = result;
    if (current != null) {
      // Greenhouse returns the same snapshots in directory order. Reuse their matches.
      // Sources without progress callbacks still need to be matched here.
      if (firstLoad && total > 0
          && new HashSet<>(received).equals(new HashSet<>(result.getJobs()))) {
        presentCompleted(InternshipMatch.ranked(preview.values()));
      } else {
        showCompleted();
      }
    }
    clearProgress();
  }

  private void showCompleted() {
    presentCompleted(matcher.rank(current.getProfile(), completed.getJobs()));
  }

  private void presentCompleted(List<InternshipMatch> matches) {
    output.presentResults(
        new RecommendationOutputData(
            matches,
            completed.getFailedBoards(),
            current.getProfile().getPreferredArrangement()));
  }

  private synchronized void failSearch() {
    clearProgress();
    if (current == null) {
      return;
    }
    if (completed != null) {
      output.presentRefresh(checked, total, true);
    } else {
      output.presentError("Could not retrieve job postings. Please refresh to try again.");
    }
  }

  private void clearProgress() {
    fetching = false;
    received.clear();
    preview.clear();
  }
}
