package view;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import use_case.weather.WeatherScene;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class WeatherBackgroundsTest {
    @Test
    void preservesTheRoomButRendersDistinctOutdoorsAndSupportsDefaultFallback() {
        WeatherBackgrounds backgrounds = new WeatherBackgrounds();
        Set<Integer> windowPixels = new HashSet<>();
        Set<Integer> wallPixels = new HashSet<>();
        for (WeatherScene scene : Set.of(WeatherScene.SUNNY, WeatherScene.CLOUDY,
                WeatherScene.RAIN, WeatherScene.SNOW)) {
            BufferedImage image = (BufferedImage) backgrounds.imageFor(scene);
            assertEquals(1100, image.getWidth());
            assertEquals(700, image.getHeight());
            wallPixels.add(image.getRGB(55, 90));
            windowPixels.add(image.getRGB(725, 110));
            assertSame(image, backgrounds.imageFor(scene));
        }
        assertEquals(4, windowPixels.size());
        assertEquals(1, wallPixels.size());
        assertNull(backgrounds.imageFor(WeatherScene.DEFAULT));
    }
}
