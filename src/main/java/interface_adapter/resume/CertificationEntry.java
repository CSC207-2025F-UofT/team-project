package interface_adapter.resume;

import java.util.Objects;

/** One certification, license or course on a resume. */
public final class CertificationEntry {

  private final String name;
  private final String description;
  private final String startDate;
  private final String endDate;

  /**
   * Creates the entry. Null values are treated as blank.
   *
   * @param name the certification's name
   * @param description who issued it or what it covers
   * @param startDate when it was earned
   * @param endDate when it expires; blank when it does not expire
   */
  public CertificationEntry(String name, String description, String startDate, String endDate) {
    this.name = ResumeText.clean(name);
    this.description = ResumeText.clean(description);
    this.startDate = ResumeText.clean(startDate);
    this.endDate = ResumeText.clean(endDate);
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public String getStartDate() {
    return startDate;
  }

  public String getEndDate() {
    return endDate;
  }

  /** Reports whether the student has not filled in anything for this entry. */
  public boolean isBlank() {
    return name.isEmpty() && description.isEmpty() && startDate.isEmpty() && endDate.isEmpty();
  }

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof CertificationEntry)) {
      return false;
    }
    CertificationEntry that = (CertificationEntry) other;
    return name.equals(that.name)
        && description.equals(that.description)
        && startDate.equals(that.startDate)
        && endDate.equals(that.endDate);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, description, startDate, endDate);
  }
}
