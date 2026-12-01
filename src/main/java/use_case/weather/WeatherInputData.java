package use_case.weather;

import java.util.Objects;

/** City query supplied by the weather controller before business validation. */
public final class WeatherInputData {
    private final String query;

    public WeatherInputData(String query) {
        this.query = Objects.requireNonNull(query);
    }

    public String getQuery() {
        return query;
    }
}
