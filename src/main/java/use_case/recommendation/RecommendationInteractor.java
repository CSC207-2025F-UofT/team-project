package use_case.recommendation;

import entity.QualificationProfile;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;

/** Loads the latest saved qualifications and ranks postings from Finder's shared source. */
public final class RecommendationInteractor implements RecommendationInputBoundary {
  private final ProfileRepository profiles;
  private final JobSource jobs;
  private final InternshipMatcher matcher;
  private final RecommendationOutputBoundary output;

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
  public void execute() {
    try {
      Optional<QualificationProfile> profile = profiles.load();
      if (profile.isEmpty()) {
        output.presentError("Create and save a profile to get internship recommendations.");
        return;
      }
      QualificationProfile current = profile.get();
      Map<String, InternshipMatch> preview = new LinkedHashMap<>();
      JobFetchResult fetched =
          jobs.fetch(
              (postings, done, total) -> {
                boolean wasEmpty = preview.isEmpty();
                for (InternshipMatch match : matcher.rank(current, postings)) {
                  preview.putIfAbsent(match.getPosting().getStableId(), match);
                }
                // Show the first match promptly, then batch updates to avoid flooding Swing.
                if (done == 1 || done % 10 == 0 || (wasEmpty && !preview.isEmpty())) {
                  output.presentResults(
                      new RecommendationOutputData(
                          List.copyOf(preview.values()), List.of(),
                          current.getPreferredArrangement(), done, total));
                }
              });
      // The full result determines the final order, independent of board completion order.
      output.presentResults(
          new RecommendationOutputData(
              matcher.rank(current, fetched.getJobs()),
              fetched.getFailedBoards(),
              current.getPreferredArrangement()));
    } catch (ProfileStorageException exception) {
      output.presentError(exception.getMessage());
    } catch (JobSourceException exception) {
      output.presentError("Could not retrieve job postings. Please refresh to try again.");
    }
  }
}
