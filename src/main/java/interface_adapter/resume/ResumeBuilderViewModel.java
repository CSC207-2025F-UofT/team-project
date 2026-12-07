package interface_adapter.resume;

/** The View Model for the resume builder screen. */
public class ResumeBuilderViewModel extends ResumeViewModel<ResumeBuilderState> {

  /** CardLayout name of the builder screen. */
  public static final String VIEW_NAME = "resume builder";
  public static final String TITLE_LABEL = "Resume Builder";
  public static final String FULL_NAME_LABEL = "Full name";
  public static final String GENERATE_BUTTON_LABEL = "Generate Resume";
  public static final String IMPORT_BUTTON_LABEL = "Import PDF";
  public static final String BACK_BUTTON_LABEL = "Back";

  /** Creates the view model with an empty state. */
  public ResumeBuilderViewModel() {
    super(new ResumeBuilderState());
  }
}
