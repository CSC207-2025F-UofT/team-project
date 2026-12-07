package data_access;

import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import use_case.ai_resume_tailor.ResumeTextExtractor;

/** Extracts readable text from PDF resumes using Apache PDFBox. */
public final class PdfBoxResumeTextExtractor implements ResumeTextExtractor {

  @Override
  public String extractText(byte[] pdfBytes) {
    if (pdfBytes == null || pdfBytes.length == 0) {
      throw new IllegalStateException("The PDF is empty.");
    }

    try (PDDocument document = PDDocument.load(pdfBytes)) {
      PDFTextStripper stripper = new PDFTextStripper();
      return stripper.getText(document);
    } catch (IOException exception) {
      throw new IllegalStateException(
          "Could not extract text from the PDF.", exception);
    }
  }
}