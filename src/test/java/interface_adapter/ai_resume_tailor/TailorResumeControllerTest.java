package interface_adapter.ai_resume_tailor;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.ai_resume_tailor.TailorResumeInputData;

/** Unit tests for the AI resume tailoring controller. */
class TailorResumeControllerTest {

  @Test
  void testPassesCorrectInputToInteractor() {
    AtomicReference<TailorResumeInputData> captured =
        new AtomicReference<>();

    TailorResumeController controller =
        new TailorResumeController(captured::set);

    controller.execute("student-1", "posting-123", "resume-456");

    TailorResumeInputData inputData = captured.get();

    Assertions.assertNotNull(inputData);
    Assertions.assertEquals("student-1", inputData.getUserId());
    Assertions.assertEquals("posting-123", inputData.getPostingId());
    Assertions.assertEquals("resume-456", inputData.getResumeId());
  }

  @Test
  void testRejectsNullInputBoundary() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> new TailorResumeController(null));
  }
}