package view;

import interface_adapter.resume.CertificationEntry;
import interface_adapter.resume.ContactInfo;
import interface_adapter.resume.EducationEntry;
import interface_adapter.resume.ExperienceEntry;
import interface_adapter.resume.ResumeDraft;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

/**
 * Lays out a resume draft as a US Letter PDF in a conventional single-column style: a centred name
 * and contact line, then Summary, Experience, Education, Skills and Certifications sections. Each
 * section has a ruled heading; entries put the title on the left and dates on the right. Long
 * resumes continue onto further pages. Blank sections are left out.
 */
public final class SimpleResumePdfRenderer {

  /** Shown in place of the student's name while the name field is still empty. */
  public static final String NAME_PLACEHOLDER = "Your Name";

  private static final PDFont REGULAR = PDType1Font.HELVETICA;
  private static final PDFont BOLD = PDType1Font.HELVETICA_BOLD;
  private static final PDFont ITALIC = PDType1Font.HELVETICA_OBLIQUE;

  private static final Color ACCENT = new Color(31, 58, 96);
  private static final Color TEXT = new Color(33, 33, 33);
  private static final Color MUTED = new Color(96, 96, 96);
  private static final Color RULE = new Color(160, 174, 192);

  private static final float PAGE_WIDTH = PDRectangle.LETTER.getWidth();
  private static final float PAGE_HEIGHT = PDRectangle.LETTER.getHeight();
  private static final float MARGIN = 50f;
  private static final float CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN;

  private static final float NAME_SIZE = 24f;
  private static final float CONTACT_SIZE = 9.5f;
  private static final float HEADING_SIZE = 11f;
  private static final float TITLE_SIZE = 10.5f;
  private static final float BODY_SIZE = 10f;
  private static final float DATE_SIZE = 9.5f;
  private static final float BODY_LEADING = 13.5f;
  private static final float MAX_DATES_SHARE = 0.4f;
  private static final float BULLET_INDENT = 10f;
  private static final float BULLET_TEXT_INDENT = 20f;
  private static final String BULLET = "•";
  private static final String SEPARATOR = "   |   ";
  private static final String DATE_DASH = " – ";

  private SimpleResumePdfRenderer() {
  }

  /**
   * Renders the draft as PDF bytes.
   *
   * @param draft what the student typed into the builder
   * @return the bytes of a valid PDF with at least one page
   */
  public static byte[] render(ResumeDraft draft) {
    ResumeDraft content = draft == null ? ResumeDraft.empty() : draft;
    try (PDDocument document = new PDDocument()) {
      PDDocumentInformation information = new PDDocumentInformation();
      information.setTitle(nameOf(content.getContact()));
      document.setDocumentInformation(information);

      try (PageWriter writer = new PageWriter(document)) {
        writeHeader(writer, content.getContact());
        writeSummary(writer, content.getSummary());
        writeExperience(writer, content.getFilledExperience());
        writeEducation(writer, content.getFilledEducation());
        writeSkills(writer, content.getSkillList());
        writeCertifications(writer, content.getFilledCertifications());
      }

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      document.save(out);
      return out.toByteArray();
    } catch (IOException exception) {
      throw new IllegalStateException("Could not build the resume PDF.", exception);
    }
  }

  /**
   * Formats a time period such as "Sep 2023 – Apr 2027". A start with no end reads "– Present".
   *
   * @param start when it started; may be blank
   * @param end when it ended; may be blank
   * @return the formatted period, or an empty string when both are blank
   */
  public static String period(String start, String end) {
    String from = start == null ? "" : start.trim();
    String to = end == null ? "" : end.trim();
    if (from.isEmpty()) {
      return to;
    }
    return from + DATE_DASH + (to.isEmpty() ? "Present" : to);
  }

