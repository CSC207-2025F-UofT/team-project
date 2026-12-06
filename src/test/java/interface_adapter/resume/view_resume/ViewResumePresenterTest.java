package interface_adapter.resume.view_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;

import interface_adapter.resume.SavedResumeRow;
import interface_adapter.resume.SavedResumeViewModel;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.resume.view_resume.ResumeSummary;
import use_case.resume.view_resume.ViewResumeOutputData;

class ViewResumePresenterTest {
  @Test
  void successReplacesStateAndNotifies() {
    SavedResumeViewModel model = new SavedResumeViewModel();
    model.getState().setError("stale");
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);
    ResumeSummary resume = new ResumeSummary("r1", "A", LocalDate.of(2026, 9, 1), new byte[] {1});

    new ViewResumePresenter(model).prepareSuccessView(new ViewResumeOutputData(List.of(resume)));

    assertEquals(1, model.getState().getResumes().size());
    SavedResumeRow row = model.getState().getResumes().get(0);
    assertEquals("r1", row.getId());
    assertEquals("A", row.getName());
    assertEquals("Sep 1, 2026", row.getDate());
    assertEquals("", model.getState().getError());
    assertEquals(1, calls.get());
  }

  @Test
  void failureKeepsTheCurrentListAndShowsTheError() {
    SavedResumeViewModel model = new SavedResumeViewModel();
    model.getState().setResumes(
        List.of(new SavedResumeRow("r1", "A", "Jan 1, 2026", new byte[] {1})));
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);

    new ViewResumePresenter(model).prepareFailView("Could not read the saved resumes.");

    assertEquals(1, model.getState().getResumes().size());
    assertEquals("Could not read the saved resumes.", model.getState().getError());
    assertEquals(1, calls.get());
  }
}
