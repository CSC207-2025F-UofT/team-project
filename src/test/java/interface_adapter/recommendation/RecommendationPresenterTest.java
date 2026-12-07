package interface_adapter.recommendation;

import entity.JobPosting;
import entity.User;
import entity.WorkArrangement;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.profile.ProfileData;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.KeywordInternshipMatcher;
import use_case.recommendation.RecommendationOutputData;

/** Tests recommendation presentation and posting identity. */
class RecommendationPresenterTest {

  @Test
  void refreshKeepsOnSiteMatchVisibleThroughProgressAndFailure() {
    RecommendationViewModel model = new RecommendationViewModel();
    RecommendationPresenter presenter = new RecommendationPresenter(model, Runnable::run);
    JobPosting job = new JobPosting.Builder("greenhouse", "example", "1")
        .title("Intern").company("Example").workArrangement(WorkArrangement.ONSITE)
        .applicationUrl("https://example.org/jobs/1").build();
    presenter.presentResults(new RecommendationOutputData(
        List.of(new InternshipMatch(job, List.of("SQL"))), List.of(),
        Optional.of(WorkArrangement.ONSITE)));
    RecommendationRow row = model.getState().getRows().get(0);
    Assertions.assertEquals("On-site (matches your preference)", row.getArrangement());
    presenter.presentRefresh(0, 0, false);
    Assertions.assertTrue(model.getState().isLoading());
    Assertions.assertFalse(model.getState().getMessage().contains("0 of 0"));
    presenter.presentRefresh(1, 1, false);
    Assertions.assertTrue(model.getState().getMessage().contains("1 of 1 company board checked"));
    presenter.presentRefresh(1, 1, true);
    Assertions.assertFalse(model.getState().isLoading());
    Assertions.assertFalse(model.getState().getWarning().isBlank());
    Assertions.assertEquals(List.of(row), model.getState().getRows());
  }

  @Test
  void customTermsCanRecommendPostingsWithoutClaimingFullCoverage() {
    JobPosting posting =
        new JobPosting.Builder("greenhouse", "example", "1")
            .title("Intern")
            .company("Example")
            .descriptionText("Experience with juggling")
            .applicationUrl("https://example.com/jobs/1")
            .build();
    ProfileData profile = new ProfileData("CS", "", "Juggling", "", "", "ANY");
    List<InternshipMatch> matches =
        new KeywordInternshipMatcher().rank(profile.toProfile(new User()), List.of(posting));
    RecommendationViewModel model = new RecommendationViewModel();
    new RecommendationPresenter(model, Runnable::run)
        .presentResults(new RecommendationOutputData(matches, List.of()));
    Assertions.assertEquals("Custom match only", model.getState().getRows().get(0).getCoverage());
  }

  @Test
  void labelsOnlyConfirmedPreferenceMatches() {
    RecommendationViewModel model = new RecommendationViewModel();
    RecommendationPresenter presenter = new RecommendationPresenter(model, Runnable::run);
    JobPosting posting =
        new JobPosting.Builder("greenhouse", "example", "1")
            .title("Intern")
            .company("Example")
            .workArrangement(WorkArrangement.HYBRID)
            .applicationUrl("https://example.com/jobs/1")
            .build();
    List<InternshipMatch> matches = List.of(new InternshipMatch(posting, List.of("Java")));

    presenter.presentResults(
        new RecommendationOutputData(matches, List.of(), Optional.of(WorkArrangement.HYBRID)));
    Assertions.assertEquals(
        "Hybrid (matches your preference)", model.getState().getRows().get(0).getArrangement());

    presenter.presentResults(new RecommendationOutputData(matches, List.of()));
    Assertions.assertEquals("Hybrid", model.getState().getRows().get(0).getArrangement());
    Assertions.assertEquals(
        "1 of 1 · Limited info", model.getState().getRows().get(0).getCoverage());
  }

  @Test
  void showsAllArrangementsAndMarksOnlyAnAdvertisedPreference() {
    JobPosting posting =
        new JobPosting.Builder("greenhouse", "example", "1")
            .title("Intern")
            .company("Example")
            .workArrangements(Set.of(WorkArrangement.HYBRID, WorkArrangement.REMOTE))
            .applicationUrl("https://example.com/jobs/1")
            .build();
    List<InternshipMatch> matches = List.of(new InternshipMatch(posting, List.of("Java")));
    RecommendationViewModel model = new RecommendationViewModel();
    RecommendationPresenter presenter = new RecommendationPresenter(model, Runnable::run);

    for (WorkArrangement mode : posting.getWorkArrangements()) {
      presenter.presentResults(new RecommendationOutputData(matches, List.of(), Optional.of(mode)));
      Assertions.assertEquals("Remote / Hybrid (matches your preference)",
          model.getState().getRows().get(0).getArrangement());
    }
    presenter.presentResults(new RecommendationOutputData(matches, List.of()));
    Assertions.assertEquals("Remote / Hybrid", model.getState().getRows().get(0).getArrangement());
    presenter.presentResults(
        new RecommendationOutputData(matches, List.of(), Optional.of(WorkArrangement.ONSITE)));
    Assertions.assertEquals("Remote / Hybrid", model.getState().getRows().get(0).getArrangement());
  }

  @Test
  void testPresenterPreservesStableId() {
    RecommendationViewModel viewModel = new RecommendationViewModel();
    RecommendationPresenter presenter =
        new RecommendationPresenter(viewModel, Runnable::run);

    JobPosting posting =
        new JobPosting.Builder("greenhouse", "figma", "101")
            .title("Software Engineering Intern")
            .company("Figma")
            .location("Toronto")
            .applicationUrl("https://example.com/jobs/101")
            .build();

    RecommendationOutputData output =
        new RecommendationOutputData(
            List.of(new InternshipMatch(posting, List.of("Python"), List.of("Java", "SQL"))),
            List.of(),
            Optional.of(WorkArrangement.REMOTE));

    presenter.presentResults(output);

    Assertions.assertEquals(1, viewModel.getState().getRows().size());

    RecommendationRow row = viewModel.getState().getRows().get(0);

    Assertions.assertEquals(posting.getStableId(), row.getStableId());
    Assertions.assertEquals(posting.getTitle(), row.getTitle());
    Assertions.assertEquals(posting.getCompany(), row.getCompany());
    Assertions.assertEquals(posting.getApplicationUrl(), row.getUrl());
    Assertions.assertEquals("Python", row.getSkills());
    Assertions.assertEquals("Not specified", row.getArrangement());
    Assertions.assertEquals("1 of 3 (33%)", row.getCoverage());
    Assertions.assertEquals("Java, SQL", row.getGaps());
  }
}
