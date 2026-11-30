package interface_adapter.resume;

import java.time.LocalDate;

/**
 * The State information representing a completed resume.
 */
public class CompletedResumeState {

  private String id = "";
  private String name = "";
  private LocalDate date;
  private byte[] pdf;
  private String error = "";

  /** Creates an empty state. */
  public CompletedResumeState() {
  }

  /**
   * Creates a defensive copy of another state.
   *
   * @param copy the state to copy
   */
  public CompletedResumeState(CompletedResumeState copy) {
    this.id = copy.id;
    this.name = copy.name;
    this.date = copy.date;
    this.pdf = copy.pdf == null ? null : copy.pdf.clone();
    this.error = copy.error;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public LocalDate getDate() {
    return date;
  }

  public void setDate(LocalDate date) {
    this.date = date;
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
