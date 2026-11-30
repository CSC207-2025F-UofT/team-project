package use_case.resume.create_resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryResumeDataAccessObject;
import entity.Resume;
import entity.User;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CreateResumeInteractorTest {
  private static final User OWNER = new User("u1", "Ann", "ann@example.com");
  private static final byte[] PDF = "%PDF-1.4".getBytes(StandardCharsets.UTF_8);

  private final InMemoryResumeDataAccessObject dao = new InMemoryResumeDataAccessObject();
  private final RecordingOutput output = new RecordingOutput();
  private final CreateResumeInteractor interactor =
      new CreateResumeInteractor(dao, output, OWNER);

  @Test
  void savesResumeForOwnerAndReportsSuccess() {
    interactor.execute(new CreateResumeInputData("My Resume", PDF));

    assertNull(output.error);
    assertEquals("My Resume", output.data.getName());
    assertEquals(LocalDate.now(), output.data.getDate());
    Resume saved = dao.findById(output.data.getId()).orElseThrow();
    assertSame(OWNER, saved.getOwner());
    assertEquals("My Resume", saved.getName());
  }

  @Test
  void rejectsBlankName() {
    interactor.execute(new CreateResumeInputData("   ", PDF));

    assertEquals("Resume name cannot be empty.", output.error);
    assertTrue(dao.findAllByOwner("u1").isEmpty());
  }

  @Test
  void rejectsNullName() {
    interactor.execute(new CreateResumeInputData(null, PDF));

    assertEquals("Resume name cannot be empty.", output.error);
  }

  @Test
  void rejectsNonPdfBytes() {
    interactor.execute(new CreateResumeInputData("Name", new byte[] {1, 2, 3, 4, 5}));

    assertEquals("Invalid PDF file.", output.error);
    assertTrue(dao.findAllByOwner("u1").isEmpty());
  }

  @Test
  void rejectsTooShortPdf() {
    interactor.execute(new CreateResumeInputData("Name", new byte[] {'%', 'P'}));

    assertEquals("Invalid PDF file.", output.error);
  }

  private static final class RecordingOutput implements CreateResumeOutputBoundary {
    private CreateResumeOutputData data;
    private String error;

    @Override
    public void prepareSuccessView(CreateResumeOutputData outputData) {
      data = outputData;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}