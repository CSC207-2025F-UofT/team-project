package interface_adapter.resume;

/**
 * The State information representing the resume builder screen: the in-memory draft the student
 * is editing and any message to show them.
 */
public class ResumeBuilderState {

  private ResumeDraft draft = ResumeDraft.empty();
  private String error = "";

  /** Creates an empty state. */
  public ResumeBuilderState() {
  }

  /**
   * Creates a copy of another state. Drafts are immutable, so they can be shared.
   *
   * @param copy the state to copy
   */
  public ResumeBuilderState(ResumeBuilderState copy) {
    this.draft = copy.draft;
    this.error = copy.error;
  }

  public ResumeDraft getDraft() {
    return draft;
  }

  public void setDraft(ResumeDraft draft) {
    this.draft = draft == null ? ResumeDraft.empty() : draft;
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error == null ? "" : error;
  }
}
