package use_case.welcome;

import entity.WeatherData;
import entity.user.User;
import entity.user.UserSession;

/**
 * Same idea as ProfileInteractor.loadProfile().
 */
public class WelcomeInteractor implements WelcomeInputBoundary {
  private final WelcomeUserDataAccessInterface userDatabase;   // reused: only needs getUser()
  private final WelcomeWeatherDataAccessInterface weatherData;
  private final WelcomeOutputBoundary presenter;
  private final UserSession userSession;

  /**
   * Creates the interactor for the home screen.
   *
   * @param userDatabase where users are stored
   * @param weatherData  where today's weather comes from
   * @param presenter    updates the home screen
   * @param userSession  who is logged in
   */
  public WelcomeInteractor(WelcomeUserDataAccessInterface userDatabase,
                           WelcomeWeatherDataAccessInterface weatherData,
                           WelcomeOutputBoundary presenter, UserSession userSession) {
    this.userDatabase = userDatabase;
    this.weatherData = weatherData;
    this.presenter = presenter;
    this.userSession = userSession;
  }

  @Override
  public void switchTo(String viewName) {
    presenter.prepareSwitchView(viewName);
  }

  @Override
  public void loadHome() {
    if (!userSession.isLoggedIn()) {
      presenter.prepareFailView("Please log in first.");
      return;
    }
    User user = userDatabase.getUser(userSession.getCurrentUsername());
    if (user == null) {
      presenter.prepareFailView("User not found.");
      return;
    }
    WeatherData weather = weatherData.getWeather(user.getZipCode(), user.getCountryCode());
    if (weather == null) {
      presenter.prepareNoWeatherView(user.getName());
      return;
    }
    presenter.prepareSuccessView(user.getName(), weather.getTemperature(), weather.getCondition(),
        user.getZipCode(), user.getCountryCode());
  }
}