  /**
   * Lists the characters in the draft that the PDF fonts cannot draw, such as Chinese, Korean or
   * Arabic letters and emoji, so the builder can ask the student to replace them instead of the
   * PDF quietly showing question marks. Whitespace and invisible control or formatting characters
   * are left out because they are never shown as question marks.
   *
   * @param draft what the student typed; may be null
   * @return each unsupported character once, in the order it first appears
   */
  public static List<String> unsupportedCharacters(ResumeDraft draft) {
    Set<String> found = new LinkedHashSet<>();
    if (draft == null) {
      return new ArrayList<>(found);
    }
    ContactInfo contact = draft.getContact();
    collectUnsupported(found, contact.getFullName(), contact.getEmail(), contact.getPhone(),
        contact.getLocation(), contact.getLink(), draft.getSummary(), draft.getSkills());
    for (ExperienceEntry entry : draft.getExperience()) {
      collectUnsupported(found, entry.getPosition(), entry.getCompany(), entry.getStartDate(),
          entry.getEndDate(), entry.getHighlights());
    }
    for (EducationEntry entry : draft.getEducation()) {
      collectUnsupported(found, entry.getSchool(), entry.getProgram(), entry.getStartDate(),
          entry.getEndDate());
    }
    for (CertificationEntry entry : draft.getCertifications()) {
      collectUnsupported(found, entry.getName(), entry.getDescription(), entry.getStartDate(),
          entry.getEndDate());
    }
    return new ArrayList<>(found);
  }

  private static void collectUnsupported(Set<String> found, String... texts) {
    for (String text : texts) {
      if (text == null) {
        continue;
      }
      int index = 0;
      while (index < text.length()) {
        int codePoint = text.codePointAt(index);
        index += Character.charCount(codePoint);
        boolean skipped = isInvisible(codePoint) || Character.isWhitespace(codePoint);
        if (!skipped && !canDraw(codePoint)) {
          found.add(new String(Character.toChars(codePoint)));
        }
      }
    }
  }

  private static String nameOf(ContactInfo contact) {
    return contact.getFullName().isEmpty() ? NAME_PLACEHOLDER : contact.getFullName();
  }

  private static void writeHeader(PageWriter writer, ContactInfo contact) throws IOException {
    for (String nameLine : wrap(nameOf(contact), BOLD, NAME_SIZE, CONTENT_WIDTH)) {
      writer.centered(nameLine, BOLD, NAME_SIZE, ACCENT, NAME_SIZE + 4f);
    }
    List<String> lines = joinToWidth(contact.getContactLines(), SEPARATOR, REGULAR, CONTACT_SIZE);
    for (String line : lines) {
      writer.centered(line, REGULAR, CONTACT_SIZE, MUTED, CONTACT_SIZE + 4f);
    }
    writer.gap(6f);
  }

  private static void writeSummary(PageWriter writer, String summary) throws IOException {
    if (summary.isEmpty()) {
      return;
    }
    writer.heading("Summary");
    writer.paragraph(summary, REGULAR, BODY_SIZE, TEXT, 0f);
  }

  private static void writeExperience(PageWriter writer, List<ExperienceEntry> entries)
      throws IOException {
    if (entries.isEmpty()) {
      return;
    }
    writer.heading("Experience");
    for (int index = 0; index < entries.size(); index++) {
      ExperienceEntry entry = entries.get(index);
      List<String> highlights = entry.getHighlightList();
      writer.keepTogether(2 * BODY_LEADING + (highlights.isEmpty() ? 0f : BODY_LEADING));
      writer.titleRow(firstNonBlank(entry.getPosition(), entry.getCompany()),
          period(entry.getStartDate(), entry.getEndDate()));
      if (!entry.getPosition().isEmpty() && !entry.getCompany().isEmpty()) {
        writer.paragraph(entry.getCompany(), ITALIC, BODY_SIZE, MUTED, 0f);
      }
      for (String highlight : highlights) {
        writer.bullet(highlight);
      }
      if (index < entries.size() - 1) {
        writer.gap(5f);
      }
    }
  }

