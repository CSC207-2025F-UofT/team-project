package view;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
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
                new BufferedImage(1000, 500, BufferedImage.TYPE_INT_ARGB), 220, 280, 1.0);

        assertEquals(220, icon.getIconWidth());
        assertEquals(280, icon.getIconHeight());
    }

    @Test
    void storedPixelsFollowDisplayScale() {
        BufferedImage source = new BufferedImage(1000, 500, BufferedImage.TYPE_INT_ARGB);

        assertEquals(new Dimension(220, 110),
                new ProductImageIcon(source, 220, 280, 1.0).storedSize());
        assertEquals(new Dimension(330, 165),
                new ProductImageIcon(source, 220, 280, 1.5).storedSize());
    }

    @Test
    void fitWidthMakesAWideImageShort() {
        assertEquals(new Dimension(244, 122), ProductImageIcon.fitWidth(1000, 500, 244, 488));
    }

    @Test
    void fitWidthMakesATallImageTall() {
        assertEquals(new Dimension(244, 366), ProductImageIcon.fitWidth(400, 600, 244, 488));
    }

    @Test
    void fitWidthCapsAVeryTallImage() {
        assertEquals(new Dimension(244, 488), ProductImageIcon.fitWidth(500, 2000, 244, 488));
    }

    @Test
    void cropKeepsAWholeImageThatAlreadyHasTheBoxShape() {
        assertEquals(new Rectangle(0, 0, 400, 600), ProductImageIcon.cropTo(400, 600, 244, 366));
    }

    @Test
    void cropTrimsTheTopAndBottomOfAnImageTallerThanTheCap() {
        assertEquals(new Rectangle(0, 500, 500, 1000),
                ProductImageIcon.cropTo(500, 2000, 244, 488));
    }

    @Test
    void cropTrimsTheSidesOfAnImageWiderThanTheBox() {
        assertEquals(new Rectangle(296, 0, 407, 500), ProductImageIcon.cropTo(1000, 500, 244, 300));
    }

    @Test
    void fitWidthIconIsTheBoxWidthAndFollowsTheImageHeight() {
        ProductImageIcon icon = ProductImageIcon.create(
                new BufferedImage(1000, 500, BufferedImage.TYPE_INT_ARGB), 244, 488, 1.0,
                ProductImageIcon.Scaling.FIT_WIDTH);

        assertEquals(244, icon.getIconWidth());
        assertEquals(122, icon.getIconHeight());
    }

    @Test
    void fitWidthEnlargesASmallImageOnScreen() {
        ProductImageIcon icon = ProductImageIcon.create(
                new BufferedImage(100, 150, BufferedImage.TYPE_INT_ARGB), 244, 488, 1.0,
                ProductImageIcon.Scaling.FIT_WIDTH);

        assertEquals(244, icon.getIconWidth());
        assertEquals(366, icon.getIconHeight());
    }

    @Test
    void fitScalingMatchesTheFittingConstructor() {
        BufferedImage source = new BufferedImage(1000, 500, BufferedImage.TYPE_INT_ARGB);

        assertEquals(new ProductImageIcon(source, 220, 280, 1.0).storedSize(),
                ProductImageIcon.create(source, 220, 280, 1.0, ProductImageIcon.Scaling.FIT)
                        .storedSize());
    }

    @Test
    void smallImageIsEnlargedOnceToTheScreenPixelsItCovers() {
        BufferedImage source = new BufferedImage(100, 50, BufferedImage.TYPE_INT_ARGB);

        // Fitted to 220 x 110, at 125% display scaling.
        assertEquals(new Dimension(275, 138),
                new ProductImageIcon(source, 220, 280, 1.25).storedSize());
    }

    @Test
    void paintCoversExactlyTheIconsScreenArea() {
        BufferedImage source = new BufferedImage(40, 80, BufferedImage.TYPE_INT_RGB);
        Graphics2D sourceGraphics = source.createGraphics();
        sourceGraphics.setColor(Color.RED);
        sourceGraphics.fillRect(0, 0, 40, 80);
        sourceGraphics.dispose();
        ProductImageIcon icon = ProductImageIcon.create(source, 100, 488, 1.25,
                ProductImageIcon.Scaling.FIT_WIDTH);
        BufferedImage screen = new BufferedImage(200, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = screen.createGraphics();
        graphics.scale(1.25, 1.25);

        icon.paintIcon(null, graphics, 8, 4);
        graphics.dispose();

        // The 100 x 200 icon at (8, 4) covers device pixels 10..134 across and 5..254 down.
        assertEquals(Color.RED.getRGB(), screen.getRGB(10, 5));
        assertEquals(Color.RED.getRGB(), screen.getRGB(134, 254));
        assertEquals(Color.BLACK.getRGB(), screen.getRGB(9, 5));
        assertEquals(Color.BLACK.getRGB(), screen.getRGB(135, 254));
        assertEquals(Color.BLACK.getRGB(), screen.getRGB(10, 255));
    }
}
