package interface_adapter.remove_from_shortlist;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.remove_from_shortlist.RemoveFromShortlistInputBoundary;
import use_case.remove_from_shortlist.RemoveFromShortlistInputData;

/** Unit tests for the Remove from Shortlist controller. */
class RemoveFromShortlistControllerTest {

  @Test
  void testExecutePassesCorrectInputData() {
    RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
    RemoveFromShortlistController controller =
        new RemoveFromShortlistController(inputBoundary);

    controller.execute("user1", "posting101");

    Assertions.assertEquals(1, inputBoundary.executionCount);
    Assertions.assertNotNull(inputBoundary.receivedInput);
    Assertions.assertEquals(
        "user1", inputBoundary.receivedInput.getUserId());
    Assertions.assertEquals(
        "posting101", inputBoundary.receivedInput.getPostingId());
  }

  @Test
  void testInvalidInputIsDelegatedToInteractor() {
    RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
    RemoveFromShortlistController controller =
        new RemoveFromShortlistController(inputBoundary);

    controller.execute(null, "");

    Assertions.assertEquals(1, inputBoundary.executionCount);
    Assertions.assertNotNull(inputBoundary.receivedInput);
    Assertions.assertNull(inputBoundary.receivedInput.getUserId());
    Assertions.assertEquals(
        "", inputBoundary.receivedInput.getPostingId());
  }

  private static final class RecordingInputBoundary
      implements RemoveFromShortlistInputBoundary {

    private RemoveFromShortlistInputData receivedInput;
    private int executionCount;

    @Override
    public void execute(RemoveFromShortlistInputData inputData) {
      receivedInput = inputData;
      executionCount++;
    }
  }
}