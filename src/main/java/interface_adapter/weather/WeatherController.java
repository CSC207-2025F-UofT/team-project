package interface_adapter.weather;

import entity.WeatherCity;
import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.weather.WeatherInputBoundary;
import use_case.weather.WeatherInputData;

/** Moves the weather use cases off the UI thread without making Swing an application dependency. */
public final class WeatherController {
    private final WeatherInputBoundary input;
    private final Executor worker;

    public WeatherController(WeatherInputBoundary input, Executor worker) {
        this.input = Objects.requireNonNull(input);
        this.worker = Objects.requireNonNull(worker);
    }

    public void search(String query) {
        WeatherInputData data = new WeatherInputData(query);
        worker.execute(() -> input.search(data));
    }

    public void select(WeatherCity city) {
        worker.execute(() -> input.select(city));
    }

    public void restore() {
        worker.execute(input::restore);
    }
}
