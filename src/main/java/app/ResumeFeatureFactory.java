package app;

import data_access.PdfBoxPdfValidator;
import entity.User;
import interface_adapter.ViewManagerModel;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.ResumeBuilderViewModel;
import interface_adapter.resume.ResumeReviewPresenter;
import interface_adapter.resume.SavedResumeViewModel;
import interface_adapter.resume.create_resume.CreateResumeController;
import interface_adapter.resume.create_resume.CreateResumePresenter;
import interface_adapter.resume.delete_resume.DeleteResumeController;
import interface_adapter.resume.delete_resume.DeleteResumePresenter;
import interface_adapter.resume.import_resume.ImportResumeController;
import interface_adapter.resume.import_resume.ImportResumePresenter;
import interface_adapter.resume.view_resume.ViewResumeController;
import interface_adapter.resume.view_resume.ViewResumePresenter;
import use_case.resume.create_resume.CreateResumeDataAccessInterface;
import use_case.resume.create_resume.CreateResumeInteractor;
import use_case.resume.delete_resume.DeleteResumeDataAccessInterface;
import use_case.resume.delete_resume.DeleteResumeInteractor;
import use_case.resume.import_resume.ImportResumeDataAccessInterface;
import use_case.resume.import_resume.ImportResumeInteractor;
import use_case.resume.view_resume.ViewResumeDataAccessInterface;
import use_case.resume.view_resume.ViewResumeInteractor;
import view.CompletedResumeView;
import view.ResumeBuilderView;
import view.SavedResumeView;

/**
 * Factory for creating and connecting the Resume feature, including the navigation between its
 * three screens: saved resumes, the builder, and the review screen where a resume is saved.
 */
public class ResumeFeatureFactory {

  /** CardLayout name for the saved-resumes (home) screen. */
  public static final String SAVED_VIEW = SavedResumeViewModel.VIEW_NAME;
  /** CardLayout name for the resume builder screen. */
  public static final String BUILDER_VIEW = ResumeBuilderViewModel.VIEW_NAME;
  /** CardLayout name for the review screen. */
  public static final String COMPLETED_VIEW = CompletedResumeViewModel.VIEW_NAME;

  private final ResumeBuilderView resumeBuilderView;
  private final CompletedResumeView completedResumeView;
  private final SavedResumeView savedResumeView;

  private final ViewResumeController viewResumeController;

  /**
   * Builds the Resume feature and wires its navigation.
   *
   * @param viewManagerModel shared navigation state for the resume screens
   * @param resumeDataAccessObject the DAO to persist resumes with; each interactor below only
   *     sees its own narrow interface
   * @param owner the profile's user every resume created/imported here belongs to
   * @param <T> a DAO satisfying all four resume use cases' narrow DAO interfaces
   */
  public <T extends CreateResumeDataAccessInterface
      & ImportResumeDataAccessInterface
      & DeleteResumeDataAccessInterface
      & ViewResumeDataAccessInterface> ResumeFeatureFactory(
      ViewManagerModel viewManagerModel, T resumeDataAccessObject, User owner) {

    ResumeBuilderViewModel resumeBuilderViewModel = new ResumeBuilderViewModel();
    CompletedResumeViewModel completedResumeViewModel = new CompletedResumeViewModel();
    SavedResumeViewModel savedResumeViewModel = new SavedResumeViewModel();

    this.viewResumeController = new ViewResumeController(
        new ViewResumeInteractor(
            resumeDataAccessObject, new ViewResumePresenter(savedResumeViewModel), owner));

    resumeBuilderView = new ResumeBuilderView(resumeBuilderViewModel);
    completedResumeView = new CompletedResumeView(completedResumeViewModel);
    savedResumeView = new SavedResumeView(savedResumeViewModel);

    // Generate Resume and Import PDF only move the PDF to the review screen. Nothing is saved
    // until the student clicks Save Resume there, which runs the Create or Import use case.
    ResumeReviewPresenter reviewPresenter =
        new ResumeReviewPresenter(completedResumeViewModel, viewManagerModel);
    resumeBuilderView.setOnGenerate(reviewPresenter::showGenerated);
    resumeBuilderView.setOnImport(reviewPresenter::showImported);

    completedResumeView.setCreateResumeController(
        new CreateResumeController(
            new CreateResumeInteractor(
                resumeDataAccessObject,
                new CreateResumePresenter(
                    resumeBuilderViewModel, completedResumeViewModel, viewManagerModel),
                owner)));

    completedResumeView.setImportResumeController(
        new ImportResumeController(
            new ImportResumeInteractor(
                resumeDataAccessObject,
                new ImportResumePresenter(
                    resumeBuilderViewModel, completedResumeViewModel, viewManagerModel),
                owner,
                new PdfBoxPdfValidator())));

    savedResumeView.setDeleteResumeController(
        new DeleteResumeController(
            new DeleteResumeInteractor(
                resumeDataAccessObject, new DeleteResumePresenter(savedResumeViewModel), owner)));

    savedResumeView.setOnOpenBuilder(() -> goTo(viewManagerModel, BUILDER_VIEW));
    resumeBuilderView.setOnBack(() -> goTo(viewManagerModel, SAVED_VIEW));
    completedResumeView.setOnBack(() -> goTo(viewManagerModel, BUILDER_VIEW));

    // Re-read the saved list whenever it is shown, so it reflects saves made elsewhere.
    viewManagerModel.addPropertyChangeListener(event -> {
      if (SAVED_VIEW.equals(viewManagerModel.getState())) {
        viewResumeController.execute();
      }
    });
  }

  private static void goTo(ViewManagerModel viewManagerModel, String viewName) {
    viewManagerModel.setState(viewName);
    viewManagerModel.firePropertyChanged();
  }

  public ResumeBuilderView getResumeBuilderView() {
    return resumeBuilderView;
  }

  public CompletedResumeView getCompletedResumeView() {
    return completedResumeView;
  }

  public SavedResumeView getSavedResumeView() {
    return savedResumeView;
  }

  public ViewResumeController getViewResumeController() {
    return viewResumeController;
  }
}
