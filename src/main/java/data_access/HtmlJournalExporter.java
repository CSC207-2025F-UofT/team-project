package data_access;

import entity.JournalEntry;
import entity.Location;
import entity.Trip;
import use_case.journal.JournalExporter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Exports a trip's journal as one HTML page that opens in any web browser.
 * Exporting to paris.html also creates a paris_photos folder next to it with copies of the photos.
 */
public class HtmlJournalExporter implements JournalExporter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);

    @Override
    public void export(Trip trip, List<JournalEntry> entries, String destinationPath)
            throws IOException {

        Path htmlFile;

        try {
            htmlFile = Paths.get(destinationPath).toAbsolutePath().normalize();
        } catch (InvalidPathException e) {
            throw new IOException("Not a valid file path: " + destinationPath, e);
        }

        Files.createDirectories(htmlFile.getParent());

        String photoFolderName = photoFolderName(htmlFile);
        Path photoFolder = htmlFile.getParent().resolve(photoFolderName);

        StringBuilder body = new StringBuilder();

        for (JournalEntry entry : entries) {
            body.append("<article>\n");
            body.append("  <h2>").append(entry.getDate().format(DATE_FORMAT)).append("</h2>\n");

            Location location = entry.getLocation();

            if (location != null) {
                body.append("  <p class=\"place\"><a href=\"").append(mapLink(location)).append("\">")
                        .append(escape(location.getName())).append("</a></p>\n");
            }

            body.append("  <p>").append(escape(entry.getText()).replace("\n", "<br>\n")).append("</p>\n");

            List<String> photos = entry.getPhotoPaths();

            for (int i = 0; i < photos.size(); i++) {
                Path source = Paths.get(photos.get(i));

                // Leave out photos whose file was deleted, instead of failing the whole export.
                if (!Files.isRegularFile(source)) {
                    continue;
                }

                String copyName = entry.getDate() + "-" + (i + 1) + extensionOf(source);
                Files.createDirectories(photoFolder);
                Files.copy(source, photoFolder.resolve(copyName), StandardCopyOption.REPLACE_EXISTING);

                body.append("  <img src=\"").append(photoFolderName).append('/').append(copyName)
                        .append("\" alt=\"Photo from ").append(entry.getDate()).append("\">\n");
            }

            body.append("</article>\n");
        }

        Files.write(htmlFile, page(trip, body.toString()).getBytes(StandardCharsets.UTF_8));
    }

    private static String page(Trip trip, String body) {
        String title = "Travel Journal: " + escape(trip.getDestination());

        return "<!DOCTYPE html>\n"
                + "<html lang=\"en\">\n"
                + "<head>\n"
                + "<meta charset=\"UTF-8\">\n"
                + "<title>" + title + "</title>\n"
                + "<style>\n"
                + "  body { font-family: Georgia, serif; max-width: 720px; margin: 40px auto;"
                + " padding: 0 16px; color: #222; line-height: 1.6; }\n"
                + "  article { border-top: 1px solid #ddd; padding: 16px 0; }\n"
                + "  img { max-width: 100%; max-height: 360px; margin: 8px 8px 0 0; border-radius: 4px; }\n"
                + "  .dates, .place { color: #666; }\n"
                + "  .place a { color: inherit; }\n"
                + "</style>\n"
                + "</head>\n"
                + "<body>\n"
                + "<h1>" + title + "</h1>\n"
                + "<p class=\"dates\">" + trip.getStartDate() + " to " + trip.getEndDate() + "</p>\n"
                + body
                + "</body>\n"
                + "</html>\n";
    }

    // A link that opens the place on OpenStreetMap, with "&" already escaped for HTML.
    private static String mapLink(Location location) {
        String lat = String.format(Locale.ROOT, "%.6f", location.getLatitude());
        String lon = String.format(Locale.ROOT, "%.6f", location.getLongitude());
        return "https://www.openstreetmap.org/?mlat=" + lat + "&amp;mlon=" + lon
                + "#map=16/" + lat + "/" + lon;
    }

    // paris.html -> paris_photos, keeping only characters that are safe in a link.
    private static String photoFolderName(Path htmlFile) {
        String name = htmlFile.getFileName().toString();
        int dot = name.lastIndexOf('.');

        if (dot > 0) {
            name = name.substring(0, dot);
        }

        return name.replaceAll("[^A-Za-z0-9._-]", "_") + "_photos";
    }

    private static String extensionOf(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot).toLowerCase(Locale.ROOT);
    }

    // Escapes text so the browser shows it as written instead of reading it as HTML.
    private static String escape(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
