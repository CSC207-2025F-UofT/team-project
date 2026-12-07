package use_case.ai_resume_tailor;

/** Defines the text extraction required for AI resume tailoring. */
public interface ResumeTextExtractor {

  /**
   * Extracts readable text from a PDF resume.
   *
   * @param pdfBytes the contents of the uploaded PDF
   * @return the extracted resume text
   * @throws IllegalStateException if the PDF cannot be read
   */
  String extractText(byte[] pdfBytes);
}