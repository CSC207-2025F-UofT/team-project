package view;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.assertTrue;

class WebpImageReaderTest {
    @Test
    void imageIoHasAReaderForWebp() {
        assertTrue(ImageIO.getImageReadersBySuffix("webp").hasNext());
    }
}
