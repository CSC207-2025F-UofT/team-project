package frameworks.data_access;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import javax.imageio.ImageIO;

/**
 * Turns a pet picture into text that can be sent to the AWS backend, and back again.
 *
 * <p>Why: a path like "/Users/yolanda/Desktop/dog.jpg" only works on the computer that
 * chose the file. To let every teammate's app show the picture, the picture itself
 * (not its path) has to be stored on AWS.</p>
 *
 * <p>The picture is shrunk to at most {@value #MAX_SIDE}px and saved as JPEG, so it stays
 * far below DynamoDB's 400 KB per-item limit.</p>
 */
public final class PetImageCodec {
    private static final int MAX_SIDE = 400;
    private static final String TEMP_DIR_NAME = "pet-images";

    private PetImageCodec() {
    }

    /** Reads an image file, shrinks it, and returns it as Base64 JPEG text. */
    public static String encode(String imagePath) {
        try {
            final BufferedImage original = ImageIO.read(new File(imagePath));
            if (original == null) {
                throw new IllegalArgumentException("Not a supported image: " + imagePath);
            }
            final BufferedImage small = shrink(original);
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(small, "jpg", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not read image " + imagePath, e);
        }
    }

    /**
     * Saves Base64 image text from the server into a local temp file and returns its path,
     * so views can show it exactly like a picture chosen from disk.
     */
    public static String decodeToFile(String base64, String petId) {
        try {
            final Path dir = Path.of(System.getProperty("java.io.tmpdir"), TEMP_DIR_NAME);
            Files.createDirectories(dir);
            final Path file = dir.resolve(petId.replaceAll("[^A-Za-z0-9_-]", "_") + ".jpg");
            Files.write(file, Base64.getDecoder().decode(base64));
            return file.toString();
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not save image for pet " + petId, e);
        }
    }

    private static BufferedImage shrink(BufferedImage image) {
        final double scale = Math.min(1.0,
                (double) MAX_SIDE / Math.max(image.getWidth(), image.getHeight()));
        final int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
        final int height = Math.max(1, (int) Math.round(image.getHeight() * scale));

        // TYPE_INT_RGB: JPEG has no transparency, so PNGs with transparency get a white background.
        final BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(java.awt.Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.drawImage(image, 0, 0, width, height, null);
        g.dispose();
        return result;
    }
}
