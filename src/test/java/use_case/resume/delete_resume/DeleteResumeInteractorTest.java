package use_case.resume.delete_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryResumeDataAccessObject;
import entity.Resume;
import entity.User;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DeleteResumeInteractorTest {
  private final InMemoryResumeDataAccessObject dao = new InMemoryResumeDataAccessObject();
  private final RecordingOutput output = new RecordingOutput();
  private final DeleteResumeInteractor interactor = new DeleteResumeInteractor(dao, output);

  @Test
  void deletesExistingResume() {
    User owner = new User("u1", "Ann", "ann@example.com");
    dao.save(new Resume("r1", owner, "Name", LocalDate.of(2026, 1, 1), new byte[] {1}));

    interactor.execute(new DeleteResumeInputData("r1"));

    assertNull(output.error);
    assertEquals("r1", output.data.getId());
    assertTrue(dao.findById("r1").isEmpty());
  }

  @Test
  void rejectsBlankId() {
    interactor.execute(new DeleteResumeInputData(" "));

    assertEquals("Resume ID cannot be empty.", output.error);
  }

  @Test
  void rejectsNullId() {
    interactor.execute(new DeleteResumeInputData(null));

    assertEquals("Resume ID cannot be empty.", output.error);
  }

  @Test
  void reportsMissingResume() {
    interactor.execute(new DeleteResumeInputData("missing"));

    assertEquals("Resume not found.", output.error);
  }

  private static final class RecordingOutput implements DeleteResumeOutputBoundary {
    private DeleteResumeOutputData data;
    private String error;

    @Override
    public void prepareSuccessView(DeleteResumeOutputData outputData) {
      data = outputData;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}