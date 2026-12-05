package use_case.weather;

import entity.WeatherCity;
import java.io.IOException;
import java.util.Optional;

/** Saves one confirmed city; no stored choice is distinct from a read failure. */
public interface WeatherCityStore {
    Optional<WeatherCity> load() throws IOException;

    void save(WeatherCity city) throws IOException;
}
