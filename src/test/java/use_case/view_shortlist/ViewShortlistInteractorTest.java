package use_case.view_shortlist;

import entity.JobPosting;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Unit tests for the View Shortlist interactor. */
class ViewShortlistInteractorTest {

  private static JobPosting createPosting(String id) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title("Software Engineering Intern")
        .company("Example Company")
        .location("Toronto")
        .applicationUrl("https://example.com/jobs/" + id)
        .build();
  }

  @Test
  void testSuccessfulRetrieval() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    JobPosting first = createPosting("101");
    JobPosting second = createPosting("102");
    dataAccess.postings = List.of(first, second);

    RecordingOutput output = new RecordingOutput();
    ViewShortlistInteractor interactor = new ViewShortlistInteractor(dataAccess, output);

    interactor.execute(new ViewShortlistInputData("user1"));

    Assertions.assertEquals(1, dataAccess.readCalls);
    Assertions.assertEquals("user1", dataAccess.requestedUserId);
    Assertions.assertNotNull(output.success);
    Assertions.assertEquals(2, output.success.getPostings().size());
    Assertions.assertEquals(first, output.success.getPostings().get(0));
    Assertions.assertEquals(second, output.success.getPostings().get(1));
    Assertions.assertNull(output.error);
  }

  @Test
  void testEmptyShortlist() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    RecordingOutput output = new RecordingOutput();
    ViewShortlistInteractor interactor = new ViewShortlistInteractor(dataAccess, output);

    interactor.execute(new ViewShortlistInputData("user1"));

    Assertions.assertEquals(1, dataAccess.readCalls);
    Assertions.assertNotNull(output.success);
    Assertions.assertTrue(output.success.getPostings().isEmpty());
    Assertions.assertNull(output.error);
  }

  @Test
  void testNullInput() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    RecordingOutput output = new RecordingOutput();
    ViewShortlistInteractor interactor = new ViewShortlistInteractor(dataAccess, output);

    interactor.execute(null);

    Assertions.assertEquals(0, dataAccess.readCalls);
    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Create a profile before viewing your shortlist.", output.error);
  }

  @Test
  void testInvalidUserId() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    RecordingOutput output = new RecordingOutput();
    ViewShortlistInteractor interactor = new ViewShortlistInteractor(dataAccess, output);

    interactor.execute(new ViewShortlistInputData("   "));

    Assertions.assertEquals(0, dataAccess.readCalls);
    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Create a profile before viewing your shortlist.", output.error);
  }

  @Test
  void testStorageFailure() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    dataAccess.storageFailure = true;

    RecordingOutput output = new RecordingOutput();
    ViewShortlistInteractor interactor = new ViewShortlistInteractor(dataAccess, output);

    interactor.execute(new ViewShortlistInputData("user1"));

    Assertions.assertEquals(1, dataAccess.readCalls);
    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Could not load your shortlist. Try again.", output.error);
  }

  @Test
  void testOutputDataIsImmutable() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    dataAccess.postings = new ArrayList<>();
    dataAccess.postings.add(createPosting("101"));

    RecordingOutput output = new RecordingOutput();
    ViewShortlistInteractor interactor = new ViewShortlistInteractor(dataAccess, output);

    interactor.execute(new ViewShortlistInputData("user1"));

    List<JobPosting> saved = output.success.getPostings();

    Assertions.assertThrows(
        UnsupportedOperationException.class,
        () -> saved.add(createPosting("102")));

    dataAccess.postings.add(createPosting("103"));
    Assertions.assertEquals(1, saved.size());
  }

  @Test
  void testNullUserId() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    RecordingOutput output = new RecordingOutput();
    ViewShortlistInteractor interactor = new ViewShortlistInteractor(dataAccess, output);

    interactor.execute(new ViewShortlistInputData(null));

    Assertions.assertEquals(0, dataAccess.readCalls);
    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Create a profile before viewing your shortlist.", output.error);
  }

  private static final class FakeDataAccess implements ViewShortlistDataAccessInterface {

    private List<JobPosting> postings = List.of();
    private boolean storageFailure;
    private int readCalls;
    private String requestedUserId;

    @Override
    public List<JobPosting> getSavedPostings(String userId) {
      readCalls++;
      requestedUserId = userId;

      if (storageFailure) {
        throw new IllegalStateException("Storage unavailable.");
      }

      return postings;
    }
  }

  private static final class RecordingOutput implements ViewShortlistOutputBoundary {

    private ViewShortlistOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(ViewShortlistOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }
}
