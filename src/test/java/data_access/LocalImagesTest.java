package data_access;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalImagesTest {
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 42};

    @TempDir Path folder;

    @Test
    void storePngWritesAPngFile() throws IOException {
        String stored = new LocalImageStore(folder.resolve("images")).storePng(PNG);

        Path path = Path.of(stored);
        assertTrue(path.toString().endsWith(".png"));
        assertArrayEquals(PNG, Files.readAllBytes(path));
    }

    @Test
    void storePngRejectsOtherBytes() {
        LocalImageStore store = new LocalImageStore(folder);
        assertThrows(IllegalArgumentException.class, () -> store.storePng(new byte[] {1, 2, 3}));
        assertThrows(IllegalArgumentException.class, () -> store.storePng(null));
    }

    @Test
    void pngSignatureIsRecognised() {
        assertTrue(PngSignature.isPng(PNG));
        assertFalse(PngSignature.isPng(new byte[] {(byte) 0x89, 'P', 'N'}));
    }

    @Test
    void passThroughConvertsAPhotoToPng() throws IOException {
        Path jpeg = folder.resolve("photo.jpg");
        ImageIO.write(new BufferedImage(4, 3, BufferedImage.TYPE_INT_RGB), "jpg", jpeg.toFile());

        byte[] png = new PassThroughBackgroundRemover().removeBackground(jpeg.toString());

        assertTrue(PngSignature.isPng(png));
        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(png));
        assertNotNull(decoded);
        assertEquals(4, decoded.getWidth());
    }

    @Test
    void passThroughRejectsUnreadableFiles() throws IOException {
        Path text = folder.resolve("notes.png");
        Files.writeString(text, "not an image");
        PassThroughBackgroundRemover remover = new PassThroughBackgroundRemover();

        assertThrows(IllegalArgumentException.class, () -> remover.removeBackground(text.toString()));
        assertThrows(IllegalArgumentException.class,
                () -> remover.removeBackground(folder.resolve("missing.png").toString()));
    }
}