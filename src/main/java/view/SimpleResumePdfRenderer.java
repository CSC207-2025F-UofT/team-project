package view;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

/**
 * Builds a one-page resume PDF using Apache PDFBox, with a simple visual
 * hierarchy: a bold name heading, a rule line, then bold section headings
 * with regular-weight body text under each.
 */
public final class SimpleResumePdfRenderer {

  private static final float PAGE_WIDTH = PDRectangle.LETTER.getWidth();
  private static final float LEFT_MARGIN = 54f;
  private static final float RIGHT_MARGIN = 54f;
  private static final float TOP_MARGIN = 740f;

  private static final float NAME_FONT_SIZE = 22f;
  private static final float HEADING_FONT_SIZE = 12f;
  private static final float BODY_FONT_SIZE = 11f;

  private static final float NAME_LEADING = 28f;
  private static final float HEADING_LEADING = 18f;
  private static final float BODY_LEADING = 15f;
  private static final float SECTION_GAP = 10f;
  private static final float RULE_GAP = 10f;

  private SimpleResumePdfRenderer() {
  }

  /**
   * Renders a one-page resume PDF from the builder's form fields.
   *
   * @param name resume name, used as the heading
   * @param experience free-text experience section (may be blank)
   * @param education free-text education section (may be blank)
   * @param skills free-text skills section (may be blank)
   * @return bytes of a valid single-page PDF
   */
  public static byte[] render(String name, String experience,
                              String education, String skills) {
    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage(PDRectangle.LETTER);
      document.addPage(page);

      try (PDPageContentStream contentStream =
               new PDPageContentStream(document, page)) {

        float y = TOP_MARGIN;

        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, NAME_FONT_SIZE);
        contentStream.newLineAtOffset(LEFT_MARGIN, y);
        contentStream.showText(nameOrPlaceholder(name));
        contentStream.endText();

        y -= NAME_LEADING + RULE_GAP;

        contentStream.setStrokingColor(Color.DARK_GRAY);
        contentStream.moveTo(LEFT_MARGIN, y);
        contentStream.lineTo(PAGE_WIDTH - RIGHT_MARGIN, y);
        contentStream.stroke();

        y -= SECTION_GAP;

        y = drawSection(contentStream, "EXPERIENCE", experience, y);
        y = drawSection(contentStream, "EDUCATION", education, y);
        drawSection(contentStream, "SKILLS", skills, y);
      }

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      document.save(out);
      return out.toByteArray();
    } catch (IOException exception) {
      throw new IllegalStateException("Could not build PDF.", exception);
    }
  }

  private static float drawSection(PDPageContentStream contentStream,
                                   String heading, String body, float y)
      throws IOException {
    if (body == null || body.isBlank()) {
      return y;
    }

    contentStream.beginText();
    contentStream.setFont(PDType1Font.HELVETICA_BOLD, HEADING_FONT_SIZE);
    contentStream.newLineAtOffset(LEFT_MARGIN, y);
    contentStream.showText(heading);
    contentStream.endText();

    y -= HEADING_LEADING;

    List<String> lines = new ArrayList<>();
    for (String line : body.split("\\r?\\n")) {
      lines.add(line);
    }

    contentStream.beginText();
    contentStream.setFont(PDType1Font.HELVETICA, BODY_FONT_SIZE);
    contentStream.newLineAtOffset(LEFT_MARGIN, y);
    contentStream.setLeading(BODY_LEADING);
    boolean first = true;
    for (String line : lines) {
      if (!first) {
        contentStream.newLine();
      }
      contentStream.showText(line);
      first = false;
    }
    contentStream.endText();

    y -= BODY_LEADING * lines.size() + SECTION_GAP;
    return y;
  }

  private static String nameOrPlaceholder(String name) {
    return name == null || name.isBlank() ? "Untitled Resume" : name.trim();
  }
}