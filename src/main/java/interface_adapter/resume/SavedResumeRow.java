package interface_adapter.resume;

import java.util.Objects;

/** One card in the saved resumes list, already formatted for display. */
public final class SavedResumeRow {

  private final String id;
  private final String name;
  private final String date;
  private final byte[] pdf;

  /**
   * Creates the row.
   *
   * @param id the resume's id, used to delete it
   * @param name the resume's name
   * @param date the saved date, formatted for display
   * @param pdf the PDF, so the student can open it
   */
  public SavedResumeRow(String id, String name, String date, byte[] pdf) {
    this.id = Objects.requireNonNull(id);
    this.name = Objects.requireNonNull(name);
    this.date = Objects.requireNonNull(date);
    this.pdf = pdf.clone();
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDate() {
    return date;
  }

  public byte[] getPdf() {
    return pdf.clone();
  }
}
