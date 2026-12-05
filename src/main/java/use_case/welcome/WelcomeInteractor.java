package use_case.welcome;

import entity.WeatherData;
import entity.user.User;
import entity.user.UserSession;
import use_case.algorithm.WeatherDataAccessInterface;
import use_case.login.LoginAccessInterface;

/** Same idea as ProfileInteractor.loadProfile(). */
public class WelcomeInteractor implements WelcomeInputBoundary {
  private final LoginAccessInterface userDatabase;   // reused: only needs getUser()
  private final WeatherDataAccessInterface weatherData;
  private final WelcomeOutputBoundary presenter;
  private final UserSession userSession;

  public WelcomeInteractor(LoginAccessInterface userDatabase, WeatherDataAccessInterface weatherData,
                           WelcomeOutputBoundary presenter, UserSession userSession) {
    this.userDatabase = userDatabase;
    this.weatherData = weatherData;
    this.presenter = presenter;
    this.userSession = userSession;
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