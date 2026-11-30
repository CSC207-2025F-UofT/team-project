package interface_adapter.view_shortlist;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.view_shortlist.ViewShortlistInputBoundary;
import use_case.view_shortlist.ViewShortlistInputData;

/** Unit tests for the View Shortlist controller. */
class ViewShortlistControllerTest {

  @Test
  void testExecutePassesCorrectUserId() {
    RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
    ViewShortlistController controller = new ViewShortlistController(inputBoundary);

    controller.execute("user1");

    Assertions.assertEquals(1, inputBoundary.executionCount);
    Assertions.assertNotNull(inputBoundary.receivedInput);
    Assertions.assertEquals("user1", inputBoundary.receivedInput.getUserId());
  }

  @Test
  void testExecutePassesMissingUserIdToInteractor() {
    RecordingInputBoundary inputBoundary = new RecordingInputBoundary();
    ViewShortlistController controller = new ViewShortlistController(inputBoundary);

    controller.execute(null);

    Assertions.assertEquals(1, inputBoundary.executionCount);
    Assertions.assertNotNull(inputBoundary.receivedInput);
    Assertions.assertNull(inputBoundary.receivedInput.getUserId());
  }

  private static final class RecordingInputBoundary implements ViewShortlistInputBoundary {

    private ViewShortlistInputData receivedInput;
    private int executionCount;

    @Override
    public void execute(ViewShortlistInputData inputData) {
      receivedInput = inputData;
      executionCount++;
    }
  }
}
