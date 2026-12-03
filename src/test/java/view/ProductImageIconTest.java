package view;

import org.junit.jupiter.api.Test;

import java.awt.Dimension;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductImageIconTest {
    @Test
    void tallImageIsLimitedByBoxHeight() {
        assertEquals(new Dimension(140, 280), ProductImageIcon.fit(500, 1000, 220, 280));
    }

    @Test
    void wideImageIsLimitedByBoxWidth() {
        assertEquals(new Dimension(220, 110), ProductImageIcon.fit(1000, 500, 220, 280));
    }

    @Test
    void iconSizeDoesNotDependOnImageShape() {
        ProductImageIcon icon = new ProductImageIcon(
                new BufferedImage(1000, 500, BufferedImage.TYPE_INT_ARGB), 220, 280);

        assertEquals(220, icon.getIconWidth());
        assertEquals(280, icon.getIconHeight());
    }
}
