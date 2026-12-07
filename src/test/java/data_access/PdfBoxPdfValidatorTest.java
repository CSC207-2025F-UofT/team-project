package data_access;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.resume.ResumeDraft;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;
import view.SimpleResumePdfRenderer;

class PdfBoxPdfValidatorTest {
  private final PdfBoxPdfValidator validator = new PdfBoxPdfValidator();

  @Test
  void acceptsRealPdf() {
    assertTrue(validator.isReadable(SimpleResumePdfRenderer.render(ResumeDraft.empty())));
  }

  @Test
  void rejectsFileThatOnlyStartsLikePdf() {
    assertFalse(validator.isReadable("%PDF-1.4 but nothing else".getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  void rejectsPdfWithNoPages() throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (PDDocument empty = new PDDocument()) {
      empty.save(out);
    }

    assertFalse(validator.isReadable(out.toByteArray()));
  }
}
