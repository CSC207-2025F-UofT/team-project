package use_case.resume;

import java.util.Optional;

/**
 * The checks every new resume must pass, whether it was built in the app or imported. Keeping
 * them in one place means Create Resume and Import Resume cannot drift apart.
 */
public final class NewResumeRules {

  /** Shown when the resume name is missing or blank. */
  public static final String EMPTY_NAME = "Resume name cannot be empty.";
  /** Shown when the bytes are not a PDF. */
  public static final String INVALID_PDF = "Invalid PDF file.";

  private static final byte[] PDF_HEADER = {'%', 'P', 'D', 'F', '-'};

  private NewResumeRules() {
  }

  /**
   * Finds the first problem with a new resume's name and file.
   *
   * @param name the name the student chose
   * @param pdf the file's bytes, possibly empty
   * @return the message to show, or empty when the resume can be saved
   */
  public static Optional<String> problemWith(String name, byte[] pdf) {
    if (name == null || name.isBlank()) {
      return Optional.of(EMPTY_NAME);
    }
    if (!startsLikePdf(pdf)) {
      return Optional.of(INVALID_PDF);
    }
    return Optional.empty();
  }

  private static boolean startsLikePdf(byte[] pdf) {
    if (pdf == null || pdf.length < PDF_HEADER.length) {
      return false;
    }
    for (int index = 0; index < PDF_HEADER.length; index++) {
      if (pdf[index] != PDF_HEADER[index]) {
        return false;
      }
    }
    return true;
  }
}
