package use_case.weather;

import entity.WeatherCity;
import entity.WeatherReading;
import java.util.Objects;

/** One successful lookup and its semantic scene, for publication together. */
public final class WeatherOutputData {
    private final WeatherCity city;
    private final WeatherReading reading;
    private final WeatherScene scene;

    WeatherOutputData(WeatherCity city, WeatherReading reading, WeatherScene scene) {
        this.city = Objects.requireNonNull(city);
        this.reading = Objects.requireNonNull(reading);
        this.scene = Objects.requireNonNull(scene);
    }

    public WeatherCity getCity() {
        return city;
    }

    public WeatherReading getReading() {
        return reading;
    }

    public WeatherScene getScene() {
        return scene;
    }
}
