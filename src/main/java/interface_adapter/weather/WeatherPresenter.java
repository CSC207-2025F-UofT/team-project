package interface_adapter.weather;

import entity.WeatherCity;
import entity.WeatherReading.Condition;
import interface_adapter.weather.WeatherViewModel.CityChoice;
import interface_adapter.weather.WeatherViewModel.State;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import use_case.weather.WeatherOutputBoundary;
import use_case.weather.WeatherOutputData;
import use_case.weather.WeatherScene;

/** Formats use-case results, then dispatches state publication on the injected UI executor. */
public final class WeatherPresenter implements WeatherOutputBoundary {
    private final WeatherViewModel model;
    private final Executor ui;

    public WeatherPresenter(WeatherViewModel model, Executor ui) {
        this.model = Objects.requireNonNull(model);
        this.ui = Objects.requireNonNull(ui);
    }

    @Override
    public void showChoices(List<WeatherCity> cities) {
        List<CityChoice> choices = cities.stream()
                .map(city -> new CityChoice(city, label(city)))
                .collect(Collectors.toList());
        publish(new State(choices, "Choose a result, then click Use City.", "", null));
    }

    @Override
    public void showWeather(WeatherOutputData result) {
        WeatherCity city = result.getCity();
        String status = String.format(Locale.getDefault(), "%s — %s, %.1f °C", label(city),
                conditionLabel(result.getReading().getCondition()), result.getReading().getCelsius());
        publish(new State(List.of(), status, city.getName(), result.getScene()));
    }

    @Override
    public void showDefault() {
        publish(new State(List.of(), "Search for a city to see its weather.", "", WeatherScene.DEFAULT));
    }

    @Override
    public void showFailure(String message) {
        publish(new State(List.of(), message, "", WeatherScene.DEFAULT));
    }

    private void publish(State state) {
        ui.execute(() -> model.update(state));
    }

    private static String label(WeatherCity city) {
        return Stream.of(city.getName(), city.getRegion(), city.getCountry())
                .filter(part -> !part.isBlank())
                .distinct()
                .collect(Collectors.joining(", "));
    }

    private static String conditionLabel(Condition condition) {
        switch (condition) {
            case CLEAR:
                return "Clear";
            case CLOUDY:
                return "Cloudy";
            case FOG:
                return "Fog";
            case RAIN:
                return "Rain";
            case SNOW:
                return "Snow";
            case THUNDERSTORM:
                return "Thunderstorm";
            default:
                return "Unknown conditions";
        }
    }
}
