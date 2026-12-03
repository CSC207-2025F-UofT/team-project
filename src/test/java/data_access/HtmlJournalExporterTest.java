package data_access;

import entity.JournalEntry;
import entity.Location;
import entity.Photo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HtmlJournalExporterTest {
    private static final LocalDate DAY_ONE = LocalDate.of(2026, 7, 1);
    private static final LocalDate DAY_TWO = LocalDate.of(2026, 7, 2);

    @TempDir
    Path tempDir;

    private final HtmlJournalExporter exporter = new HtmlJournalExporter();

    private String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    @Test
    void writesEntriesInTheGivenOrder() throws IOException {
        Path html = tempDir.resolve("tokyo.html");
        List<JournalEntry> entries = List.of(
                new JournalEntry("trip", DAY_ONE, "Arrived in Tokyo."),
                new JournalEntry("trip", DAY_TWO, "Climbed Tokyo Tower."));

        int missing = exporter.export("trip", entries, html.toString());

        assertEquals(0, missing);
        String page = read(html);
        assertTrue(page.contains("Wednesday, July 1, 2026"));
        assertTrue(page.indexOf("Arrived in Tokyo.") < page.indexOf("Climbed Tokyo Tower."));
    }

    @Test
    void showsLocationWithMapLink() throws IOException {
        JournalEntry entry = new JournalEntry("trip", DAY_ONE, "Up the tower.");
        entry.setLocation(new Location("CN Tower & Co, Toronto", 43.6425637, -79.3870872));
        Path html = tempDir.resolve("journal.html");

        exporter.export("trip", List.of(entry), html.toString());

        String page = read(html);
        assertTrue(page.contains("CN Tower &amp; Co, Toronto</a>"));
        assertTrue(page.contains("https://www.openstreetmap.org/?mlat=43.642564&amp;mlon=-79.387087"));
    }

    @Test
    void escapesHtmlAndKeepsLineBreaks() throws IOException {
        Path html = tempDir.resolve("journal.html");
        JournalEntry entry = new JournalEntry("trip", DAY_ONE, "Fish & chips <yum>\nThen \"bed\".");

        exporter.export("trip", List.of(entry), html.toString());

        String page = read(html);
        assertTrue(page.contains("Fish &amp; chips &lt;yum&gt;<br>"));
        assertTrue(page.contains("Then &quot;bed&quot;."));
        assertFalse(page.contains("<yum>"));
    }

    @Test
    void copiesPhotosNextToThePageAndLinksThem() throws IOException {
        Path original = tempDir.resolve("beach.JPG");
        byte[] imageBytes = {1, 2, 3};
        Files.write(original, imageBytes);
        JournalEntry entry = new JournalEntry("trip", DAY_ONE, "Beach day.");
        entry.addPhoto(new Photo(original.toString()));
        Path html = tempDir.resolve("export").resolve("my trip.html");

        int missing = exporter.export("trip", List.of(entry), html.toString());

        assertEquals(0, missing);
        Path copy = tempDir.resolve("export").resolve("my_trip_photos").resolve("2026-07-01-1.jpg");
        assertArrayEquals(imageBytes, Files.readAllBytes(copy));
        assertTrue(read(html).contains("<img src=\"my_trip_photos/2026-07-01-1.jpg\""));
    }

    @Test
    void leavesOutMissingPhotosAndCountsThem() throws IOException {
        JournalEntry entry = new JournalEntry("trip", DAY_ONE, "Lost photos.");
        entry.addPhoto(new Photo(tempDir.resolve("gone.jpg").toString()));
        entry.addPhoto(new Photo(tempDir.resolve("also-gone.png").toString()));
        Path html = tempDir.resolve("journal.html");

        int missing = exporter.export("trip", List.of(entry), html.toString());

        assertEquals(2, missing);
        assertFalse(read(html).contains("<img"));
        assertTrue(read(html).contains("Lost photos."));
    }

    @Test
    void replacesAnExistingFile() throws IOException {
        Path html = tempDir.resolve("journal.html");
        Files.write(html, "old content".getBytes(StandardCharsets.UTF_8));

        exporter.export("trip", List.of(new JournalEntry("trip", DAY_ONE, "New content.")), html.toString());

        assertFalse(read(html).contains("old content"));
        assertTrue(read(html).contains("New content."));
    }

    @Test
    void existsChecksTheFile() throws IOException {
        Path html = tempDir.resolve("journal.html");
        assertFalse(exporter.exists(html.toString()));

        Files.write(html, new byte[0]);

        assertTrue(exporter.exists(html.toString()));
    }
}
