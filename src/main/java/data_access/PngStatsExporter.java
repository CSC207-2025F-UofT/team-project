package data_access;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageOutputStream;
import use_case.export_stats.StatsImageExporter;
import use_case.open_profile.OpenProfileOutputData;

/**
 * Draws a stats card and saves it as a PNG image. The card shows the user's countries tried,
 * coverage by continent, top-rated countries, stamps over the last five months and their latest new
 * country.
 */
public class PngStatsExporter implements StatsImageExporter {
    /** The card is laid out on a 500 x 600 grid and drawn at twice that size, so text is sharp. */
    private static final int WIDTH = 500;

    private static final int HEIGHT = 600;
    private static final int SCALE = 2;
    private static final int LEFT = 34;
    private static final int RIGHT = WIDTH - LEFT;
    private static final int MONTHS_SHOWN = 5;
    private static final int TOP_RATED_SHOWN = 3;

    private static final Color BACKGROUND = Color.WHITE;
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED = new Color(107, 114, 128);
    private static final Color ACCENT = new Color(217, 72, 15);
    private static final Color TRACK = new Color(245, 230, 222);

    private static final DateTimeFormatter EXPORT_DATE =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private final Clock clock;

    /** Creates an exporter that dates the card with the computer's clock. */
    public PngStatsExporter() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Creates an exporter that dates the card with the given clock.
     *
     * @param clock where today's date comes from (a fixed clock makes the card testable)
     */
    public PngStatsExporter(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void export(OpenProfileOutputData stats, String filePath) throws IOException {
        final File file = new File(filePath);
        final File folder = file.getAbsoluteFile().getParentFile();
        if (folder == null || !folder.isDirectory()) {
            throw new IOException("Folder does not exist: " + folder);
        }

        final BufferedImage image =
                new BufferedImage(WIDTH * SCALE, HEIGHT * SCALE, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = image.createGraphics();
        g.scale(SCALE, SCALE);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        final LocalDate today = LocalDate.now(clock);
        drawCard(g);
        drawHeader(g, stats);
        drawContinents(g, stats);
        drawTopRated(g, stats);
        drawStampsPerMonth(g, stats, YearMonth.from(today));
        drawFooter(g, stats, today);
        g.dispose();

        writePng(image, file);
    }

    /**
     * Saves the image as a brand-new file, so the operating system records it as created now
     * (overwriting an old file would keep the old file's created date). The PNG also stores its
     * creation time and a title, which image viewers show in the file's info.
     */
    private void writePng(BufferedImage image, File file) throws IOException {
        final ImageWriter writer = ImageIO.getImageWritersByFormatName("png").next();
        final ImageWriteParam param = writer.getDefaultWriteParam();
        final IIOMetadata metadata =
                writer.getDefaultImageMetadata(
                        ImageTypeSpecifier.createFromRenderedImage(image), param);
        final String created =
                ZonedDateTime.now(clock).format(DateTimeFormatter.RFC_1123_DATE_TIME);
        final IIOMetadataNode text = new IIOMetadataNode("tEXt");
        text.appendChild(textEntry("Title", "Food Passport stats card"));
        text.appendChild(textEntry("Creation Time", created));
        text.appendChild(textEntry("Software", "Food Passport"));
        final IIOMetadataNode root = new IIOMetadataNode("javax_imageio_png_1.0");
        root.appendChild(text);
        metadata.mergeTree("javax_imageio_png_1.0", root);

        // Write to a temporary file in the same folder first, then move it into place. An old file
        // with the same name is only replaced once the new image is fully written, and the result
        // is a brand-new file, so the system records it as created now.
        final Path target = file.toPath();
        final Path temp =
                Files.createTempFile(
                        target.toAbsolutePath().getParent(), ".food-passport-", ".png");
        try {
            try (ImageOutputStream output = ImageIO.createImageOutputStream(temp.toFile())) {
                writer.setOutput(output);
                writer.write(null, new IIOImage(image, null, metadata), param);
            }
            try {
                Files.move(
                        temp,
                        target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            writer.dispose();
            Files.deleteIfExists(temp);
        }
    }

    private static IIOMetadataNode textEntry(String keyword, String value) {
        final IIOMetadataNode entry = new IIOMetadataNode("tEXtEntry");
        entry.setAttribute("keyword", keyword);
        entry.setAttribute("value", value);
        return entry;
    }

    private static void drawCard(Graphics2D g) {
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(BORDER);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(8, 8, WIDTH - 16, HEIGHT - 16, 24, 24));
    }

    private static void drawHeader(Graphics2D g, OpenProfileOutputData stats) {
        // "Food Passport" in orange, with the @username underneath
        g.setColor(ACCENT);
        g.setFont(font(Font.BOLD, 24));
        g.drawString("Food Passport", LEFT, 60);
        g.setColor(TEXT);
        g.setFont(font(Font.PLAIN, 15));
        g.drawString("@" + stats.getUsername(), LEFT, 84);

        final String tried = String.valueOf(stats.getCountriesTried());
        g.setColor(ACCENT);
        g.setFont(font(Font.BOLD, 58));
        g.drawString(tried, LEFT - 2, 150);
        final int textX = LEFT + g.getFontMetrics().stringWidth(tried) + 10;

        g.setColor(TEXT);
        g.setFont(font(Font.PLAIN, 15));
        g.drawString("of " + stats.getTotalCountries() + " countries tried", textX, 126);
        final double percent =
                stats.getTotalCountries() == 0
                        ? 0
                        : 100.0 * stats.getCountriesTried() / stats.getTotalCountries();
        final int stamps = stats.getTotalStamps();
        g.setColor(MUTED);
        g.setFont(font(Font.PLAIN, 12));
        g.drawString(
                String.format(
                        Locale.ENGLISH,
                        "%.1f%% of the world · %d dish %s",
                        percent,
                        stamps,
                        stamps == 1 ? "stamp" : "stamps"),
                textX,
                146);
    }

    private static void drawContinents(Graphics2D g, OpenProfileOutputData stats) {
        sectionTitle(g, "Coverage by continent", LEFT, 190);

        // Most-tried continents first; ties go to the bigger continent, then A to Z
        final List<String> regions = new ArrayList<>(stats.getTriedByRegion().keySet());
        final Map<String, Integer> tried = stats.getTriedByRegion();
        final Map<String, Integer> total = stats.getTotalByRegion();
        regions.sort(
                (a, b) -> {
                    if (!tried.get(a).equals(tried.get(b))) {
                        return Integer.compare(tried.get(b), tried.get(a));
                    }
                    if (!total.get(a).equals(total.get(b))) {
                        return Integer.compare(total.get(b), total.get(a));
                    }
                    return a.compareTo(b);
                });

        final int barX = 155;
        final int barWidth = 242;
        final int barHeight = 10;
        int y = 216;
        g.setFont(font(Font.PLAIN, 12.5f));
        for (String region : regions) {
            final int count = tried.get(region);
            final int outOf = total.get(region);
            g.setColor(TEXT);
            g.drawString(region, LEFT, y);

            g.setColor(TRACK);
            g.fill(
                    new RoundRectangle2D.Double(
                            barX, y - 9, barWidth, barHeight, barHeight, barHeight));
            if (count > 0) {
                final double fill = Math.max(barHeight, (double) barWidth * count / outOf);
                g.setColor(ACCENT);
                g.fill(
                        new RoundRectangle2D.Double(
                                barX, y - 9, fill, barHeight, barHeight, barHeight));
            }

            g.setColor(MUTED);
            drawRightAligned(g, count + "/" + outOf, RIGHT, y);
            y += 25;
        }
    }

    private static void drawTopRated(Graphics2D g, OpenProfileOutputData stats) {
        sectionTitle(g, "Top-rated countries", LEFT, 385);
        int y = 411;
        int rank = 1;
        for (Map.Entry<String, Double> entry : stats.getTopRatedCountries().entrySet()) {
            if (rank > TOP_RATED_SHOWN) {
                break;
            }
            g.setFont(font(Font.PLAIN, 13));
            final String rating = String.format(Locale.ENGLISH, "%.1f", entry.getValue());
            final int nameRoom = 207 - g.getFontMetrics().stringWidth(rating) - 8 - LEFT;
            g.setColor(TEXT);
            g.drawString(fitText(g, rank + ".  " + entry.getKey(), nameRoom), LEFT, y);

            g.setColor(ACCENT);
            drawRightAligned(g, rating, 207, y);
            drawStar(g, 215, y - 9.5, 10);
            y += 24;
            rank++;
        }
    }

    private static void drawStampsPerMonth(
            Graphics2D g, OpenProfileOutputData stats, YearMonth thisMonth) {
        sectionTitle(g, "Stamps per month", 268, 385);

        final int[] counts = new int[MONTHS_SHOWN];
        int max = 0;
        for (int i = 0; i < MONTHS_SHOWN; i++) {
            final YearMonth month = thisMonth.minusMonths(MONTHS_SHOWN - 1 - i);
            counts[i] = stats.getStampsByMonth().getOrDefault(month, 0);
            max = Math.max(max, counts[i]);
        }

        final int bottom = 467;
        final int maxBarHeight = 58;
        final int barWidth = 24;
        for (int i = 0; i < MONTHS_SHOWN; i++) {
            final int centre = 288 + i * 40;
            final int height =
                    max == 0 ? 0 : Math.max(counts[i] > 0 ? 6 : 0, maxBarHeight * counts[i] / max);
            if (height > 0) {
                g.setColor(ACCENT);
                g.fill(
                        new RoundRectangle2D.Double(
                                centre - barWidth / 2.0, bottom - height, barWidth, height, 6, 6));
            }
            g.setColor(TEXT);
            g.setFont(font(Font.PLAIN, 11));
            drawCentred(g, String.valueOf(counts[i]), centre, bottom - height - 5);
            g.setColor(MUTED);
            drawCentred(
                    g,
                    thisMonth
                            .minusMonths(MONTHS_SHOWN - 1 - i)
                            .getMonth()
                            .getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    centre,
                    bottom + 18);
        }
    }

    private static void drawFooter(Graphics2D g, OpenProfileOutputData stats, LocalDate today) {
        g.setColor(BORDER);
        g.setStroke(new BasicStroke(1));
        g.drawLine(LEFT, 508, RIGHT, 508);

        if (stats.getLatestNewCountry() != null) {
            g.setColor(TEXT);
            g.setFont(font(Font.PLAIN, 12.5f));
            String line = "Latest new country: " + stats.getLatestNewCountry();
            if (stats.getLatestNewCountryDish() != null) {
                line += " (" + stats.getLatestNewCountryDish() + ")";
            }
            g.drawString(fitText(g, line, RIGHT - LEFT), LEFT, 538);
        }
        g.setColor(MUTED);
        g.setFont(font(Font.PLAIN, 10.5f));
        g.drawString("As of " + today.format(EXPORT_DATE), LEFT, 564);
    }

    private static void sectionTitle(Graphics2D g, String title, int x, int y) {
        g.setColor(TEXT);
        g.setFont(font(Font.BOLD, 15));
        g.drawString(title, x, y);
    }

    /** Draws a five-pointed star of the given size with its top-left corner at (x, y). */
    private static void drawStar(Graphics2D g, double x, double y, double size) {
        final Path2D star = new Path2D.Double();
        final double centreX = x + size / 2;
        final double centreY = y + size / 2 + size * 0.05;
        for (int i = 0; i < 10; i++) {
            final double radius = i % 2 == 0 ? size / 2 : size / 5;
            final double angle = Math.PI / 5 * i - Math.PI / 2;
            final double px = centreX + radius * Math.cos(angle);
            final double py = centreY + radius * Math.sin(angle);
            if (i == 0) {
                star.moveTo(px, py);
            } else {
                star.lineTo(px, py);
            }
        }
        star.closePath();
        g.fill(star);
    }

    /** Shortens text with "…" so it fits in the given width in the current font. */
    static String fitText(Graphics2D g, String text, int maxWidth) {
        final FontMetrics metrics = g.getFontMetrics();
        if (metrics.stringWidth(text) <= maxWidth) {
            return text;
        }
        final String ellipsis = "\u2026"; // horizontal ellipsis
        int end = text.length();
        while (end > 0
                && metrics.stringWidth(text.substring(0, end).trim() + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, end).trim() + ellipsis;
    }

    private static void drawRightAligned(Graphics2D g, String text, int right, int y) {
        g.drawString(text, right - g.getFontMetrics().stringWidth(text), y);
    }

    private static void drawCentred(Graphics2D g, String text, int centre, int y) {
        final FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centre - metrics.stringWidth(text) / 2, y);
    }

    private static Font font(int style, float size) {
        return new Font(Font.SANS_SERIF, style, 1).deriveFont(style, size);
    }
}
