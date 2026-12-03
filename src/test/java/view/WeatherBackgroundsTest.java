package view;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import use_case.weather.WeatherScene;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class WeatherBackgroundsTest {
    @Test
    void loadsDistinctRoomsAtSameDimensionsAndDefaultsToCloudy() {
        WeatherBackgrounds backgrounds = new WeatherBackgrounds();
        Set<Integer> skyPixels = new HashSet<>();
        for (WeatherScene scene : Set.of(WeatherScene.SUNNY, WeatherScene.CLOUDY,
                WeatherScene.RAIN, WeatherScene.SNOW)) {
            BufferedImage image = (BufferedImage) backgrounds.imageFor(scene);
            assertEquals(1573, image.getWidth());
            assertEquals(1000, image.getHeight());
            skyPixels.add(image.getRGB(500, 100));
            assertSame(image, backgrounds.imageFor(scene));
        }
        assertEquals(4, skyPixels.size());
        assertSame(backgrounds.imageFor(WeatherScene.CLOUDY), backgrounds.imageFor(WeatherScene.DEFAULT));
    }
}
