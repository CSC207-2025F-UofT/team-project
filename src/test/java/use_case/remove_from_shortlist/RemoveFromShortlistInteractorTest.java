package use_case.remove_from_shortlist;

import entity.JobPosting;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Unit tests for the Remove from Shortlist interactor. */
class RemoveFromShortlistInteractorTest {

  private static JobPosting createPosting() {
    return new JobPosting.Builder("greenhouse", "example", "101")
        .title("Software Engineering Intern")
        .company("Example Company")
        .applicationUrl("https://example.com/jobs/101")
        .build();
  }

  @Test
  void testSuccessfulRemoval() {
    JobPosting posting = createPosting();
    FakeDataAccess dataAccess = new FakeDataAccess();
    dataAccess.result = Optional.of(posting);
    RecordingOutput output = new RecordingOutput();
    RemoveFromShortlistInteractor interactor =
        new RemoveFromShortlistInteractor(dataAccess, output);

    interactor.execute(new RemoveFromShortlistInputData(
        "user1", posting.getStableId()));

    Assertions.assertEquals(1, dataAccess.removeCalls);
    Assertions.assertEquals("user1", dataAccess.lastUserId);
    Assertions.assertEquals(posting.getStableId(), dataAccess.lastPostingId);
    Assertions.assertNotNull(output.success);
    Assertions.assertEquals(
        posting.getStableId(), output.success.getPostingId());
    Assertions.assertEquals(
        posting.getTitle(), output.success.getPostingTitle());
    Assertions.assertNull(output.error);
  }

  @Test
  void testPostingNotFound() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    RecordingOutput output = new RecordingOutput();
    RemoveFromShortlistInteractor interactor =
        new RemoveFromShortlistInteractor(dataAccess, output);

    interactor.execute(
        new RemoveFromShortlistInputData("user1", "unknown"));

    Assertions.assertEquals(1, dataAccess.removeCalls);
    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "This job posting is not in your shortlist.", output.error);
  }

  @Test
  void testInvalidInputs() {
    List<RemoveFromShortlistInputData> invalidInputs =
        new ArrayList<>();
    invalidInputs.add(null);
    invalidInputs.add(new RemoveFromShortlistInputData(null, "posting1"));
    invalidInputs.add(new RemoveFromShortlistInputData("", "posting1"));
    invalidInputs.add(new RemoveFromShortlistInputData("  ", "posting1"));
    invalidInputs.add(new RemoveFromShortlistInputData("user1", null));
    invalidInputs.add(new RemoveFromShortlistInputData("user1", ""));
    invalidInputs.add(new RemoveFromShortlistInputData("user1", "  "));

    for (RemoveFromShortlistInputData input : invalidInputs) {
      FakeDataAccess dataAccess = new FakeDataAccess();
      RecordingOutput output = new RecordingOutput();
      RemoveFromShortlistInteractor interactor =
          new RemoveFromShortlistInteractor(dataAccess, output);

      interactor.execute(input);

      Assertions.assertEquals(0, dataAccess.removeCalls);
      Assertions.assertNull(output.success);
      Assertions.assertEquals(
          "Invalid user or job posting.", output.error);
    }
  }

  @Test
  void testStorageFailure() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    dataAccess.storageFailure = true;
    RecordingOutput output = new RecordingOutput();
    RemoveFromShortlistInteractor interactor =
        new RemoveFromShortlistInteractor(dataAccess, output);

    interactor.execute(
        new RemoveFromShortlistInputData("user1", "posting1"));

    Assertions.assertEquals(1, dataAccess.removeCalls);
    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "The job posting could not be removed.", output.error);
  }

  @Test
  void testNullDependencies() {
    FakeDataAccess dataAccess = new FakeDataAccess();
    RecordingOutput output = new RecordingOutput();

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new RemoveFromShortlistInteractor(null, output));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> new RemoveFromShortlistInteractor(dataAccess, null));
  }

  private static final class FakeDataAccess
      implements RemoveFromShortlistDataAccessInterface {

    private Optional<JobPosting> result = Optional.empty();
    private boolean storageFailure;
    private int removeCalls;
    private String lastUserId;
    private String lastPostingId;

    @Override
    public Optional<JobPosting> removeIfPresent(
        String userId, String postingId) {
      removeCalls++;
      lastUserId = userId;
      lastPostingId = postingId;

      if (storageFailure) {
        throw new IllegalStateException("Storage unavailable.");
      }

      return result;
    }
  }

  private static final class RecordingOutput
      implements RemoveFromShortlistOutputBoundary {

    private RemoveFromShortlistOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(
        RemoveFromShortlistOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }
}