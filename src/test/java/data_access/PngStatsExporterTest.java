package data_access;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import use_case.export_stats.StatsCardData;

/**
 * Tests for PngStatsExporter: it writes a real PNG image, and reports folders it can't write to.
 * Each test uses its own temporary folder.
 */
class PngStatsExporterTest {

    private static StatsCardData sampleStats() {
        final Map<String, Double> topRated = new LinkedHashMap<>();
        topRated.put("Japan", 5.0);
        return new StatsCardData(
                "arnab",
                1,
                194,
                0,
                new TreeMap<>(Map.of("Asia", 1, "Europe", 0)),
                new TreeMap<>(Map.of("Asia", 49, "Europe", 46)),
                topRated,
                new TreeMap<>(),
                null,
                null);
    }

    @Test
    void writesAPngImage() throws IOException {
        final Path file = Files.createTempDirectory("food-passport-test").resolve("card.png");

        new PngStatsExporter().export(sampleStats(), file.toString());

        final BufferedImage image = ImageIO.read(file.toFile());
        assertNotNull(image);
        assertEquals(1000, image.getWidth());
        assertEquals(1200, image.getHeight());
    }

    @Test
    void missingFolderThrows() throws IOException {
        final Path file =
                Files.createTempDirectory("food-passport-test").resolve("no-such-folder/card.png");

        boolean threw = false;
        try {
            new PngStatsExporter().export(sampleStats(), file.toString());
        } catch (IOException ex) {
            threw = true;
        }

        assertTrue(threw);
        assertFalse(Files.exists(file));
    }

    @Test
    void writesAnImageEvenWithNoTopRatedCountries() throws IOException {
        final Path file = Files.createTempDirectory("food-passport-test").resolve("empty.png");
        final StatsCardData stats =
                new StatsCardData(
                        "arnab",
                        0,
                        194,
                        0,
                        new TreeMap<>(Map.of("Asia", 0)),
                        new TreeMap<>(Map.of("Asia", 49)),
                        new LinkedHashMap<>(),
                        new TreeMap<>(),
                        null,
                        null);

        new PngStatsExporter().export(stats, file.toString());

        assertNotNull(ImageIO.read(file.toFile()));
    }

    @Test
    void exportingOverAnOldCardReplacesItAndLeavesNoTempFiles() throws IOException {
        final Path folder = Files.createTempDirectory("food-passport-test");
        final Path file = folder.resolve("card.png");
        Files.writeString(file, "an old file");

        new PngStatsExporter().export(sampleStats(), file.toString());

        assertNotNull(ImageIO.read(file.toFile()));
        try (var files = Files.list(folder)) {
            assertEquals(List.of(file), files.collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void longCountryAndDishNamesAreShortenedToFit() {
        final java.awt.Graphics2D g =
                new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB).createGraphics();
        g.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 13));

        final String fitted =
                PngStatsExporter.fitText(g, "1.  Central African Republic and much more", 120);

        assertTrue(fitted.endsWith("\u2026"));
        assertTrue(g.getFontMetrics().stringWidth(fitted) <= 120);
        assertEquals("Japan", PngStatsExporter.fitText(g, "Japan", 120));
    }

    @Test
    void savedImageRecordsItsTitleAndCreationTime() throws IOException {
        final Path file = Files.createTempDirectory("food-passport-test").resolve("card.png");
        final java.time.Clock clock =
                java.time.Clock.fixed(
                        java.time.Instant.parse("2026-12-05T17:00:00Z"), java.time.ZoneOffset.UTC);

        new PngStatsExporter(clock).export(sampleStats(), file.toString());

        final String text =
                new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.ISO_8859_1);
        assertTrue(text.contains("Title\u0000Food Passport stats card"));
        assertTrue(text.contains("Creation Time\u0000Sat, 5 Dec 2026 17:00:00 GMT"));
    }
}
