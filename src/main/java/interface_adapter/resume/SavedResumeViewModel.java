package interface_adapter.resume;

/** The View Model for the saved resumes screen. */
public class SavedResumeViewModel extends ResumeViewModel<SavedResumeState> {

  /** CardLayout name of the saved resumes screen. */
  public static final String VIEW_NAME = "saved resumes";
  public static final String TITLE_LABEL = "Saved Resumes";
  public static final String VIEW_BUTTON_LABEL = "View PDF";
  public static final String DELETE_BUTTON_LABEL = "Delete";
  public static final String BUILDER_BUTTON_LABEL = "Resume Builder";

  /** Creates the view model with an empty state. */
  public SavedResumeViewModel() {
    super(new SavedResumeState());
  }
}
