package use_case.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.JobPosting;
import entity.QualificationProfile;
import entity.User;
import entity.WorkArrangement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.port.BoardProgress;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import use_case.port.SourceFailure;
import use_case.profile.ProfileData;
import use_case.profile.ProfileRepository;
import use_case.profile.SavedProfile;

/** Exercises the primary MVP use case through its boundaries without Swing, files or HTTP. */
class RecommendationInteractorTest {
  @Test
  void ranksAcrossBoardsAndReusesMatchesWhenTheSamePostingsArriveInDirectoryOrder() {
    MemoryProfiles profiles = new MemoryProfiles();
    profiles.create(profile("Java, SQL"));
    JobPosting weak = internship("1", "Java Python Git");
    JobPosting strong = internship("2", "Java SQL");
    Output output = new Output();
    JobSource source = new JobSource() {
      @Override
      public JobFetchResult fetch() {
        return new JobFetchResult(List.of(strong, weak), List.of("board"), List.of());
      }

      @Override
      public JobFetchResult fetch(BoardProgress progress) {
        progress.onBoard(List.of(weak), 1, 11);
        for (int board = 2; board < 10; board++) {
          progress.onBoard(List.of(), board, 11);
        }
        progress.onBoard(List.of(strong), 10, 11);
        assertEquals(10, output.results.getCompletedBoards());
        assertSame(strong, output.results.getMatches().get(0).getPosting());
        progress.onBoard(List.of(), 11, 11);
        return fetch();
      }
    };
    AtomicInteger scanned = new AtomicInteger();
    InternshipMatcher matcher = (profile, postings) -> {
      assertFalse(postings.isEmpty(), "Empty boards should only update progress");
      scanned.addAndGet(postings.size());
      return new KeywordInternshipMatcher().rank(profile, postings);
    };

    new RecommendationInteractor(profiles, source, matcher, output).execute(false);

    assertEquals(2, scanned.get());
    assertEquals(0, output.results.getTotalBoards());
    assertSame(strong, output.results.getMatches().get(0).getPosting());
    assertSame(weak, output.results.getMatches().get(1).getPosting());
  }

  @Test
  void usesLatestProfileBeforeFirstBoardAndShowsFirstMatchBetweenProgressUpdates() {
    MemoryProfiles profiles = new MemoryProfiles();
    SavedProfile original = profiles.create(profile("Java"));
    Output output = new Output();
    JobPosting java = internship("1", "Java");
    JobPosting sql = internship("2", "SQL");

    class SlowSource implements JobSource {
      private Runnable reopen;

      @Override
      public JobFetchResult fetch() {
        return new JobFetchResult(List.of(java, sql), List.of("board"), List.of());
      }

      @Override
      public JobFetchResult fetch(BoardProgress progress) {
        profiles.update(profile("SQL"), original);
        reopen.run();
        assertNull(output.results);
        progress.onBoard(List.of(java), 1, 4);
        assertTrue(output.results.getMatches().isEmpty());
        reopen.run();
        progress.onBoard(List.of(), 2, 4);
        progress.onBoard(List.of(sql), 3, 4);
        assertEquals(3, output.results.getCompletedBoards());
        assertSame(sql, output.results.getMatches().get(0).getPosting());
        return fetch();
      }
    }

    SlowSource source = new SlowSource();
    RecommendationInteractor interactor =
        new RecommendationInteractor(profiles, source, new KeywordInternshipMatcher(), output);
    source.reopen = () -> interactor.execute(false);
    interactor.execute(false);
    assertNull(output.error);
    assertEquals(0, output.results.getTotalBoards());
    assertEquals(1, output.results.getMatches().size());
    assertSame(sql, output.results.getMatches().get(0).getPosting());
  }

  private static JobPosting internship(String id, String skills) {
    return new JobPosting.Builder("greenhouse", "board", id)
        .title("Intern")
        .company("Company")
        .descriptionText(skills)
        .applicationUrl("https://example.org/job/" + id)
        .build();
  }

