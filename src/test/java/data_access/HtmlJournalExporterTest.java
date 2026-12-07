package data_access;

import entity.JournalEntry;
import entity.Location;
import entity.Trip;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HtmlJournalExporterTest {

    private static final LocalDate DAY_ONE = LocalDate.of(2026, 7, 1);
    private static final LocalDate DAY_TWO = LocalDate.of(2026, 7, 2);
    private static final Trip TRIP = new Trip(
            "trip-001", "user-001", "Tokyo", DAY_ONE, DAY_TWO);

    @TempDir
    Path tempDir;

    private final HtmlJournalExporter exporter = new HtmlJournalExporter();

    private String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    @Test
    void testWritesTripAndEntriesInOrder() throws IOException {
        Path html = tempDir.resolve("tokyo.html");

        exporter.export(TRIP, List.of(
                new JournalEntry("trip-001", DAY_ONE, "Arrived in Tokyo."),
                new JournalEntry("trip-001", DAY_TWO, "Climbed Tokyo Tower.")),
                html.toString());

        String page = read(html);
        assertTrue(page.contains("Travel Journal: Tokyo"));
        assertTrue(page.contains("Wednesday, July 1, 2026"));
        assertTrue(page.indexOf("Arrived in Tokyo.") < page.indexOf("Climbed Tokyo Tower."));
    }

    @Test
    void testShowsLocationWithMapLink() throws IOException {
        JournalEntry entry = new JournalEntry("trip-001", DAY_ONE, "Up the tower.");
        entry.setLocation(new Location("CN Tower & Co, Toronto", 43.6425637, -79.3870872));
        Path html = tempDir.resolve("journal.html");

        exporter.export(TRIP, List.of(entry), html.toString());

        String page = read(html);
        assertTrue(page.contains("CN Tower &amp; Co, Toronto</a>"));
        assertTrue(page.contains(
                "https://www.openstreetmap.org/?mlat=43.642564&amp;mlon=-79.387087"));
    }

    @Test
    void testEscapesHtmlAndKeepsLineBreaks() throws IOException {
        Path html = tempDir.resolve("journal.html");

        exporter.export(TRIP, List.of(new JournalEntry(
                "trip-001", DAY_ONE, "Fish & chips <yum>\nThen \"bed\".")), html.toString());

        String page = read(html);
        assertTrue(page.contains("Fish &amp; chips &lt;yum&gt;<br>"));
        assertTrue(page.contains("Then &quot;bed&quot;."));
        assertFalse(page.contains("<yum>"));
    }

    @Test
    void testCopiesPhotosNextToThePage() throws IOException {
        Path original = tempDir.resolve("beach.JPG");
        byte[] imageBytes = {1, 2, 3};
        Files.write(original, imageBytes);

        JournalEntry entry = new JournalEntry("trip-001", DAY_ONE, "Beach day.");
        entry.addPhotoPath(original.toString());
        Path html = tempDir.resolve("export").resolve("my trip.html");

        exporter.export(TRIP, List.of(entry), html.toString());

        Path copy = tempDir.resolve("export").resolve("my_trip_photos").resolve("2026-07-01-1.jpg");
        assertArrayEquals(imageBytes, Files.readAllBytes(copy));
        assertTrue(read(html).contains("<img src=\"my_trip_photos/2026-07-01-1.jpg\""));
    }

    @Test
    void testLeavesOutMissingPhotos() throws IOException {
        JournalEntry entry = new JournalEntry("trip-001", DAY_ONE, "Lost photo.");
        entry.addPhotoPath(tempDir.resolve("gone.jpg").toString());
        Path html = tempDir.resolve("journal.html");

        exporter.export(TRIP, List.of(entry), html.toString());

        assertFalse(read(html).contains("<img"));
        assertTrue(read(html).contains("Lost photo."));
    }

    @Test
    void testReplacesAnExistingFile() throws IOException {
        Path html = tempDir.resolve("journal.html");
        Files.write(html, "old content".getBytes(StandardCharsets.UTF_8));

        exporter.export(TRIP, List.of(
                new JournalEntry("trip-001", DAY_ONE, "New content.")), html.toString());

        assertFalse(read(html).contains("old content"));
        assertTrue(read(html).contains("New content."));
    }
}
