package interface_adapter.resume.delete_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;

import interface_adapter.resume.SavedResumeRow;
import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.resume.delete_resume.DeleteResumeOutputData;

class DeleteResumePresenterTest {
  private final SavedResumeViewModel model = new SavedResumeViewModel();
  private final DeleteResumePresenter presenter = new DeleteResumePresenter(model);

  @Test
  void successRemovesResumeFromState() {
    model.getState().setResumes(
        List.of(
            new SavedResumeRow("r1", "A", "Jan 1, 2026", new byte[] {1}),
            new SavedResumeRow("r2", "B", "Jan 1, 2026", new byte[] {1})));
    final SavedResumeState before = model.getState();
    AtomicInteger calls = new AtomicInteger();
    model.addListener(calls::incrementAndGet);

    presenter.prepareSuccessView(new DeleteResumeOutputData("r1"));

    assertEquals(1, model.getState().getResumes().size());
    assertEquals("r2", model.getState().getResumes().get(0).getId());
    assertEquals("", model.getState().getError());
    assertEquals(1, calls.get());
    assertEquals(2, before.getResumes().size());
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