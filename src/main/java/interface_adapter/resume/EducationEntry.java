package interface_adapter.resume;

import java.util.Objects;

/** One school or program on a resume. */
public final class EducationEntry {

  private final String school;
  private final String program;
  private final String startDate;
  private final String endDate;

  /**
   * Creates the entry. Null values are treated as blank.
   *
   * @param school the university, college or school
   * @param program the degree and major, for example "BSc, Computer Science"
   * @param startDate when the program started
   * @param endDate when it ended or is expected to end; blank means ongoing
   */
  public EducationEntry(String school, String program, String startDate, String endDate) {
    this.school = ResumeText.clean(school);
    this.program = ResumeText.clean(program);
    this.startDate = ResumeText.clean(startDate);
    this.endDate = ResumeText.clean(endDate);
  }

  public String getSchool() {
    return school;
  }

  public String getProgram() {
    return program;
  }

  public String getStartDate() {
    return startDate;
  }

  public String getEndDate() {
    return endDate;
  }

  /** Reports whether the student has not filled in anything for this entry. */
  public boolean isBlank() {
    return school.isEmpty() && program.isEmpty() && startDate.isEmpty() && endDate.isEmpty();
  }

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof EducationEntry)) {
      return false;
    }
    EducationEntry that = (EducationEntry) other;
    return school.equals(that.school)
        && program.equals(that.program)
        && startDate.equals(that.startDate)
        && endDate.equals(that.endDate);
  }

  @Override
  public int hashCode() {
    return Objects.hash(school, program, startDate, endDate);
  }
}
