package use_case.resume.delete_resume;

/**
 * Stores the output data for deleting a resume.
 */
public class DeleteResumeOutputData {

  private final String id;

  /**
   * Constructs the output data.
   *
   * @param id the id of the deleted resume
   */
  public DeleteResumeOutputData(String id) {
    this.id = id;
  }

  public String getId() {
    return id;
  }
}
