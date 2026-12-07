package interface_adapter.resume;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Everything the student has typed into the resume builder. A draft lives only in memory; nothing
 * is written to disk until the student confirms the generated PDF with Save Resume.
 */
public final class ResumeDraft {

  private final ContactInfo contact;
  private final String summary;
  private final List<ExperienceEntry> experience;
  private final List<EducationEntry> education;
  private final String skills;
  private final List<CertificationEntry> certifications;

  /**
   * Creates a draft. Null values are treated as blank, and the lists are copied.
   *
   * @param contact the resume header
   * @param summary a short professional summary
   * @param experience jobs and roles, most relevant first
   * @param education schools and programs
   * @param skills skills separated by commas or new lines
   * @param certifications certifications, licenses or courses
   */
  public ResumeDraft(
      ContactInfo contact,
      String summary,
      List<ExperienceEntry> experience,
      List<EducationEntry> education,
      String skills,
      List<CertificationEntry> certifications) {
    this.contact = contact == null ? ContactInfo.empty() : contact;
    this.summary = ResumeText.clean(summary);
    this.experience = copy(experience);
    this.education = copy(education);
    this.skills = ResumeText.clean(skills);
    this.certifications = copy(certifications);
  }

  /** Returns a draft with nothing filled in. */
  public static ResumeDraft empty() {
    return new ResumeDraft(ContactInfo.empty(), "", List.of(), List.of(), "", List.of());
  }

  private static <T> List<T> copy(List<T> items) {
    return items == null ? List.of() : List.copyOf(items);
  }

  public ContactInfo getContact() {
    return contact;
  }

  public String getSummary() {
    return summary;
  }

  public List<ExperienceEntry> getExperience() {
    return experience;
  }

  public List<EducationEntry> getEducation() {
    return education;
  }

  public String getSkills() {
    return skills;
  }

  public List<CertificationEntry> getCertifications() {
    return certifications;
  }

  /** Returns each skill, split on commas, semicolons or new lines. */
  public List<String> getSkillList() {
    return ResumeText.items(skills, "[,;\\r\\n]+");
  }

  /** Returns the experience entries that have at least one field filled in. */
  public List<ExperienceEntry> getFilledExperience() {
    List<ExperienceEntry> filled = new ArrayList<>();
    for (ExperienceEntry entry : experience) {
      if (!entry.isBlank()) {
        filled.add(entry);
      }
    }
    return filled;
  }

  /** Returns the education entries that have at least one field filled in. */
  public List<EducationEntry> getFilledEducation() {
    List<EducationEntry> filled = new ArrayList<>();
    for (EducationEntry entry : education) {
      if (!entry.isBlank()) {
        filled.add(entry);
      }
    }
    return filled;
  }

  /** Returns the certifications that have at least one field filled in. */
  public List<CertificationEntry> getFilledCertifications() {
    List<CertificationEntry> filled = new ArrayList<>();
    for (CertificationEntry entry : certifications) {
      if (!entry.isBlank()) {
        filled.add(entry);
      }
    }
    return filled;
  }

  /** Reports whether the student has not typed anything yet. */
  public boolean isBlank() {
    return contact.isBlank()
        && summary.isEmpty()
        && skills.isEmpty()
        && getFilledExperience().isEmpty()
        && getFilledEducation().isEmpty()
        && getFilledCertifications().isEmpty();
  }

  /**
   * Suggests a name for saving this resume, such as "Ann Lee Resume".
   *
   * @return a suggested resume name, never blank
   */
  public String suggestedResumeName() {
    String fullName = contact.getFullName();
    return fullName.isEmpty() ? "My Resume" : fullName + " Resume";
  }

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof ResumeDraft)) {
      return false;
    }
    ResumeDraft that = (ResumeDraft) other;
    return contact.equals(that.contact)
        && summary.equals(that.summary)
        && experience.equals(that.experience)
        && education.equals(that.education)
        && skills.equals(that.skills)
        && certifications.equals(that.certifications);
  }

  @Override
  public int hashCode() {
    return Objects.hash(contact, summary, experience, education, skills, certifications);
  }
}
