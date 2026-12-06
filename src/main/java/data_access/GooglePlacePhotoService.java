package data_access;

import org.json.JSONObject;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GooglePlacePhotoService {

    private final String apiKey;
    private final HttpClient client;

    public GooglePlacePhotoService(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Google Places API Key is required.");
        }

        this.apiKey = apiKey.trim();
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public ImageIcon loadPhoto(
            String photoName, int width, int height) {

        if (photoName == null || photoName.isEmpty()) {
            return null;
        }

        if (!photoName.matches(
                "places/[^/]+/photos/[^/]+")) {
            return null;
        }

        try {
            String url =
                    "https://places.googleapis.com/v1/"
                            + photoName
                            + "/media?maxWidthPx="
                            + width
                            + "&skipHttpRedirect=true";

            HttpRequest metadataRequest =
                    HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .timeout(Duration.ofSeconds(15))
                            .header("X-Goog-Api-Key", apiKey)
                            .GET()
                            .build();

            HttpResponse<String> metadata =
                    client.send(
                            metadataRequest,
                            HttpResponse.BodyHandlers.ofString());

            if (metadata.statusCode() != 200) {
                System.err.println(
                        "[Photo Debug] Photo metadata HTTP: "
                                + metadata.statusCode());
                return null;
            }
            String photoUri =
                    new JSONObject(metadata.body())
                            .optString("photoUri", "");

            if (photoUri.isEmpty()) {
                return null;
            }

            URI imageUri = URI.create(photoUri);

            if (!"https".equalsIgnoreCase(
                    imageUri.getScheme())) {
                return null;
            }

            // Request the returned photo URL without
            // sending the Google API Key.
            HttpRequest imageRequest =
                    HttpRequest.newBuilder()
                            .uri(imageUri)
                            .timeout(Duration.ofSeconds(15))
                            .GET()
                            .build();

            HttpResponse<byte[]> response =
                    client.send(
                            imageRequest,
                            HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() != 200) {
                System.err.println(
                        "[Photo Debug] Image download HTTP: "
                                + response.statusCode());
                return null;
            }
            if (response.body().length > 5_000_000) {
                return null;
            }

            BufferedImage image = ImageIO.read(
                    new ByteArrayInputStream(response.body()));

            if (image == null) {
                return null;
            }

            Image scaled = image.getScaledInstance(
                    width,
                    height,
                    Image.SCALE_SMOOTH);

            return new ImageIcon(scaled);

        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            System.err.println(
                    "[Photo Debug] " + e.getClass().getSimpleName()
                            + ": " + e.getMessage());
            return null;
        }
    }
}
