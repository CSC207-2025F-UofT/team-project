package use_case.resume.create_resume;

import java.time.LocalDate;

/**
 * Stores the output data for creating a resume.
 */
public class CreateResumeOutputData {

  private final String id;
  private final String name;
  private final LocalDate date;

  /**
   * Constructs the output data.
   *
   * @param id the id of the generated resume
   * @param name the name of the generated resume
   * @param date the date it was generated
   */
  public CreateResumeOutputData(String id, String name, LocalDate date) {
    this.id = id;
    this.name = name;
    this.date = date;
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
}
