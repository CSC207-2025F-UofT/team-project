package interface_adapter.resume.view_resume;

import interface_adapter.resume.SavedResumeRow;
import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import use_case.resume.view_resume.ResumeSummary;
import use_case.resume.view_resume.ViewResumeOutputBoundary;
import use_case.resume.view_resume.ViewResumeOutputData;

/**
 * Presenter for the View Resume use case.
 */
public class ViewResumePresenter implements ViewResumeOutputBoundary {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

  private final SavedResumeViewModel savedResumeViewModel;

  /**
   * Constructs the presenter.
   *
   * @param savedResumeViewModel the view model to update with resumes
   */
  public ViewResumePresenter(SavedResumeViewModel savedResumeViewModel) {
    this.savedResumeViewModel = savedResumeViewModel;
  }

  @Override
  public void prepareSuccessView(ViewResumeOutputData outputData) {

    SavedResumeState state = new SavedResumeState();

    List<SavedResumeRow> rows = new ArrayList<>();
    for (ResumeSummary resume : outputData.getResumes()) {
      rows.add(new SavedResumeRow(resume.getId(), resume.getName(),
          DATE_FORMAT.format(resume.getDate()), resume.getPdf()));
    }
    state.setResumes(rows);
    state.setError("");

    savedResumeViewModel.setState(state);
    savedResumeViewModel.notifyListeners();
  }

  @Override
  public void prepareFailView(String error) {
    // Keep whatever list is already showing rather than presenting an unreadable file as empty.
    SavedResumeState state = new SavedResumeState(savedResumeViewModel.getState());
    state.setError(error);

    savedResumeViewModel.setState(state);
    savedResumeViewModel.notifyListeners();
  }
}
