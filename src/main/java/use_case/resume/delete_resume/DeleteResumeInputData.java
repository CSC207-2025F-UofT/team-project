package use_case.resume.delete_resume;

/**
 * Stores the input data for deleting a resume.
 */
public class DeleteResumeInputData {

  private final String id;

  /**
   * Constructs the input data.
   *
   * @param id the id of the resume to delete
   */
  public DeleteResumeInputData(String id) {
    this.id = id;
  }

  public String getId() {
    return id;
  }
}