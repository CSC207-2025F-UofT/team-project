package use_case.ai_resume_tailor;

import entity.JobPosting;
import entity.Resume;
import entity.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Unit tests for the AI resume tailoring interactor. */
class TailorResumeInteractorTest {

  private static final String USER_ID = "student-1";

  private static JobPosting createPosting() {
    return new JobPosting.Builder("greenhouse", "example", "101")
        .title("Software Engineering Intern")
        .company("Example Company")
        .descriptionText("Requires Java and SQL.")
        .applicationUrl("https://example.com/jobs/101")
        .build();
  }

  private static Resume createResume(String ownerId) {
    return new Resume(
        "resume-1",
        new User(ownerId, "Alex", ""),
        "General Resume",
        LocalDate.of(2026, 12, 3),
        new byte[] {1, 2, 3});
  }

  @Test
  void testSuccessfulAnalysis() {
    JobPosting posting = createPosting();
    Resume resume = createResume(USER_ID);
    RecordingOutput output = new RecordingOutput();

    TailorResumeAnalysis analysis = new TailorResumeAnalysis(
        List.of("Java"),
        List.of("SQL"),
        List.of(new TailorResumeSuggestion(
            "Developed an application.",
            "Developed a Java application.",
            "Emphasizes relevant programming experience.")));

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> "Developed an application using Java.",
        (resumeText, jobDescription) -> {
          Assertions.assertEquals(
              "Developed an application using Java.", resumeText);
          Assertions.assertEquals(
              "Requires Java and SQL.", jobDescription);
          return analysis;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNotNull(output.success);
    Assertions.assertEquals(
        posting.getTitle(), output.success.getPostingTitle());
    Assertions.assertEquals(
        resume.getName(), output.success.getResumeName());
    Assertions.assertSame(
        analysis, output.success.getAnalysis());
    Assertions.assertNull(output.error);
  }

  @Test
  void testPostingNotInShortlist() {
    JobPosting posting = createPosting();
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(),
        resumeId -> Optional.of(createResume(USER_ID)),
        pdf -> "Resume text",
        (resumeText, description) -> {
          Assertions.fail("AI must not run for an unsaved posting.");
          return null;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), "resume-1"));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "This internship is not in your shortlist.", output.error);
  }

  @Test
  void testResumeBelongsToAnotherUser() {
    JobPosting posting = createPosting();
    Resume resume = createResume("another-user");
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> {
          Assertions.fail("Unauthorized resume must not be read.");
          return null;
        },
        (resumeText, description) -> {
          Assertions.fail("AI must not receive another user's resume.");
          return null;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "The selected resume is unavailable.", output.error);
  }

  @Test
  void testAiServiceFailure() {
    JobPosting posting = createPosting();
    Resume resume = createResume(USER_ID);
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> "Java project experience",
        (resumeText, description) -> {
          throw new IllegalStateException("AI unavailable.");
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "AI resume analysis failed. Please try again.",
        output.error);
  }

  private static final class RecordingOutput
      implements TailorResumeOutputBoundary {

    private TailorResumeOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(TailorResumeOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }

  @Test
  void testInvalidInput() {
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(),
        resumeId -> Optional.empty(),
        pdf -> "",
        (resumeText, description) -> null,
        output);

    interactor.execute(new TailorResumeInputData(
        " ", "posting-1", "resume-1"));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Invalid user, job posting, or resume.", output.error);
  }

  @Test
  void testNullInput() {
    assertInvalidInput(null);
  }

  @Test
  void testNullPostingId() {
    assertInvalidInput(new TailorResumeInputData(USER_ID, null, "resume-1"));
  }

  @Test
  void testBlankResumeId() {
    assertInvalidInput(new TailorResumeInputData(USER_ID, "posting-1", "   "));
  }

  private static void assertInvalidInput(TailorResumeInputData inputData) {
    RecordingOutput output = new RecordingOutput();
    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> Assertions.fail("Invalid input must not read the shortlist."),
        resumeId -> Assertions.fail("Invalid input must not read a resume."),
        pdf -> Assertions.fail("Invalid input must not extract PDF text."),
        (resumeText, description) -> Assertions.fail("Invalid input must not call AI."),
        output);

    interactor.execute(inputData);

    Assertions.assertNull(output.success);
    Assertions.assertEquals("Invalid user, job posting, or resume.", output.error);
  }

  @Test
  void testExtractorReturnsNull() {
    JobPosting posting = createPosting();
    Resume resume = createResume(USER_ID);
    RecordingOutput output = new RecordingOutput();
    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> null,
        (resumeText, description) -> Assertions.fail("AI must not receive null resume text."),
        output);

    interactor.execute(new TailorResumeInputData(USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNull(output.success);
    Assertions.assertEquals("The selected resume contains no readable text.", output.error);
  }

  @Test
  void testResumeNotFound() {
    JobPosting posting = createPosting();
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.empty(),
        pdf -> {
          Assertions.fail("PDF extraction should not run.");
          return null;
        },
        (resumeText, description) -> {
          Assertions.fail("AI analysis should not run.");
          return null;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), "missing-resume"));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "The selected resume is unavailable.", output.error);
  }

  @Test
  void testUnreadableResume() {
    JobPosting posting = createPosting();
    Resume resume = createResume(USER_ID);
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> {
          throw new IllegalStateException("Invalid PDF.");
        },
        (resumeText, description) -> {
          Assertions.fail("AI must not run for an unreadable PDF.");
          return null;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Could not extract text from the selected resume.",
        output.error);
  }

  @Test
  void testShortlistLoadingFailure() {
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> {
          throw new IllegalStateException("Storage unavailable.");
        },
        resumeId -> Optional.empty(),
        pdf -> "",
        (resumeText, description) -> null,
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, "posting-1", "resume-1"));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Could not load your shortlist.", output.error);
  }

  @Test
  void testPostingWithoutDescription() {
    JobPosting posting = new JobPosting.Builder(
        "greenhouse", "example", "102")
        .title("Software Engineering Intern")
        .company("Example Company")
        .applicationUrl("https://example.com/jobs/102")
        .build();

    Resume resume = createResume(USER_ID);
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> {
          Assertions.fail("PDF extraction should not run.");
          return null;
        },
        (resumeText, description) -> {
          Assertions.fail("AI should not run without a job description.");
          return null;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "This internship has no job description to analyze.",
        output.error);
  }

  @Test
  void testResumeContainsNoReadableText() {
    JobPosting posting = createPosting();
    Resume resume = createResume(USER_ID);
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> "   ",
        (resumeText, description) -> {
          Assertions.fail("AI should not run for an empty resume.");
          return null;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "The selected resume contains no readable text.",
        output.error);
  }

  @Test
  void testResumeLoadingFailure() {
    JobPosting posting = createPosting();
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> {
          throw new use_case.resume.ResumeDataAccessException("Storage unavailable.");
        },
        pdf -> {
          Assertions.fail("PDF extraction should not run.");
          return null;
        },
        (resumeText, description) -> {
          Assertions.fail("AI should not run.");
          return null;
        },
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), "resume-1"));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "Could not load the selected resume.", output.error);
  }

  @Test
  void testAiReturnsNull() {
    JobPosting posting = createPosting();
    Resume resume = createResume(USER_ID);
    RecordingOutput output = new RecordingOutput();

    TailorResumeInteractor interactor = new TailorResumeInteractor(
        userId -> List.of(posting),
        resumeId -> Optional.of(resume),
        pdf -> "Experience developing Java applications.",
        (resumeText, description) -> null,
        output);

    interactor.execute(new TailorResumeInputData(
        USER_ID, posting.getStableId(), resume.getId()));

    Assertions.assertNull(output.success);
    Assertions.assertEquals(
        "The AI service returned no analysis.", output.error);
  }
}