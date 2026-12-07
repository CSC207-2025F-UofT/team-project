package use_case.welcome;

/**
 * Implemented by WelcomePresenter.
 */
public interface WelcomeOutputBoundary {
  /**
   * Name and weather both loaded.
   */
  void prepareSuccessView(String name, double temperature, String condition,
                          String zipCode, String countryCode);

  /**
   * Weather failed, but we still know the user's name.
   */
  void prepareNoWeatherView(String name);

  /**
   * No one is logged in, or the user wasn't found.
   */
  void prepareFailView(String error);

  void prepareSwitchView(String viewName);
}
