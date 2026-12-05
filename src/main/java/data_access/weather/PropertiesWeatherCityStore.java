package data_access.weather;

import entity.WeatherCity;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.Properties;
import use_case.weather.WeatherCityStore;

/** One UTF-8 preferences file, separate from the companion, focus and playlist data. */
public final class PropertiesWeatherCityStore implements WeatherCityStore {
    private final Path file;

    public PropertiesWeatherCityStore(Path file) {
        this.file = file.toAbsolutePath();
    }

    @Override
    public Optional<WeatherCity> load() throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
            return Optional.of(new WeatherCity(required(properties, "name"),
                    properties.getProperty("region", ""), properties.getProperty("country", ""),
                    Double.parseDouble(required(properties, "latitude")),
                    Double.parseDouble(required(properties, "longitude"))));
        } catch (NoSuchFileException missing) {
            return Optional.empty();
        } catch (IllegalArgumentException malformed) {
            throw new IOException("Invalid weather city preferences", malformed);
        }
    }

    @Override
    public void save(WeatherCity city) throws IOException {
        Path parent = file.getParent();
        Files.createDirectories(parent);
        Properties properties = new Properties();
        properties.setProperty("name", city.getName());
        properties.setProperty("region", city.getRegion());
        properties.setProperty("country", city.getCountry());
        properties.setProperty("latitude", Double.toString(city.getLatitude()));
        properties.setProperty("longitude", Double.toString(city.getLongitude()));
        Path temporary = Files.createTempFile(parent, ".weather-city-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                properties.store(writer, "Lo-Fi Companion weather city");
            }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static String required(Properties properties, String name) {
        String value = properties.getProperty(name);
        if (value == null) {
            throw new IllegalArgumentException("Missing weather preference: " + name);
        }
        return value;
    }
}
