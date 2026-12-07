package use_case.resume.view_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryResumeDataAccessObject;
import entity.Resume;
import entity.User;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.resume.ResumeDataAccessException;

class ViewResumeInteractorTest {
  private static final User ANN = new User("u1", "Ann", "ann@example.com");
  private static final User BOB = new User("u2", "Bob", "bob@example.com");
  private static final LocalDate DATE = LocalDate.of(2026, 1, 1);

  private final InMemoryResumeDataAccessObject dao = new InMemoryResumeDataAccessObject();
  private final RecordingOutput output = new RecordingOutput();

  @Test
  void returnsOnlyTheOwnersResumes() {
    dao.save(new Resume("r1", ANN, "A1", DATE, new byte[] {1}));
    dao.save(new Resume("r2", BOB, "B1", DATE, new byte[] {1}));
    dao.save(new Resume("r3", ANN, "A2", DATE, new byte[] {1}));

    new ViewResumeInteractor(dao, output, ANN).execute();

    assertEquals(2, output.resumes.size());
    assertEquals("A1", output.resumes.get(0).getName());
    assertEquals("A2", output.resumes.get(1).getName());
    assertEquals(DATE, output.resumes.get(0).getDate());
  }

  @Test
  void returnsEmptyListWhenNothingSaved() {
    new ViewResumeInteractor(dao, output, ANN).execute();

    assertTrue(output.resumes.isEmpty());
  }

  @Test
  void reportsUnreadableStorage() {
    ViewResumeDataAccessInterface broken = ownerId -> {
      throw new ResumeDataAccessException("Could not read the saved resumes.");
    };

    new ViewResumeInteractor(broken, output, ANN).execute();

    assertEquals("Could not read the saved resumes.", output.error);
    assertNull(output.resumes);
  }

  private static final class RecordingOutput implements ViewResumeOutputBoundary {
    private List<ResumeSummary> resumes;
    private String error;

    @Override
    public void prepareSuccessView(ViewResumeOutputData outputData) {
      resumes = outputData.getResumes();
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}