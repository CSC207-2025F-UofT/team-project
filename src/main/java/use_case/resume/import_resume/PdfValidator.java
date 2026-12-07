package use_case.resume.import_resume;

/**
 * Checks that imported bytes are a PDF that can actually be opened, not just a file that starts
 * with the PDF header. Implemented outside the use case layer, where a PDF library is available.
 */
public interface PdfValidator {

  /**
   * Reports whether the bytes form a readable PDF with at least one page.
   *
   * @param pdf the file contents
   * @return true when the PDF can be opened
   */
  boolean isReadable(byte[] pdf);
}
