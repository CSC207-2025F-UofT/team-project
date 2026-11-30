package interface_adapter.resume.import_resume;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.ResumeBuilderViewModel;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.resume.import_resume.ImportResumeOutputData;

class ImportResumePresenterTest {
  private final ResumeBuilderViewModel builder = new ResumeBuilderViewModel();
  private final CompletedResumeViewModel completed = new CompletedResumeViewModel();
  private final ImportResumePresenter presenter = new ImportResumePresenter(builder, completed);

  @Test
  void successPopulatesCompletedStateAndNotifies() {
    builder.getState().setPdf(new byte[] {1, 2});
    builder.getState().setError("old");
    AtomicInteger completedCalls = new AtomicInteger();
    completed.addListener(completedCalls::incrementAndGet);

    presenter.prepareSuccessView(
        new ImportResumeOutputData("r1", "Name", LocalDate.of(2026, 1, 1)));

    assertEquals("r1", completed.getState().getId());
    assertEquals("Name", completed.getState().getName());
    assertEquals(LocalDate.of(2026, 1, 1), completed.getState().getDate());
    assertArrayEquals(new byte[] {1, 2}, completed.getState().getPdf());
    assertEquals("", builder.getState().getError());
    assertEquals(1, completedCalls.get());
  }

  @Test
  void failureSetsErrorAndNotifiesBuilder() {
    AtomicInteger builderCalls = new AtomicInteger();
    builder.addListener(builderCalls::incrementAndGet);

    presenter.prepareFailView("Bad");

    assertEquals("Bad", builder.getState().getError());
    assertEquals(1, builderCalls.get());
  }
}