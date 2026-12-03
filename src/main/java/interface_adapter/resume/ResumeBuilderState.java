package interface_adapter.resume;

/**
 * The State information representing the resume builder screen.
 */
public class ResumeBuilderState {

  private String name = "";
  private String experience = "";
  private String education = "";
  private String skills = "";
  private byte[] pdf;
  private String error = "";

  /** Creates an empty state. */
  public ResumeBuilderState() {
  }

  /**
   * Creates a defensive copy of another state.
   *
   * @param copy the state to copy
   */
  public ResumeBuilderState(ResumeBuilderState copy) {
    this.name = copy.name;
    this.experience = copy.experience;
    this.education = copy.education;
    this.skills = copy.skills;
    this.pdf = copy.pdf == null ? null : copy.pdf.clone();
    this.error = copy.error;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getExperience() {
    return experience;
  }

  public void setExperience(String experience) {
    this.experience = experience;
  }

  public String getEducation() {
    return education;
  }

  public void setEducation(String education) {
    this.education = education;
  }

  public String getSkills() {
    return skills;
  }

  public void setSkills(String skills) {
    this.skills = skills;
  }

  public byte[] getPdf() {
    return pdf == null ? null : pdf.clone();
  }

  public void setPdf(byte[] pdf) {
    this.pdf = pdf == null ? null : pdf.clone();
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }
}