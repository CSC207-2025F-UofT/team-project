package interface_adapter.resume.delete_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Resume;
import entity.User;
import interface_adapter.resume.SavedResumeViewModel;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.resume.delete_resume.DeleteResumeOutputData;

class DeleteResumePresenterTest {
  private final SavedResumeViewModel model = new SavedResumeViewModel();
  private final DeleteResumePresenter presenter = new DeleteResumePresenter(model);

  @Test
  void successRemovesResumeFromState() {
    User owner = new User("u1", "Ann", "ann@example.com");
    LocalDate date = LocalDate.of(2026, 1, 1);
    model.getState().setResumes(
        List.of(
            new Resume("r1", owner, "A", date, new byte[] {1}),
            new Resume("r2", owner, "B", date, new byte[] {1})));
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);

    presenter.prepareSuccessView(new DeleteResumeOutputData("r1"));

    assertEquals(1, model.getState().getResumes().size());
    assertEquals("r2", model.getState().getResumes().get(0).getId());
    assertEquals("", model.getState().getError());
    assertEquals(1, calls.get());
  }

  @Test
  void failureSetsError() {
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);

    presenter.prepareFailView("Resume not found.");

    assertEquals("Resume not found.", model.getState().getError());
    assertEquals(1, calls.get());
  }
}