  private static void writeEducation(PageWriter writer, List<EducationEntry> entries)
      throws IOException {
    if (entries.isEmpty()) {
      return;
    }
    writer.heading("Education");
    for (int index = 0; index < entries.size(); index++) {
      EducationEntry entry = entries.get(index);
      writer.keepTogether(2 * BODY_LEADING);
      writer.titleRow(firstNonBlank(entry.getSchool(), entry.getProgram()),
          period(entry.getStartDate(), entry.getEndDate()));
      if (!entry.getSchool().isEmpty() && !entry.getProgram().isEmpty()) {
        writer.paragraph(entry.getProgram(), ITALIC, BODY_SIZE, MUTED, 0f);
      }
      if (index < entries.size() - 1) {
        writer.gap(5f);
      }
    }
  }

  private static void writeSkills(PageWriter writer, List<String> skills) throws IOException {
    if (skills.isEmpty()) {
      return;
    }
    writer.heading("Skills");
    for (String line : joinToWidth(skills, "  " + BULLET + "  ", REGULAR, BODY_SIZE)) {
      writer.line(line, REGULAR, BODY_SIZE, TEXT, 0f);
    }
  }

  private static void writeCertifications(PageWriter writer, List<CertificationEntry> entries)
      throws IOException {
    if (entries.isEmpty()) {
      return;
    }
    writer.heading("Certifications");
    for (int index = 0; index < entries.size(); index++) {
      CertificationEntry entry = entries.get(index);
      writer.keepTogether(2 * BODY_LEADING);
      String earned = entry.getEndDate().isEmpty()
          ? entry.getStartDate()
          : period(entry.getStartDate(), entry.getEndDate());
      writer.titleRow(firstNonBlank(entry.getName(), entry.getDescription()), earned);
      if (!entry.getName().isEmpty() && !entry.getDescription().isEmpty()) {
        writer.paragraph(entry.getDescription(), REGULAR, BODY_SIZE, TEXT, 0f);
      }
      if (index < entries.size() - 1) {
        writer.gap(4f);
      }
    }
  }

  private static String firstNonBlank(String preferred, String fallback) {
    return preferred.isEmpty() ? fallback : preferred;
  }

  /** Joins items with a separator, starting a new line whenever the next item would not fit. */
  private static List<String> joinToWidth(
      List<String> items, String separator, PDFont font, float size) throws IOException {
    List<String> lines = new ArrayList<>();
    StringBuilder current = new StringBuilder();
    for (String item : items) {
      if (width(item, font, size) > CONTENT_WIDTH) {
        // An item too wide for a line of its own, such as a long portfolio link, starts on a
        // new line and is broken up the same way as long words in a paragraph.
        if (current.length() > 0) {
          lines.add(current.toString());
        }
        List<String> pieces = wrap(item, font, size, CONTENT_WIDTH);
        lines.addAll(pieces.subList(0, pieces.size() - 1));
        current = new StringBuilder(pieces.get(pieces.size() - 1));
        continue;
      }
      String candidate = current.length() == 0 ? item : current + separator + item;
      if (current.length() > 0 && width(candidate, font, size) > CONTENT_WIDTH) {
        lines.add(current.toString());
        current = new StringBuilder(item);
      } else {
        current = new StringBuilder(candidate);
      }
    }
    if (current.length() > 0) {
      lines.add(current.toString());
    }
    return lines;
  }

