package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.resume.CertificationEntry;
import interface_adapter.resume.ContactInfo;
import interface_adapter.resume.EducationEntry;
import interface_adapter.resume.ExperienceEntry;
import interface_adapter.resume.ResumeDraft;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.junit.jupiter.api.Test;

class SimpleResumePdfRendererTest {
  private static final ContactInfo ANN = new ContactInfo(
      "Ann Lee", "ann@example.com", "416-555-0100", "Toronto, ON", "linkedin.com/in/annlee");

  private static String text(byte[] pdf) throws IOException {
    try (PDDocument document = PDDocument.load(pdf)) {
      return new PDFTextStripper().getText(document);
    }
  }

  /** The page's right margin: 612 points wide with 50-point margins. */
  private static final float RIGHT_MARGIN = 562f;

  /** How far right any letter on any page reaches, in PDF points. */
  private static float rightmostLetter(byte[] pdf) throws IOException {
    float[] rightmost = {0f};
    PDFTextStripper stripper = new PDFTextStripper() {
      @Override
      protected void writeString(String text, List<TextPosition> positions) throws IOException {
        for (TextPosition position : positions) {
          rightmost[0] = Math.max(rightmost[0],
              position.getXDirAdj() + position.getWidthDirAdj());
        }
        super.writeString(text, positions);
      }
    };
    try (PDDocument document = PDDocument.load(pdf)) {
      stripper.getText(document);
    }
    return rightmost[0];
  }

  private static String longUrl() {
    StringBuilder url = new StringBuilder("https://portfolio.example.com/");
    while (url.length() < 163) {
      url.append("projects/");
    }
    return url.substring(0, 163);
  }

