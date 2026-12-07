package data_access;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;

/** Tests PDF text extraction for AI resume tailoring. */
class PdfBoxResumeTextExtractorTest {

  private final PdfBoxResumeTextExtractor extractor =
      new PdfBoxResumeTextExtractor();

  @Test
  void extractsTextFromValidPdf() throws IOException {
    byte[] pdfBytes;

    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage();
      document.addPage(page);

      try (PDPageContentStream content =
          new PDPageContentStream(document, page)) {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA, 12);
        content.newLineAtOffset(50, 700);
        content.showText("Experience with Java and Git.");
        content.endText();
      }

      ByteArrayOutputStream output = new ByteArrayOutputStream();
      document.save(output);
      pdfBytes = output.toByteArray();
    }

    String extractedText = extractor.extractText(pdfBytes);

    assertTrue(extractedText.contains("Java and Git"));
  }

  @Test
  void rejectsEmptyPdf() {
    assertThrows(
        IllegalStateException.class,
        () -> extractor.extractText(new byte[0]));

    assertThrows(
        IllegalStateException.class,
        () -> extractor.extractText(null));
  }

  @Test
  void rejectsCorruptedPdf() {
    assertThrows(
        IllegalStateException.class,
        () -> extractor.extractText(new byte[] {1, 2, 3, 4}));
  }
}