package interface_adapter.resume;

import java.util.ArrayList;
import java.util.List;

/**
 * The State information representing the saved resumes screen.
 */
public class SavedResumeState {

  private List<SavedResumeRow> resumes = new ArrayList<>();
  private String error = "";

  /** Creates an empty state. */
  public SavedResumeState() {
  }

  /**
   * Creates a defensive copy of another state.
   *
   * @param copy the state to copy
   */
  public SavedResumeState(SavedResumeState copy) {
    this.resumes = new ArrayList<>(copy.resumes);
    this.error = copy.error;
  }

  public List<SavedResumeRow> getResumes() {
    return new ArrayList<>(resumes);
  }

  public void setResumes(List<SavedResumeRow> resumes) {
    this.resumes = new ArrayList<>(resumes);
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }
}