  @Test
  void rendersEverySectionInOrder() throws IOException {
    ResumeDraft draft = new ResumeDraft(ANN, "Second-year CS student who likes data.",
        List.of(new ExperienceEntry("Software Intern", "Acme Corp", "May 2025", "Aug 2025",
            "Built a reporting dashboard\nWrote unit tests")),
        List.of(new EducationEntry("University of Toronto", "BSc, Computer Science",
            "Sep 2023", "Apr 2027")),
        "Java, Python, SQL",
        List.of(new CertificationEntry("AWS Cloud Practitioner", "Amazon Web Services",
            "Jan 2026", "")));

    byte[] pdf = SimpleResumePdfRenderer.render(draft);

    assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));
    String text = text(pdf);
    for (String expected : List.of("Ann Lee", "ann@example.com", "416-555-0100",
        "Toronto, ON", "linkedin.com/in/annlee", "SUMMARY", "Second-year CS student",
        "EXPERIENCE", "Software Intern", "Acme Corp", "May 2025 – Aug 2025",
        "Built a reporting dashboard", "Wrote unit tests", "EDUCATION",
        "University of Toronto", "BSc, Computer Science", "Sep 2023 – Apr 2027", "SKILLS",
        "Java", "Python", "SQL", "CERTIFICATIONS", "AWS Cloud Practitioner",
        "Amazon Web Services", "Jan 2026")) {
      assertTrue(text.contains(expected), "missing " + expected + " in:\n" + text);
    }
    assertTrue(text.indexOf("SUMMARY") < text.indexOf("EXPERIENCE"));
    assertTrue(text.indexOf("EXPERIENCE") < text.indexOf("EDUCATION"));
    assertTrue(text.indexOf("EDUCATION") < text.indexOf("SKILLS"));
    assertTrue(text.indexOf("SKILLS") < text.indexOf("CERTIFICATIONS"));
    assertFalse(text.contains("Jan 2026 – Present"));
  }

  @Test
  void leavesOutBlankSectionsAndUsesPlaceholderName() throws IOException {
    ResumeDraft draft = new ResumeDraft(ContactInfo.empty(), "",
        List.of(new ExperienceEntry("", "", "", "", "")), null, "Java", null);

    String text = text(SimpleResumePdfRenderer.render(draft));

    assertTrue(text.contains(SimpleResumePdfRenderer.NAME_PLACEHOLDER));
    assertTrue(text.contains("SKILLS"));
    assertFalse(text.contains("SUMMARY"));
    assertFalse(text.contains("EXPERIENCE"));
    assertFalse(text.contains("EDUCATION"));
    assertFalse(text.contains("CERTIFICATIONS"));
  }

  @Test
  void nullDraftStillProducesPdf() throws IOException {
    try (PDDocument document = PDDocument.load(SimpleResumePdfRenderer.render(null))) {
      assertEquals(1, document.getNumberOfPages());
    }
  }

  @Test
  void longResumesContinueOnNewPage() throws IOException {
    List<ExperienceEntry> jobs = new ArrayList<>();
    for (int index = 1; index <= 12; index++) {
      jobs.add(new ExperienceEntry("Role " + index, "Company " + index, "2020", "2021",
          "First thing I did that was useful\nSecond thing\nThird thing\nFourth thing"));
    }
    byte[] pdf = SimpleResumePdfRenderer.render(
        new ResumeDraft(ANN, "", jobs, null, "", null));

    try (PDDocument document = PDDocument.load(pdf)) {
      assertTrue(document.getNumberOfPages() >= 2);
    }
    assertTrue(text(pdf).contains("Role 12"));
  }

  @Test
  void wrapsLongLinesAndKeepsEveryWord() throws IOException {
    String longLine = "Designed and shipped a feature that " + "really ".repeat(40) + "mattered";
    ResumeDraft draft = new ResumeDraft(ANN, longLine, null, null,
        "Supercalifragilisticexpialidocious".repeat(6), null);

    String text = text(SimpleResumePdfRenderer.render(draft));

    assertTrue(text.contains("mattered"));
    assertTrue(text.replace("\n", "").replace("\r", "").contains("Supercalifragilistic"));
  }

  @Test
  void veryLongWordIsSplitQuicklyWithoutLosingLetters() throws IOException {
    String longLink = "https://example.com/" + "abcdefghij".repeat(2000);
    long start = System.nanoTime();

    String text = text(SimpleResumePdfRenderer.render(
        new ResumeDraft(ANN, longLink, null, null, "", null)));

    assertTrue((System.nanoTime() - start) / 1_000_000 < 5000, "rendering took too long");
    assertTrue(text.replaceAll("\\s", "").contains(longLink));
  }

  @Test
  void replacesCharactersTheFontCannotDraw() throws IOException {
    ResumeDraft draft = new ResumeDraft(
        new ContactInfo("Zoë Chen 陈", "", "", "", ""), "Loves coding 🚀\ttabs", null, null,
        "", null);

    String text = text(SimpleResumePdfRenderer.render(draft));

    assertTrue(text.contains("Zoë Chen ?"));
    assertTrue(text.contains("Loves coding ?"));
  }

  @Test
  void formatsPeriods() {
    assertEquals("Sep 2023 – Apr 2027", SimpleResumePdfRenderer.period("Sep 2023", "Apr 2027"));
    assertEquals("May 2025 – Present", SimpleResumePdfRenderer.period("May 2025", " "));
    assertEquals("2027", SimpleResumePdfRenderer.period("", "2027"));
    assertEquals("", SimpleResumePdfRenderer.period(null, null));
  }

  @Test
  void spacesOutRepeatedEntriesAndShowsCertificationPeriods() throws IOException {
    ResumeDraft draft = new ResumeDraft(ANN, "", null,
        List.of(new EducationEntry("UofT", "BSc", "2023", "2027"),
            new EducationEntry("Seneca", "", "2021", "2023")),
        "",
        List.of(new CertificationEntry("AWS", "Cloud", "Jan 2026", "Jan 2029"),
            new CertificationEntry("", "Only a description", "", "")));

    String text = text(SimpleResumePdfRenderer.render(draft));

    assertTrue(text.contains("Seneca"));
    assertTrue(text.contains("Jan 2026 – Jan 2029"));
    assertTrue(text.contains("Only a description"));
  }

  @Test
  void manySkillsWrapOntoSeveralLines() throws IOException {
    List<String> skills = new ArrayList<>();
    for (int index = 1; index <= 40; index++) {
      skills.add("Skill" + index);
    }
    ResumeDraft draft = new ResumeDraft(ANN, "", null, null, String.join(", ", skills), null);

    String text = text(SimpleResumePdfRenderer.render(draft));

    assertTrue(text.contains("Skill1 "));
    assertTrue(text.contains("Skill40"));
    assertTrue(text.substring(text.indexOf("Skill1 "), text.indexOf("Skill40")).contains("\n"));
  }

  @Test
  void keepsLineBreaksAndSkipsExtraSpacesInParagraphs() throws IOException {
    ResumeDraft draft = new ResumeDraft(ANN, "  First   line\r\n\n  Second line  ", null, null,
        "", null);

    String text = text(SimpleResumePdfRenderer.render(draft));

    assertTrue(text.contains("First line"));
    assertTrue(text.contains("Second line"));
  }

  @Test
  void longTitlesWrapBesideTheDates() throws IOException {
    String title = "Senior Associate Software Developer in Test and Release Engineering "
        + "for the Platform Reliability Group";
    ResumeDraft draft = new ResumeDraft(ANN, "",
        List.of(new ExperienceEntry(title, "Acme", "May 2025", "Aug 2025", "")), null, "", null);

    String text = text(SimpleResumePdfRenderer.render(draft));

    assertTrue(text.contains("Platform Reliability Group"));
    assertTrue(text.contains("May 2025 – Aug 2025"));
  }

  @Test
  void cleansTextForTheBuiltInFonts() {
    assertEquals("", SimpleResumePdfRenderer.safe(null));
    assertEquals("a bc\nd", SimpleResumePdfRenderer.safe("a\tb\u0007c\nd"));
    assertEquals("AnnLee", SimpleResumePdfRenderer.safe("Ann\u200bLee"));
    assertEquals("??", SimpleResumePdfRenderer.safe("李明"));
  }

  @Test
  void longContactEntriesWrapInsteadOfRunningOffThePage() throws IOException {
    String url = longUrl();
    byte[] pdf = SimpleResumePdfRenderer.render(new ResumeDraft(
        new ContactInfo("Ann Lee", "ann@example.com", "416-555-0100", "Toronto, ON", url),
        "", null, null, "", null));

    assertTrue(rightmostLetter(pdf) <= RIGHT_MARGIN + 1f, "the link runs past the margin");
    assertTrue(text(pdf).replaceAll("\\s", "").contains(url), "part of the link is missing");
  }

  @Test
  void longNamesDatesAndSkillsStayOnThePage() throws IOException {
    String longWord = "Supercalifragilisticexpialidocious".repeat(4);
    byte[] pdf = SimpleResumePdfRenderer.render(new ResumeDraft(
        new ContactInfo("Alexandria Catherine Montgomery-Fitzwilliam " + longWord, "", "", "", ""),
        "", List.of(new ExperienceEntry("Assistant", "Lab",
            "Summer term between second and third year of undergraduate studies", "", "")),
        null, String.join(", ", Collections.nCopies(3, longWord)), null));

    assertTrue(rightmostLetter(pdf) <= RIGHT_MARGIN + 1f, "text runs past the margin");
    assertTrue(text(pdf).contains("undergraduate studies"), "the dates are missing");
  }

  @Test
  void findsCharactersThePdfCannotDrawInEveryField() {
    ResumeDraft draft = new ResumeDraft(
        new ContactInfo("李明", "", "", "", "😀.dev"),
        "Résumé with accents is fine: José Müller, naïve café.",
        List.of(new ExperienceEntry("Intern", "株式会社", "", "", "")),
        List.of(new EducationEntry("서울대학교", "", "", "")),
        "Java",
        List.of(new CertificationEntry("Cert", "مرحبا", "", "")));

    assertEquals(List.of("李", "明", "😀", "株", "式", "会", "社", "서", "울", "대", "학", "교",
        "م", "ر", "ح", "ب", "ا"), SimpleResumePdfRenderer.unsupportedCharacters(draft));
  }

  @Test
  void drawableAndInvisibleCharactersAreNotReported() {
    ResumeDraft draft = new ResumeDraft(
        new ContactInfo("Zoë Ann\u200bLee", "", "", "", ""),
        "Tab\there\nnew line – “quotes” • €5", null, null, "", null);

    assertTrue(SimpleResumePdfRenderer.unsupportedCharacters(draft).isEmpty());
    assertTrue(SimpleResumePdfRenderer.unsupportedCharacters(null).isEmpty());
  }
}
