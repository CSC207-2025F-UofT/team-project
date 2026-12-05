package interface_adapter.welcome;

import use_case.welcome.WelcomeOutputBoundary;

public class WelcomePresenter implements WelcomeOutputBoundary {
  private final WelcomeViewModel viewModel;

  public WelcomePresenter(WelcomeViewModel viewModel) {
    this.viewModel = viewModel;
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
}