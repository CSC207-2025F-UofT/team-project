package use_case.resume.import_resume;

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
import use_case.resume.ResumeDataAccessException;

class ImportResumeInteractorTest {
  private static final User OWNER = new User("u1", "Ann", "ann@example.com");
  private static final byte[] PDF = "%PDF-1.4".getBytes(StandardCharsets.UTF_8);

  private final InMemoryResumeDataAccessObject dao = new InMemoryResumeDataAccessObject();
  private final RecordingOutput output = new RecordingOutput();
  private final ImportResumeInteractor interactor =
      new ImportResumeInteractor(dao, output, OWNER);

  @Test
  void savesResumeForOwnerAndReportsSuccess() {
    interactor.execute(new ImportResumeInputData("My Resume", PDF));

    assertNull(output.error);
    assertEquals("My Resume", output.data.getName());
    assertEquals(LocalDate.now(), output.data.getDate());
    Resume saved = dao.findById(output.data.getId()).orElseThrow();
    assertSame(OWNER, saved.getOwner());
    assertEquals("My Resume", saved.getName());
  }

  @Test
  void rejectsBlankName() {
    interactor.execute(new ImportResumeInputData("   ", PDF));

    assertEquals("Resume name cannot be empty.", output.error);
    assertTrue(dao.findAllByOwner("u1").isEmpty());
  }

  @Test
  void rejectsNullName() {
    interactor.execute(new ImportResumeInputData(null, PDF));

    assertEquals("Resume name cannot be empty.", output.error);
  }

  @Test
  void rejectsNonPdfBytes() {
    interactor.execute(new ImportResumeInputData("Name", new byte[] {1, 2, 3, 4, 5}));

    assertEquals("Invalid PDF file.", output.error);
    assertTrue(dao.findAllByOwner("u1").isEmpty());
  }

  @Test
  void rejectsTooShortPdf() {
    interactor.execute(new ImportResumeInputData("Name", new byte[] {'%', 'P'}));

    assertEquals("Invalid PDF file.", output.error);
  }

  @Test
  void reportsStorageFailureWithoutSaving() {
    RecordingOutput failures = new RecordingOutput();
    ImportResumeInteractor failing = new ImportResumeInteractor(
        resume -> {
          throw new ResumeDataAccessException("Another save is in progress. Try again.");
        },
        failures, OWNER);

    failing.execute(new ImportResumeInputData("My Resume", PDF));

    assertEquals("Another save is in progress. Try again.", failures.error);
    assertNull(failures.data);
  }

  @Test
  void trimsTheResumeName() {
    interactor.execute(new ImportResumeInputData("  My Resume  ", PDF));

    assertEquals("My Resume", output.data.getName());
    assertEquals("My Resume", dao.findById(output.data.getId()).orElseThrow().getName());
  }

  @Test
  void rejectsFileThatStartsLikePdfButCannotBeOpened() {
    ImportResumeInteractor strict = new ImportResumeInteractor(dao, output, OWNER, pdf -> false);

    strict.execute(new ImportResumeInputData("My Resume", PDF));

    assertEquals("Invalid PDF file.", output.error);
    assertNull(output.data);
    assertTrue(dao.findAllByOwner("u1").isEmpty());
  }

  @Test
  void missingPdfIsReportedAsInvalid() {
    interactor.execute(new ImportResumeInputData("My Resume", null));

    assertEquals("Invalid PDF file.", output.error);
    assertNull(output.data);
  }

  private static final class RecordingOutput implements ImportResumeOutputBoundary {
    private ImportResumeOutputData data;
    private String error;

    @Override
    public void prepareSuccessView(ImportResumeOutputData outputData) {
      data = outputData;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}