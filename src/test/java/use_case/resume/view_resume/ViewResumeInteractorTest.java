package use_case.resume.view_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryResumeDataAccessObject;
import entity.Resume;
import entity.User;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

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
    assertTrue(output.resumes.stream().allMatch(r -> r.getOwner().getUserId().equals("u1")));
  }

  @Test
  void returnsEmptyListWhenNothingSaved() {
    new ViewResumeInteractor(dao, output, ANN).execute();

    assertTrue(output.resumes.isEmpty());
  }

  private static final class RecordingOutput implements ViewResumeOutputBoundary {
    private List<Resume> resumes;

    @Override
    public void prepareSuccessView(ViewResumeOutputData outputData) {
      resumes = outputData.getResumes();
    }
  }
}