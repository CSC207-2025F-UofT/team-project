package interface_adapter.resume.view_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Resume;
import entity.User;
import interface_adapter.resume.SavedResumeViewModel;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.resume.view_resume.ViewResumeOutputData;

class ViewResumePresenterTest {
  @Test
  void successReplacesStateAndNotifies() {
    SavedResumeViewModel model = new SavedResumeViewModel();
    model.getState().setError("stale");
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);
    User owner = new User("u1", "Ann", "ann@example.com");
    Resume resume = new Resume("r1", owner, "A", LocalDate.of(2026, 1, 1), new byte[] {1});

    new ViewResumePresenter(model).prepareSuccessView(new ViewResumeOutputData(List.of(resume)));

    assertEquals(1, model.getState().getResumes().size());
    assertEquals("", model.getState().getError());
    assertEquals(1, calls.get());
  }
}