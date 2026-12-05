package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

class SimpleResumePdfRendererTest {
  @Test
  void producesSinglePagePdfContainingFields() throws IOException {
    byte[] pdf = SimpleResumePdfRenderer.render("Ann Lee", "Built things", "UofT", "Java");

    assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));
    try (PDDocument document = PDDocument.load(pdf)) {
      assertEquals(1, document.getNumberOfPages());
      String text = new PDFTextStripper().getText(document);
      assertTrue(text.contains("Ann Lee"));
      assertTrue(text.contains("EXPERIENCE"));
      assertTrue(text.contains("Built things"));
      assertTrue(text.contains("EDUCATION"));
      assertTrue(text.contains("SKILLS"));
    }
  }

  @Test
  void usesPlaceholderForBlankNameAndSkipsBlankSections() throws IOException {
    byte[] pdf = SimpleResumePdfRenderer.render("  ", null, "", "Java");

    try (PDDocument document = PDDocument.load(pdf)) {
      String text = new PDFTextStripper().getText(document);
      assertTrue(text.contains("Untitled Resume"));
      assertFalse(text.contains("EXPERIENCE"));
      assertFalse(text.contains("EDUCATION"));
      assertTrue(text.contains("SKILLS"));
    }
  }
}