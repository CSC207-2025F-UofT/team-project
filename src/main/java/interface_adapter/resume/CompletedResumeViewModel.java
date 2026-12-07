package interface_adapter.resume;

/** The View Model for the review screen shown before a resume is saved. */
public class CompletedResumeViewModel extends ResumeViewModel<CompletedResumeState> {

  /** CardLayout name of the review screen. */
  public static final String VIEW_NAME = "completed resume";
  public static final String TITLE_LABEL = "Review Your Resume";
  public static final String NAME_LABEL = "Resume name";
  public static final String VIEW_BUTTON_LABEL = "View PDF";
  public static final String SAVE_BUTTON_LABEL = "Save Resume";
  public static final String BACK_BUTTON_LABEL = "Back";

  /** Creates the view model with an empty state. */
  public CompletedResumeViewModel() {
    super(new CompletedResumeState());
  }
}
