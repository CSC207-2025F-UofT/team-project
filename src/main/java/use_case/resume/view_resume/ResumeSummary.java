package use_case.resume.view_resume;

import java.time.LocalDate;

/** What the saved resumes list needs to know about one resume, without exposing the entity. */
public final class ResumeSummary {

  private final String id;
  private final String name;
  private final LocalDate date;
  private final byte[] pdf;

  /**
   * Creates the summary.
   *
   * @param id the resume's id
   * @param name the name the student gave it
   * @param date when it was saved
   * @param pdf the PDF, so the student can open it
   */
  public ResumeSummary(String id, String name, LocalDate date, byte[] pdf) {
    this.id = id;
    this.name = name;
    this.date = date;
    this.pdf = pdf.clone();
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public LocalDate getDate() {
    return date;
  }

  public byte[] getPdf() {
    return pdf.clone();
  }
}
