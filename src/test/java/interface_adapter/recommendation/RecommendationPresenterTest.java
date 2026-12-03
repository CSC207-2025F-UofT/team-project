package interface_adapter.recommendation;

import entity.JobPosting;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.RecommendationOutputData;

/** Tests recommendation presentation and posting identity. */
class RecommendationPresenterTest {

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
            List.of());

    presenter.presentResults(output);

    Assertions.assertEquals(1, viewModel.getState().getRows().size());

    RecommendationRow row = viewModel.getState().getRows().get(0);

    Assertions.assertEquals(posting.getStableId(), row.getStableId());
    Assertions.assertEquals(posting.getTitle(), row.getTitle());
    Assertions.assertEquals(posting.getCompany(), row.getCompany());
    Assertions.assertEquals(posting.getApplicationUrl(), row.getUrl());
    Assertions.assertEquals("Python", row.getSkills());
    Assertions.assertEquals("1 of 3 (33%)", row.getCoverage());
    Assertions.assertEquals("Java, SQL", row.getGaps());
  }

  @Test
  void testOriginalConstructorRemainsCompatible() {
    RecommendationRow row =
        new RecommendationRow(
            "Software Intern",
            "Example Company",
            "Toronto",
            "HYBRID",
            "Python",
            "https://example.com");

    Assertions.assertEquals("", row.getStableId());
    Assertions.assertEquals("Software Intern", row.getTitle());
    Assertions.assertEquals("Example Company", row.getCompany());
  }
}