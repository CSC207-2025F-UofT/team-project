package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import use_case.weather.WeatherScene;

/** Draws and reuses four static background images on the Swing event thread. */
public final class WeatherBackgrounds {
    private static final int WIDTH = 1100;
    private static final int HEIGHT = 700;
    private static final Map<WeatherScene, StudyRoomBackdrop> STYLES = Map.of(
            WeatherScene.SUNNY, new Sunny(),
            WeatherScene.CLOUDY, new Cloudy(),
            WeatherScene.RAIN, new Rainy(),
            WeatherScene.SNOW, new Snowy());

    private final Map<WeatherScene, BufferedImage> images = new EnumMap<>(WeatherScene.class);

    /** Returns null for the default room, as expected by CompanionPanel. */
    public Image imageFor(WeatherScene scene) {
        if (scene == WeatherScene.DEFAULT) {
            return null;
        }
        return images.computeIfAbsent(scene, key -> render(STYLES.get(key)));
    }

    private static BufferedImage render(StudyRoomBackdrop backdrop) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            backdrop.paint(graphics, WIDTH, HEIGHT);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static void cloud(Graphics2D g, int x, int y, int size, Color color) {
        g.setColor(color);
        g.fillOval(x, y + size / 4, size, size / 2);
        g.fillOval(x + size / 4, y, size / 2, size * 3 / 4);
        g.fillOval(x + size / 2, y + size / 8, size * 3 / 4, size * 5 / 8);
    }

    private static final class Sunny extends StudyRoomBackdrop {
        @Override
        protected void paintOutdoors(Graphics2D sky, int width, int height) {
            fillSky(sky, width, height, new Color(78, 158, 207), new Color(236, 221, 173));
            int size = height / 4;
            sky.setColor(new Color(255, 229, 140, 100));
            sky.fillOval(width * 64 / 100 - 8, height / 7 - 8, size + 16, size + 16);
            sky.setColor(new Color(255, 234, 150));
            sky.fillOval(width * 64 / 100, height / 7, size, size);
        }
    }

    private static final class Cloudy extends StudyRoomBackdrop {
        @Override
        protected void paintOutdoors(Graphics2D sky, int width, int height) {
            fillSky(sky, width, height, new Color(127, 143, 157), new Color(191, 206, 212));
            cloud(sky, width / 13, height / 6, width / 2, new Color(214, 226, 229));
            cloud(sky, width / 2, height / 3, width / 3, new Color(232, 238, 237));
            cloud(sky, width / 4, height * 3 / 5, width / 2, new Color(209, 219, 222));
        }
    }

    private static final class Rainy extends StudyRoomBackdrop {
        @Override
        protected void paintOutdoors(Graphics2D sky, int width, int height) {
            fillSky(sky, width, height, new Color(53, 79, 105), new Color(94, 134, 156));
            cloud(sky, width / 6, height / 12, width * 3 / 5, new Color(101, 120, 145));
            sky.setStroke(new BasicStroke(2));
            sky.setColor(new Color(186, 227, 243, 185));
            for (int row = 0; row < 6; row++) {
                for (int drop = 0; drop < 11; drop++) {
                    int x = (drop * 37 + row * 21) % width;
                    int y = (row + 1) * height / 7 + (drop % 3) * 5;
                    sky.drawLine(x + 7, y, x, y + 16);
                }
            }
        }
    }

    private static final class Snowy extends StudyRoomBackdrop {
        @Override
        protected void paintOutdoors(Graphics2D sky, int width, int height) {
            fillSky(sky, width, height, new Color(128, 172, 208), new Color(213, 230, 243));
            sky.setColor(new Color(244, 250, 255));
            sky.fillOval(-width / 9, height * 76 / 100, width * 8 / 9, height / 2);
            sky.fillOval(width / 3, height * 79 / 100, width, height / 2);
            for (int flake = 0; flake < 63; flake++) {
                int x = (flake * 83 + 7) % width;
                int y = (flake * 53 + 10) % (height * 4 / 5);
                int size = 3 + flake % 5;
                sky.fillOval(x, y, size, size);
            }
        }
    }
}