  @Test
  void rematchesCachedPostingsForProfileChangesBeforeAndDuringRefresh() {
    MemoryProfiles profiles = new MemoryProfiles();
    final SavedProfile original = profiles.create(profile("Java"));
    JobPosting java = internship("1", "Java");
    JobPosting sql = internship("2", "SQL");
    JobPosting fresh = internship("3", "Java");
    Output output = new Output();

    class RefreshSource implements JobSource {
      private Runnable duringRefresh;

      @Override
      public JobFetchResult fetch() {
        return new JobFetchResult(List.of(java, sql), List.of("board"), List.of());
      }

      @Override
      public JobFetchResult refresh(BoardProgress progress) {
        progress.onBoard(List.of(), 1, 2);
        duringRefresh.run();
        progress.onBoard(List.of(fresh), 2, 2);
        return new JobFetchResult(List.of(fresh), List.of("board"), List.of());
      }
    }

    RefreshSource source = new RefreshSource();
    RecommendationInteractor interactor =
        new RecommendationInteractor(profiles, source, new KeywordInternshipMatcher(), output);
    interactor.execute(false);
    assertSame(java, output.results.getMatches().get(0).getPosting());

    SavedProfile edited = profiles.update(profile("SQL"), original);
    source.duringRefresh =
        () -> {
          assertSame(sql, output.results.getMatches().get(0).getPosting());
          profiles.update(profile("Java"), edited);
          interactor.execute(false);
          assertSame(java, output.results.getMatches().get(0).getPosting());
        };
    interactor.execute(true);

    assertNull(output.error);
    assertSame(fresh, output.results.getMatches().get(0).getPosting());
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void losingProfileDuringRefreshKeepsErrorUntilProfileReturns(boolean failRefresh) {
    MemoryProfiles profiles = new MemoryProfiles();
    profiles.create(profile("Java"));
    JobPosting posting = internship("1", "Java");
    Output output =
        new Output() {
          @Override
          public void presentRefresh(int checked, int total, boolean failed) {
            fail("Refresh progress must not replace the missing profile error");
          }
        };

    class RefreshSource implements JobSource {
      private RecommendationInteractor interactor;

      @Override
      public JobFetchResult fetch() {
        return new JobFetchResult(List.of(posting), List.of("board"), List.of());
      }

      @Override
      public JobFetchResult refresh(BoardProgress progress) throws JobSourceException {
        profiles.value = null;
        interactor.execute(false);
        progress.onBoard(List.of(posting), 1, 1);
        if (failRefresh) {
          throw new JobSourceException("Board unavailable");
        }
        return fetch();
      }
    }

    RefreshSource source = new RefreshSource();
    source.interactor =
        new RecommendationInteractor(profiles, source, new KeywordInternshipMatcher(), output);
    source.interactor.execute(false);
    source.interactor.execute(true);
    assertTrue(output.error.contains("Create and save a profile"));
    assertNull(output.results);

    profiles.create(profile("Java"));
    source.interactor.execute(false);
    assertSame(posting, output.results.getMatches().get(0).getPosting());
  }

  @Test
  void reportsFailedFirstSearchAndAllowsRetry() {
    MemoryProfiles profiles = new MemoryProfiles();
    profiles.create(profile("Java"));
    JobPosting posting = internship("1", "Java");
    AtomicInteger attempts = new AtomicInteger();
    JobSource source =
        () -> {
          if (attempts.getAndIncrement() == 0) {
            throw new JobSourceException("Board unavailable");
          }
          return new JobFetchResult(List.of(posting), List.of("board"), List.of());
        };
    Output output = new Output();
    RecommendationInteractor interactor =
        new RecommendationInteractor(profiles, source, new KeywordInternshipMatcher(), output);

    interactor.execute(false);
    assertNull(output.results);
    assertTrue(output.error.contains("Please refresh"));

    interactor.execute(true);
    assertSame(posting, output.results.getMatches().get(0).getPosting());
  }

  @Test
  void missingProfileReturnsBeforeRetrievingPublicPostingsOrMatching() {
    Output output = new Output();
    RecommendationInteractor interactor =
        new RecommendationInteractor(
            new MemoryProfiles(),
            () -> fail("Source called without a profile"),
            (profile, jobs) -> fail("Matcher called"),
            output);
    interactor.execute(false);
    assertTrue(output.error.contains("Create and save a profile"));
    assertNull(output.results);
  }

  @Test
  void forwardsTheLatestProfileAndSharedPostingsToTheStrategyAndRetainsBoardWarnings() {
    MemoryProfiles profiles = new MemoryProfiles();
    final SavedProfile saved = profiles.create(profile("Java"));
    JobPosting posting =
        new JobPosting.Builder("greenhouse", "board", "1")
            .title("Intern")
            .company("Company")
            .applicationUrl("https://example.org/job")
            .build();
    JobSource jobs =
        () ->
            new JobFetchResult(
                List.of(posting),
                List.of("board"),
                List.of(new SourceFailure("unavailable", SourceFailure.Reason.NETWORK)));
    InternshipMatcher matcher =
        (current, fetched) -> {
          assertSame(posting, fetched.get(0));
          return List.of(new InternshipMatch(fetched.get(0), current.getSkills()));
        };
    Output output = new Output();
    RecommendationInteractor interactor =
        new RecommendationInteractor(profiles, jobs, matcher, output);
    interactor.execute(false);
    assertEquals(List.of("Java"), output.results.getMatches().get(0).getMatchedSkills());
    assertTrue(output.results.getPreferredArrangement().isEmpty());
    profiles.update(
        new ProfileData("CS", "", "SQL", "", "", "REMOTE").toProfile(new User("local", "", "")),
        saved);
    interactor.execute(false);
    assertEquals(List.of("SQL"), output.results.getMatches().get(0).getMatchedSkills());
    assertEquals(Optional.of(WorkArrangement.REMOTE), output.results.getPreferredArrangement());
    assertEquals(List.of("unavailable"), output.results.getFailedBoards());
    assertNull(output.error);
  }

  private static QualificationProfile profile(String skill) {
    return new ProfileData("CS", "", skill, "", "", "ANY").toProfile(new User("local", "", ""));
  }

  private static final class MemoryProfiles implements ProfileRepository {
    private SavedProfile value;

    @Override
    public Optional<SavedProfile> loadSnapshot() {
      return Optional.ofNullable(value);
    }

    @Override
    public SavedProfile create(QualificationProfile profile) {
      value = new SavedProfile(profile, UUID.randomUUID());
      return value;
    }

    @Override
    public SavedProfile update(QualificationProfile profile, SavedProfile baseline) {
      assertSame(value, baseline);
      return create(profile);
    }
  }

  private static class Output implements RecommendationOutputBoundary {
    private RecommendationOutputData results;
    private String error;

    @Override
    public void presentResults(RecommendationOutputData data) {
      error = null;
      results = data;
    }

    @Override
    public void presentError(String message) {
      results = null;
      error = message;
    }
  }
}
