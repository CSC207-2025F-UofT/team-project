package use_case.weather;

import entity.WeatherCity;

/** Blocking operations to be invoked by the weather controller on its worker. */
public interface WeatherInputBoundary {
    void search(WeatherInputData input);

    void select(WeatherCity city);

    void restore();
}
