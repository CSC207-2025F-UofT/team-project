package interface_adapter.resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResumeDraftTest {
  private static final ContactInfo ANN =
      new ContactInfo(" Ann Lee ", "ann@example.com", "", "Toronto, ON", null);

  @Test
  void emptyDraftIsBlankAndSuggestsGenericName() {
    ResumeDraft draft = ResumeDraft.empty();

    assertTrue(draft.isBlank());
    assertEquals("My Resume", draft.suggestedResumeName());
  }

  @Test
  void blankEntriesDoNotCountAsContent() {
    ResumeDraft draft = new ResumeDraft(ContactInfo.empty(), " ",
        List.of(new ExperienceEntry("", "", "", "", "")),
        List.of(new EducationEntry(null, null, null, null)),
        "", List.of(new CertificationEntry("", "", "", "")));

    assertTrue(draft.isBlank());
    assertTrue(draft.getFilledExperience().isEmpty());
    assertTrue(draft.getFilledEducation().isEmpty());
    assertTrue(draft.getFilledCertifications().isEmpty());
  }

  @Test
  void contactIsTrimmedAndListsOnlyFilledWaysToReach() {
    assertEquals("Ann Lee", ANN.getFullName());
    assertEquals(List.of("ann@example.com", "Toronto, ON"), ANN.getContactLines());
    assertFalse(ANN.isBlank());
  }

  @Test
  void suggestsNameFromFullName() {
    ResumeDraft draft = new ResumeDraft(ANN, "", null, null, "", null);

    assertEquals("Ann Lee Resume", draft.suggestedResumeName());
  }

  @Test
  void splitsSkillsOnCommasSemicolonsAndNewLines() {
    ResumeDraft draft =
        new ResumeDraft(ANN, "", null, null, "Java, Python;SQL\n\n- Git\n", null);

    assertEquals(List.of("Java", "Python", "SQL", "Git"), draft.getSkillList());
  }

  @Test
  void highlightsDropBlankLinesAndBulletMarkers() {
    ExperienceEntry entry = new ExperienceEntry("Intern", "Acme", "May 2025", "",
        "• Built a dashboard\n\n- Cut load time by 40%\n* Wrote tests");

    assertEquals(
        List.of("Built a dashboard", "Cut load time by 40%", "Wrote tests"),
        entry.getHighlightList());
  }

  @Test
  void listsAreCopiedAndUnmodifiable() {
    List<EducationEntry> education = new ArrayList<>();
    education.add(new EducationEntry("UofT", "BSc", "2023", "2027"));
    ResumeDraft draft = new ResumeDraft(ANN, "", null, education, "", null);
    education.clear();

    assertEquals(1, draft.getEducation().size());
    boolean unmodifiable;
    try {
      draft.getEducation().clear();
      unmodifiable = false;
    } catch (UnsupportedOperationException expected) {
      unmodifiable = true;
    }
    assertTrue(unmodifiable);
  }

  @Test
  void equalDraftsCompareEqual() {
    ResumeDraft first = new ResumeDraft(ANN, "Hi",
        List.of(new ExperienceEntry("Intern", "Acme", "2025", "", "Did things")),
        List.of(new EducationEntry("UofT", "BSc", "2023", "2027")), "Java",
        List.of(new CertificationEntry("AWS", "Cloud", "2025", "2028")));
    ResumeDraft second = new ResumeDraft(ANN, "Hi",
        List.of(new ExperienceEntry("Intern", "Acme", "2025", "", "Did things")),
        List.of(new EducationEntry("UofT", "BSc", "2023", "2027")), "Java",
        List.of(new CertificationEntry("AWS", "Cloud", "2025", "2028")));

    assertEquals(first, second);
    assertEquals(first.hashCode(), second.hashCode());
    assertNotEquals(first, new ResumeDraft(ANN, "Bye", null, null, "Java", null));
    assertNotEquals(first, "not a draft");
  }

  @Test
  void entriesKeepWhatWasTypedAndCompareByValue() {
    ExperienceEntry job = new ExperienceEntry("Intern", "Acme", "2025", "", "Did things");
    ResumeDraft draft = new ResumeDraft(ANN, "", List.of(job), null, "",
        List.of(new CertificationEntry("AWS", "", "", "")));

    assertEquals("Did things", job.getHighlights());
    assertEquals(List.of(job), draft.getExperience());
    assertEquals(1, draft.getCertifications().size());
    assertNotEquals(job, "Intern");
    assertNotEquals(new EducationEntry("UofT", "", "", ""), "UofT");
    assertNotEquals(new CertificationEntry("AWS", "", "", ""), "AWS");
    assertNotEquals(ANN, "Ann Lee");
    assertEquals(ANN, new ContactInfo("Ann Lee", "ann@example.com", "", "Toronto, ON", ""));
    assertEquals(ANN.hashCode(),
        new ContactInfo("Ann Lee", "ann@example.com", "", "Toronto, ON", "").hashCode());
  }
}
