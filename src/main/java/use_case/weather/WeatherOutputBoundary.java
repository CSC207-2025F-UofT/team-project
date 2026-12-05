package use_case.weather;

import entity.WeatherCity;
import java.util.List;

/** Results intended for the presenter; a failed operation does not emit a success result. */
public interface WeatherOutputBoundary {
    void showChoices(List<WeatherCity> cities);

    void showWeather(WeatherOutputData result);

    void showDefault();

    void showFailure(String message);
}