  /** Breaks text into lines no wider than maxWidth, splitting very long words if needed. */
  static List<String> wrap(String text, PDFont font, float size, float maxWidth)
      throws IOException {
    List<String> lines = new ArrayList<>();
    for (String paragraph : safe(text).split("\\r?\\n")) {
      StringBuilder current = new StringBuilder();
      for (String word : paragraph.trim().split("\\s+")) {
        if (word.isEmpty()) {
          continue;
        }
        String candidate = current.length() == 0 ? word : current + " " + word;
        if (width(candidate, font, size) <= maxWidth) {
          current = new StringBuilder(candidate);
          continue;
        }
        if (current.length() > 0) {
          lines.add(current.toString());
        }
        // A word wider than the line (such as a long link) is split letter by letter. Each
        // letter is measured once, so even a very long word stays fast to lay out.
        current = new StringBuilder();
        float currentWidth = 0f;
        int index = 0;
        while (index < word.length()) {
          int codePoint = word.codePointAt(index);
          String letter = new String(Character.toChars(codePoint));
          float letterWidth = width(letter, font, size);
          if (current.length() > 0 && currentWidth + letterWidth > maxWidth) {
            lines.add(current.toString());
            current = new StringBuilder();
            currentWidth = 0f;
          }
          current.append(letter);
          currentWidth += letterWidth;
          index += letter.length();
        }
      }
      if (current.length() > 0) {
        lines.add(current.toString());
      }
    }
    return lines;
  }

  private static float width(String text, PDFont font, float size) throws IOException {
    return font.getStringWidth(safe(text)) / 1000f * size;
  }

  /**
   * Replaces characters the built-in PDF fonts cannot draw (for example emoji or CJK text) with a
   * question mark and drops invisible control characters, so unusual input never stops a PDF from
   * being drawn. The builder uses {@link #unsupportedCharacters} to stop such a resume from being
   * generated, so the question marks only ever appear in the live preview.
   */
  static String safe(String text) {
    if (text == null) {
      return "";
    }
    StringBuilder clean = new StringBuilder(text.length());
    int index = 0;
    while (index < text.length()) {
      int codePoint = text.codePointAt(index);
      index += Character.charCount(codePoint);
      if (codePoint == '\t') {
        clean.append(' ');
      } else if (codePoint == '\n' || codePoint == '\r') {
        clean.appendCodePoint(codePoint);
      } else if (canDraw(codePoint)) {
        clean.appendCodePoint(codePoint);
      } else if (!isInvisible(codePoint)) {
        clean.append('?');
      }
    }
    return clean.toString();
  }

  /** Control and formatting characters (such as zero-width spaces) that have no visible shape. */
  private static boolean isInvisible(int codePoint) {
    if (codePoint == '\t' || codePoint == '\n' || codePoint == '\r') {
      return false;
    }
    return Character.isISOControl(codePoint) || Character.getType(codePoint) == Character.FORMAT;
  }

  private static boolean canDraw(int codePoint) {
    if (codePoint >= ' ' && codePoint <= '~') {
      return true;
    }
    if (Character.isISOControl(codePoint)) {
      return false;
    }
    try {
      REGULAR.encode(new String(Character.toChars(codePoint)));
      return true;
    } catch (IOException | IllegalArgumentException exception) {
      return false;
    }
  }

  /** Draws text top to bottom and starts a new page whenever the current one is full. */
  private static final class PageWriter implements AutoCloseable {
    private final PDDocument document;
    private PDPageContentStream stream;
    private float cursorY;

    PageWriter(PDDocument document) throws IOException {
      this.document = document;
      newPage();
    }

    private void newPage() throws IOException {
      if (stream != null) {
        stream.close();
      }
      PDPage page = new PDPage(PDRectangle.LETTER);
      document.addPage(page);
      stream = new PDPageContentStream(document, page);
      cursorY = PAGE_HEIGHT - MARGIN;
    }

    /** Starts a new page unless at least the given height is still free. */
    void keepTogether(float height) throws IOException {
      if (cursorY - height < MARGIN) {
        newPage();
      }
    }

    void gap(float height) {
      cursorY -= height;
    }

