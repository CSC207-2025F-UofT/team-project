package data_access;

import use_case.export_stats.StatsImageExporter;
import use_case.view_profile.ViewProfileOutputData;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;

/**
 * Draws a stats card (username, countries tried, continent coverage, top-rated
 * countries) and saves it as a PNG image.
 */
public class PNGStatsExporter implements StatsImageExporter {

    private static final int WIDTH = 640;
    private static final int HEIGHT = 420;
    private static final Color BACKGROUND = new Color(250, 246, 238);
    private static final Color ACCENT = new Color(196, 74, 48);
    private static final Color TEXT = new Color(40, 40, 40);
    private static final Color MUTED = new Color(120, 120, 120);
    private static final Color BAR_BACKGROUND = new Color(230, 222, 208);

    @Override
    public void export(ViewProfileOutputData stats, String filePath) throws IOException {
        final BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // background and border
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(6));
        g.drawRect(3, 3, WIDTH - 7, HEIGHT - 7);

        // title and username
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        g.drawString("Food Passport", 32, 56);
        g.setColor(MUTED);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        g.drawString("@" + stats.getUsername(), 34, 84);

        // countries tried
        g.setColor(TEXT);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 44));
        final String tried = String.valueOf(stats.getCountriesTried());
        g.drawString(tried, 32, 150);
        final int triedWidth = g.getFontMetrics().stringWidth(tried);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
        g.drawString("/ " + stats.getTotalCountries() + " countries tried", 42 + triedWidth, 150);

        // continent coverage: one bar per continent
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString("Continents", 32, 196);
        int y = 214;
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        for (Map.Entry<String, Integer> entry : stats.getTriedByRegion().entrySet()) {
            final int total = stats.getTotalByRegion().get(entry.getKey());
            g.setColor(TEXT);
            g.drawString(entry.getKey(), 32, y + 12);
            g.setColor(BAR_BACKGROUND);
            g.fillRoundRect(150, y, 160, 14, 8, 8);
            g.setColor(ACCENT);
            g.fillRoundRect(150, y, Math.max(160 * entry.getValue() / total, entry.getValue() > 0 ? 8 : 0),
                    14, 8, 8);
            g.setColor(MUTED);
            g.drawString(entry.getValue() + " / " + total, 320, y + 12);
            y += 26;
        }

        // top-rated countries
        g.setColor(TEXT);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString("Top-rated countries", 400, 196);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        y = 226;
        int rank = 1;
        for (Map.Entry<String, Double> entry : stats.getTopRatedCountries().entrySet()) {
            g.setColor(TEXT);
            g.drawString(rank + ". " + entry.getKey(), 400, y);
            g.setColor(MUTED);
            g.drawString(String.format(Locale.ENGLISH, "%.1f / 5", entry.getValue()), 400, y + 18);
            y += 46;
            rank++;
        }

        g.dispose();

        final File file = new File(filePath);
        final File folder = file.getAbsoluteFile().getParentFile();
        if (folder == null || !folder.isDirectory()) {
            throw new IOException("Folder does not exist: " + folder);
        }
        if (!ImageIO.write(image, "png", file)) {
            throw new IOException("No PNG writer available");
        }
    }
}
