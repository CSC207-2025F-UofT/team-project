package data_access;

import entity.JournalEntry;
import entity.Location;
import entity.Photo;
import use_case.export_journal.JournalExporter;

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
 *
 * <p>Exporting to {@code paris.html} also creates a {@code paris_photos} folder next to it holding copies of the
 * photos, so the page and folder can be moved or shared together.
 */
public class HtmlJournalExporter implements JournalExporter {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);

    @Override
    public boolean exists(String destinationPath) {
        try {
            return Files.exists(Paths.get(destinationPath));
        }
        catch (InvalidPathException e) {
            return false;
        }
    }

    @Override
    public int export(String tripId, List<JournalEntry> entries, String destinationPath) throws IOException {
        Path htmlFile;
        try {
            htmlFile = Paths.get(destinationPath).toAbsolutePath().normalize();
        }
        catch (InvalidPathException e) {
            throw new IOException("Not a valid file path: " + destinationPath, e);
        }
        Path parent = htmlFile.getParent();
        Files.createDirectories(parent);

        String photoFolderName = photoFolderName(htmlFile);
        Path photoFolder = parent.resolve(photoFolderName);
        int missingPhotoCount = 0;

        StringBuilder body = new StringBuilder();
        for (JournalEntry entry : entries) {
            body.append("<article>\n");
            body.append("  <h2>").append(escape(entry.getDate().format(DATE_FORMAT))).append("</h2>\n");
            Location location = entry.getLocation();
            if (location != null) {
                body.append("  <p class=\"place\"><a href=\"").append(mapLink(location)).append("\">")
                        .append(escape(location.getName())).append("</a></p>\n");
            }
            body.append("  <p>").append(escape(entry.getText()).replace("\n", "<br>\n")).append("</p>\n");

            List<Photo> photos = entry.getPhotos();
            for (int i = 0; i < photos.size(); i++) {
                Path source = existingFile(photos.get(i).getFilePath());
                if (source == null) {
                    missingPhotoCount++;
                    continue;
                }
                // Name copies by date so they are easy to recognize in the folder.
                String copyName = entry.getDate() + "-" + (i + 1) + extensionOf(source);
                Files.createDirectories(photoFolder);
                Files.copy(source, photoFolder.resolve(copyName), StandardCopyOption.REPLACE_EXISTING);
                body.append("  <img src=\"").append(photoFolderName).append('/').append(copyName)
                        .append("\" alt=\"Photo from ").append(entry.getDate()).append("\">\n");
            }
            body.append("</article>\n");
        }

        Files.write(htmlFile, page(tripId, body.toString()).getBytes(StandardCharsets.UTF_8));
        return missingPhotoCount;
    }

    private static String page(String tripId, String body) {
        return "<!DOCTYPE html>\n"
                + "<html lang=\"en\">\n"
                + "<head>\n"
                + "<meta charset=\"UTF-8\">\n"
                + "<title>Travel journal</title>\n"
                + "<style>\n"
                + "  body { font-family: Georgia, serif; max-width: 720px; margin: 40px auto; padding: 0 16px;"
                + " color: #222; line-height: 1.6; }\n"
                + "  article { border-top: 1px solid #ddd; padding: 16px 0; }\n"
                + "  img { max-width: 100%; max-height: 360px; margin: 8px 8px 0 0; border-radius: 4px; }\n"
                + "  .trip, .place { color: #666; }\n"
                + "  .place a { color: inherit; }\n"
                + "</style>\n"
                + "</head>\n"
                + "<body>\n"
                + "<h1>Travel journal</h1>\n"
                + "<p class=\"trip\">Trip: " + escape(tripId) + "</p>\n"
                + body
                + "</body>\n"
                + "</html>\n";
    }

    /**
     * Returns a link that opens the location on OpenStreetMap, with "&" already escaped for HTML.
     */
    private static String mapLink(Location location) {
        String lat = String.format(Locale.ROOT, "%.6f", location.getLatitude());
        String lon = String.format(Locale.ROOT, "%.6f", location.getLongitude());
        return "https://www.openstreetmap.org/?mlat=" + lat + "&amp;mlon=" + lon + "#map=16/" + lat + "/" + lon;
    }

    /**
     * Returns the photo folder's name for an export file, keeping only characters that are safe in a link.
     */
    private static String photoFolderName(Path htmlFile) {
        String name = htmlFile.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        return name.replaceAll("[^A-Za-z0-9._-]", "_") + "_photos";
    }

    /**
     * Returns the photo's file if it still exists, or null if it is missing.
     */
    private static Path existingFile(String path) {
        try {
            Path file = Paths.get(path);
            if (Files.isRegularFile(file)) {
                return file;
            }
            return null;
        }
        catch (InvalidPathException e) {
            return null;
        }
    }

    private static String extensionOf(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        return name.substring(dot).toLowerCase(Locale.ROOT);
    }

    /**
     * Escapes text so the browser shows it as written instead of reading it as HTML.
     */
    private static String escape(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