    void heading(String title) throws IOException {
      gap(10f);
      keepTogether(HEADING_SIZE + 8f + 2 * BODY_LEADING);
      cursorY -= HEADING_SIZE;
      stream.beginText();
      stream.setFont(BOLD, HEADING_SIZE);
      stream.setNonStrokingColor(ACCENT);
      stream.setCharacterSpacing(1.2f);
      stream.newLineAtOffset(MARGIN, cursorY);
      stream.showText(safe(title.toUpperCase()));
      stream.setCharacterSpacing(0f);
      stream.endText();
      cursorY -= 4f;
      stream.setStrokingColor(RULE);
      stream.setLineWidth(0.8f);
      stream.moveTo(MARGIN, cursorY);
      stream.lineTo(PAGE_WIDTH - MARGIN, cursorY);
      stream.stroke();
      cursorY -= 4f;
    }

    void centered(String text, PDFont font, float size, Color color, float leading)
        throws IOException {
      keepTogether(leading);
      cursorY -= leading;
      String clean = safe(text);
      float x = MARGIN + Math.max(0f, (CONTENT_WIDTH - width(clean, font, size)) / 2f);
      draw(clean, font, size, color, x);
    }

    void titleRow(String title, String dates) throws IOException {
      keepTogether(BODY_LEADING);
      cursorY -= BODY_LEADING;
      String cleanDates = safe(dates);
      float datesWidth = cleanDates.isEmpty() ? 0f : width(cleanDates, REGULAR, DATE_SIZE);
      // Dates longer than a normal period go on their own line(s) under the title instead of
      // squeezing the title or running off the left of the page.
      boolean datesBeside = datesWidth <= CONTENT_WIDTH * MAX_DATES_SHARE;
      float titleWidth = CONTENT_WIDTH - (datesBeside && datesWidth > 0f ? datesWidth + 12f : 0f);
      List<String> titleLines = wrap(title, BOLD, TITLE_SIZE, titleWidth);
      if (datesBeside && !cleanDates.isEmpty()) {
        draw(cleanDates, REGULAR, DATE_SIZE, MUTED, PAGE_WIDTH - MARGIN - datesWidth);
      }
      for (int index = 0; index < titleLines.size(); index++) {
        if (index > 0) {
          keepTogether(BODY_LEADING);
          cursorY -= BODY_LEADING;
        }
        draw(titleLines.get(index), BOLD, TITLE_SIZE, TEXT, MARGIN);
      }
      if (!datesBeside) {
        for (String line : wrap(cleanDates, REGULAR, DATE_SIZE, CONTENT_WIDTH)) {
          keepTogether(BODY_LEADING);
          cursorY -= BODY_LEADING;
          draw(line, REGULAR, DATE_SIZE, MUTED, MARGIN);
        }
      }
    }

    void paragraph(String text, PDFont font, float size, Color color, float indent)
        throws IOException {
      for (String line : wrap(text, font, size, CONTENT_WIDTH - indent)) {
        line(line, font, size, color, indent);
      }
    }

    void line(String text, PDFont font, float size, Color color, float indent)
        throws IOException {
      keepTogether(BODY_LEADING);
      cursorY -= BODY_LEADING;
      draw(text, font, size, color, MARGIN + indent);
    }

    void bullet(String text) throws IOException {
      List<String> lines =
          wrap(text, REGULAR, BODY_SIZE, CONTENT_WIDTH - BULLET_TEXT_INDENT);
      for (int index = 0; index < lines.size(); index++) {
        keepTogether(BODY_LEADING);
        cursorY -= BODY_LEADING;
        if (index == 0) {
          draw(BULLET, REGULAR, BODY_SIZE, TEXT, MARGIN + BULLET_INDENT);
        }
        draw(lines.get(index), REGULAR, BODY_SIZE, TEXT, MARGIN + BULLET_TEXT_INDENT);
      }
    }

    private void draw(String text, PDFont font, float size, Color color, float x)
        throws IOException {
      stream.beginText();
      stream.setFont(font, size);
      stream.setNonStrokingColor(color);
      stream.newLineAtOffset(x, cursorY);
      stream.showText(safe(text));
      stream.endText();
    }

    @Override
    public void close() throws IOException {
      stream.close();
    }
  }
}
