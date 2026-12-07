package data_access;

import use_case.Poster.PosterDataAccessInterface;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;

/**
 * Data Access Object for loading movie poster images from TMDB URLs.
 */
public final class PosterDataAccessObject
    implements PosterDataAccessInterface {

  /** Resource path to the default placeholder image. */
  private static final String DEFAULT_PLACEHOLDER_PATH = "/no_poster.png";

  /** Default width in pixels for generated placeholder images. */
  private static final int DEFAULT_WIDTH = 200;

  /** Default height in pixels for generated placeholder images. */
  private static final int DEFAULT_HEIGHT = 300;

  /** Red RGB component for placeholder background color. */
  private static final int BG_RED = 60;

  /** Green RGB component for placeholder background color. */
  private static final int BG_GREEN = 63;

  /** Blue RGB component for placeholder background color. */
  private static final int BG_BLUE = 65;

  /** Font size for placeholder label text. */
  private static final int FONT_SIZE = 16;

  /** Horizontal X offset in pixels for placeholder label text. */
  private static final int TEXT_OFFSET_X = 22;

  @Override
  public BufferedImage fetchPosterImage(final String posterUrl)
      throws IOException {
    URL url = URI.create(posterUrl).toURL();
    return ImageIO.read(url);
  }

  @Override
  public BufferedImage getDefaultPlaceholderImage() {
    try (InputStream is =
             getClass().getResourceAsStream(DEFAULT_PLACEHOLDER_PATH)) {
      if (is != null) {
        BufferedImage img = ImageIO.read(is);
        if (img != null) {
          return img;
        }
      }
    } catch (IOException ignored) {
      // Fall through to programmatic placeholder generation
    }
    return createFallbackPlaceholder();
  }

  private BufferedImage createFallbackPlaceholder() {
    BufferedImage placeholder = new BufferedImage(
        DEFAULT_WIDTH, DEFAULT_HEIGHT, BufferedImage.TYPE_INT_RGB);
    Graphics2D g2d = placeholder.createGraphics();
    g2d.setColor(new Color(BG_RED, BG_GREEN, BG_BLUE));
    g2d.fillRect(0, 0, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    g2d.setColor(Color.LIGHT_GRAY);
    g2d.setFont(new Font("SansSerif", Font.BOLD, FONT_SIZE));
    g2d.drawString("No Poster Available", TEXT_OFFSET_X,
        DEFAULT_HEIGHT / 2);
    g2d.dispose();
    return placeholder;
  }
}
