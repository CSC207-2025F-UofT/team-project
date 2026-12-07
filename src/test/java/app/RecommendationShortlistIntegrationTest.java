package app;

import data_access.FileShortlistDataAccessObject;
import entity.JobPosting;
import interface_adapter.add_to_shortlist.AddToShortlistController;
import interface_adapter.add_to_shortlist.RecommendationPostingOutputDecorator;
import interface_adapter.add_to_shortlist.SearchResultPostingLookup;
import interface_adapter.recommendation.RecommendationPresenter;
import interface_adapter.recommendation.RecommendationRow;
import interface_adapter.recommendation.RecommendationViewModel;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.add_to_shortlist.AddToShortlistInteractor;
import use_case.add_to_shortlist.AddToShortlistOutputBoundary;
import use_case.add_to_shortlist.AddToShortlistOutputData;
import use_case.recommendation.InternshipMatch;
import use_case.recommendation.RecommendationOutputData;

/** Integration tests for saving recommended postings through UC8. */
class RecommendationShortlistIntegrationTest {

  @TempDir
  private Path temporaryDirectory;

  @Test
  void testSaveRecommendedPostingAndRejectDuplicate() {
    Path file = temporaryDirectory.resolve("shortlist.json");
    FileShortlistDataAccessObject dataAccess =
        new FileShortlistDataAccessObject(file);

    ViewOutput output = new ViewOutput();
    AddToShortlistController controller =
        new AddToShortlistController(
            new AddToShortlistInteractor(dataAccess, output));

    RecommendationViewModel viewModel = new RecommendationViewModel();
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();

    RecommendationPostingOutputDecorator decorator =
        new RecommendationPostingOutputDecorator(
            lookup,
            new RecommendationPresenter(viewModel, Runnable::run));

    JobPosting first = createPosting("101", "Software Engineering Intern");
    JobPosting second = createPosting("102", "Data Science Co-op");

    decorator.presentResults(
        new RecommendationOutputData(
            List.of(
                new InternshipMatch(first, List.of("Java")),
                new InternshipMatch(second, List.of("Python"))),
            List.of()));

    List<RecommendationRow> rows = viewModel.getState().getRows();

    Assertions.assertEquals(2, rows.size());

    // Save the second recommendation using its stable ID.
    String selectedId = rows.get(1).getStableId();
    JobPosting selected = lookup.findById(selectedId).orElseThrow();

    controller.execute("student-1", selected);

    Assertions.assertNotNull(output.success);
    Assertions.assertNull(output.error);
    Assertions.assertEquals(selectedId, output.success.getPostingId());

    FileShortlistDataAccessObject reopened =
        new FileShortlistDataAccessObject(file);

    List<JobPosting> saved = reopened.getSavedPostings("student-1");

    Assertions.assertEquals(1, saved.size());
    Assertions.assertEquals(second.getStableId(), saved.get(0).getStableId());
    Assertions.assertEquals(second.getTitle(), saved.get(0).getTitle());
    Assertions.assertEquals(
        second.getApplicationUrl(), saved.get(0).getApplicationUrl());

    // Saving the same recommendation again must not create a duplicate.
    output.success = null;
    controller.execute("student-1", selected);

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "This job posting is already saved.", output.error);
    Assertions.assertEquals(1, reopened.getSavedPostings("student-1").size());
  }

  private static JobPosting createPosting(String id, String title) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title(title)
        .company("Example Company")
        .location("Toronto")
        .applicationUrl("https://example.com/jobs/" + id)
        .build();
  }

  private static final class ViewOutput implements AddToShortlistOutputBoundary {

    private AddToShortlistOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(AddToShortlistOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }
}