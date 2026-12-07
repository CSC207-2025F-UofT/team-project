package interface_adapter.welcome;

import interface_adapter.ViewManagerModel;
import use_case.welcome.WelcomeOutputBoundary;

/**
 * Updates the home screen with the user's name and weather, and switches screens.
 */
public class WelcomePresenter implements WelcomeOutputBoundary {
  private final WelcomeViewModel viewModel;
  private final ViewManagerModel viewManagerModel;

  public WelcomePresenter(WelcomeViewModel viewModel, ViewManagerModel viewManagerModel) {
    this.viewModel = viewModel;
    this.viewManagerModel = viewManagerModel;
  }

  @Override
  public void prepareSuccessView(String name, double temperature, String condition,
                                 String zipCode, String countryCode) {
    WelcomeState state = viewModel.getState();
    state.setName(name);
    state.setTemperature(Math.round(temperature) + "°C");
    state.setDescription(condition);
    state.setLocation(zipCode + ", " + countryCode);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareNoWeatherView(String name) {
    WelcomeState state = viewModel.getState();
    state.setName(name);
    state.setTemperature("--");
    state.setDescription("Weather unavailable");
    state.setLocation("");
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String error) {
    WelcomeState state = viewModel.getState();
    state.setName("");
    state.setTemperature("--");
    state.setDescription(error);
    state.setLocation("");
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareSwitchView(String viewName) {
    viewManagerModel.setState(viewName);
    viewManagerModel.firePropertyChanged();
  }
}
