package use_case.open_settings;

/**
 * The Open Settings Interactor.
 */
public class OpenSettingsInteractor implements OpenSettingsInputBoundary {
  private final OpenSettingsOutputBoundary presenter;

  /**
   * Constructs an OpenSettingsInteractor with the given presenter.
   *
   * @param presenter the output boundary used to present the settings view
   */
  public OpenSettingsInteractor(OpenSettingsOutputBoundary presenter) {
    this.presenter = presenter;
  }

  /**
   * Executes the Open Settings Use Case.
   */
  @Override
  public void execute() {
    presenter.prepareSuccessView();
  }
}
