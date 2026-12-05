package use_case.weather;

import entity.WeatherCity;
import entity.WeatherReading;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Coordinates search, confirmed-city updates, and refresh of the saved city on startup. */
public final class WeatherInteractor implements WeatherInputBoundary {
    private static final int MAX_QUERY_LENGTH = 120;

    private final WeatherGateway gateway;
    private final WeatherCityStore store;
    private final WeatherOutputBoundary output;

    public WeatherInteractor(WeatherGateway gateway, WeatherCityStore store, WeatherOutputBoundary output) {
        this.gateway = Objects.requireNonNull(gateway);
        this.store = Objects.requireNonNull(store);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void search(WeatherInputData input) {
        String query = input.getQuery().strip();
        int length = query.codePointCount(0, query.length());
        if (length < 2 || length > MAX_QUERY_LENGTH) {
            output.showFailure("Enter a city name with 2–120 characters.");
            return;
        }
        List<WeatherCity> cities;
        try {
            cities = gateway.findCities(query);
        } catch (WeatherGateway.Failure failure) {
            output.showFailure("City search is unavailable. Check your connection and try again.");
            return;
        }
        if (cities.isEmpty()) {
            output.showFailure("No matching city. Try a different spelling or add a region.");
            return;
        }
        output.showChoices(List.copyOf(cities));
    }

    @Override
    public void select(WeatherCity city) {
        showCurrentWeather(city, true);
    }

    @Override
    public void restore() {
        Optional<WeatherCity> city;
        try {
            city = store.load();
        } catch (IOException | SecurityException failure) {
            output.showFailure("The saved city could not be read. Choose a city again.");
            return;
        }
        if (city.isPresent()) {
            showCurrentWeather(city.get(), false);
        } else {
            output.showDefault();
        }
    }

    private void showCurrentWeather(WeatherCity city, boolean saveChoice) {
        WeatherReading reading;
        try {
            reading = gateway.currentWeather(Objects.requireNonNull(city));
        } catch (WeatherGateway.Failure failure) {
            output.showFailure("Current weather is unavailable for " + city.getName() + ". Try again.");
            return;
        }
        if (saveChoice) {
            try {
                store.save(city);
            } catch (IOException | SecurityException failure) {
                output.showFailure("The selected city could not be saved. Your previous choice was kept.");
                return;
            }
        }
        WeatherScene scene = WeatherScene.forCondition(reading.getCondition());
        output.showWeather(new WeatherOutputData(city, reading, scene));
    }
}
