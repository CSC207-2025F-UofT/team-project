package data_access;

import org.junit.jupiter.api.Test;
import use_case.view_profile.ViewProfileOutputData;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for PNGStatsExporter: it writes a real PNG image, and reports folders it can't write to.
 * Each test uses its own temporary folder.
 */
class PNGStatsExporterTest {

    private static ViewProfileOutputData sampleStats() {
        final Map<String, Double> topRated = new LinkedHashMap<>();
        topRated.put("Japan", 5.0);
        return new ViewProfileOutputData("arnab", 1, 194,
                new TreeMap<>(Map.of("Asia", 1, "Europe", 0)),
                new TreeMap<>(Map.of("Asia", 49, "Europe", 46)),
                new TreeMap<>(), topRated, Map.of("Japan", List.of("Sushi")));
    }

    @Test
    void writesAPngImage() throws IOException {
        final Path file = Files.createTempDirectory("food-passport-test").resolve("card.png");

        new PNGStatsExporter().export(sampleStats(), file.toString());

        final BufferedImage image = ImageIO.read(file.toFile());
        assertNotNull(image);
        assertEquals(1000, image.getWidth());
        assertEquals(1200, image.getHeight());
    }

    @Test
    void missingFolderThrows() throws IOException {
        final Path file = Files.createTempDirectory("food-passport-test").resolve("no-such-folder/card.png");

        boolean threw = false;
        try {
            new PNGStatsExporter().export(sampleStats(), file.toString());
        }
        catch (IOException ex) {
            threw = true;
        }

        assertTrue(threw);
        assertFalse(Files.exists(file));
    }

    @Test
    void writesAnImageEvenWithNoTopRatedCountries() throws IOException {
        final Path file = Files.createTempDirectory("food-passport-test").resolve("empty.png");
        final ViewProfileOutputData stats = new ViewProfileOutputData("arnab", 0, 194,
                new TreeMap<>(Map.of("Asia", 0)), new TreeMap<>(Map.of("Asia", 49)),
                new TreeMap<>(), new LinkedHashMap<>(), Map.of());

        new PNGStatsExporter().export(stats, file.toString());

        assertNotNull(ImageIO.read(file.toFile()));
    }
}
