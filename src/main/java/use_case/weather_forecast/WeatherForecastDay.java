package use_case.weather_forecast;

public class WeatherForecastDay {

    private final String date;
    private final double maxTemperature;
    private final double minTemperature;
    private final String weatherDescription;
    private final int precipitationProbability;

    public WeatherForecastDay(
            String date,
            double maxTemperature,
            double minTemperature,
            String weatherDescription,
            int precipitationProbability) {

        this.date = date;
        this.maxTemperature = maxTemperature;
        this.minTemperature = minTemperature;
        this.weatherDescription = weatherDescription;
        this.precipitationProbability = precipitationProbability;
    }

    public String getDate() {
        return date;
    }

    public double getMaxTemperature() {
        return maxTemperature;
    }

    public double getMinTemperature() {
        return minTemperature;
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public int getPrecipitationProbability() {
        return precipitationProbability;
    }
}
