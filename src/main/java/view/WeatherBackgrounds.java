package view;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;
import use_case.weather.WeatherScene;

/** Loads the supplied static room artwork from the application resources. */
public final class WeatherBackgrounds {
    private static final Map<WeatherScene, String> FILES = Map.of(
            WeatherScene.DEFAULT, "room-cloudy.png",
            WeatherScene.CLOUDY, "room-cloudy.png",
            WeatherScene.SUNNY, "room-sunny.png",
            WeatherScene.RAIN, "room-rain.png",
            WeatherScene.SNOW, "room-snow.png");
    private final Map<WeatherScene, BufferedImage> images = new EnumMap<>(WeatherScene.class);

    public Image imageFor(WeatherScene scene) {
        WeatherScene key = scene == WeatherScene.DEFAULT ? WeatherScene.CLOUDY : scene;
        return images.computeIfAbsent(key, this::load);
    }

    private BufferedImage load(WeatherScene scene) {
        URL resource = WeatherBackgrounds.class.getResource("/art/" + FILES.get(scene));
        if (resource == null) {
            throw new IllegalStateException("Missing room artwork for " + scene);
        }
        try {
            BufferedImage result = ImageIO.read(resource);
            if (result == null) {
                throw new IOException("Unsupported image");
            }
            return result;
        } catch (IOException failure) {
            throw new IllegalStateException("Could not read room artwork for " + scene, failure);
        }
    }
}
