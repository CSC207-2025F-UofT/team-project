package interface_adapter.resume;

import java.util.List;
import java.util.Objects;

/** One job, internship or volunteer role on a resume. */
public final class ExperienceEntry {

  private final String position;
  private final String company;
  private final String startDate;
  private final String endDate;
  private final String highlights;

  /**
   * Creates the entry. Null values are treated as blank.
   *
   * @param position the job title
   * @param company the employer or organization
   * @param startDate when the role started, for example "May 2025"
   * @param endDate when it ended; blank means the role is ongoing
   * @param highlights what the student did, one item per line
   */
  public ExperienceEntry(
      String position, String company, String startDate, String endDate, String highlights) {
    this.position = ResumeText.clean(position);
    this.company = ResumeText.clean(company);
    this.startDate = ResumeText.clean(startDate);
    this.endDate = ResumeText.clean(endDate);
    this.highlights = ResumeText.clean(highlights);
  }

  public String getPosition() {
    return position;
  }

  public String getCompany() {
    return company;
  }

  public String getStartDate() {
    return startDate;
  }

  public String getEndDate() {
    return endDate;
  }

  public String getHighlights() {
    return highlights;
  }

  /** Returns each non-blank line of the highlights, without any leading bullet markers. */
  public List<String> getHighlightList() {
    return ResumeText.items(highlights, "\\r?\\n");
  }

  /** Reports whether the student has not filled in anything for this entry. */
  public boolean isBlank() {
    return position.isEmpty() && company.isEmpty() && startDate.isEmpty() && endDate.isEmpty()
        && highlights.isEmpty();
  }

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof ExperienceEntry)) {
      return false;
    }
    ExperienceEntry that = (ExperienceEntry) other;
    return position.equals(that.position)
        && company.equals(that.company)
        && startDate.equals(that.startDate)
        && endDate.equals(that.endDate)
        && highlights.equals(that.highlights);
  }

  @Override
  public int hashCode() {
    return Objects.hash(position, company, startDate, endDate, highlights);
  }
}
