package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

/** Template Method: the room stays fixed while each variant paints the view through the window. */
abstract class StudyRoomBackdrop {
    static final StudyRoomBackdrop DEFAULT = new StudyRoomBackdrop() {
        @Override
        protected void paintOutdoors(Graphics2D sky, int width, int height) {
            fillSky(sky, width, height, new Color(153, 169, 176), new Color(232, 190, 160));
            sky.setColor(new Color(249, 232, 204, 170));
            sky.fillOval(width * 65 / 100, height / 6, 55, 55);
        }
    };

    final void paint(Graphics2D graphics, int width, int height) {
        graphics.setPaint(new GradientPaint(0, 0, new Color(231, 213, 199),
                0, height, new Color(191, 158, 142)));
        graphics.fillRect(0, 0, width, height);
        int windowX = width * 62 / 100;
        int windowY = height * 11 / 100;
        int windowWidth = width * 29 / 100;
        int windowHeight = height * 48 / 100;
        graphics.setColor(new Color(245, 231, 213));
        graphics.fillRoundRect(windowX - 14, windowY - 14, windowWidth + 28, windowHeight + 28, 12, 12);
        if (windowWidth > 0 && windowHeight > 0) {
            Graphics2D sky = (Graphics2D) graphics.create(windowX, windowY, windowWidth, windowHeight);
            try {
                paintOutdoors(sky, windowWidth, windowHeight);
            } finally {
                sky.dispose();
            }
        }
        graphics.setStroke(new BasicStroke(9));
        graphics.setColor(new Color(245, 231, 213));
        graphics.drawLine(windowX + windowWidth / 2, windowY, windowX + windowWidth / 2, windowY + windowHeight);
        graphics.drawLine(windowX, windowY + windowHeight / 2, windowX + windowWidth, windowY + windowHeight / 2);
        paintFurniture(graphics, width, height);
    }

    /** Receives a local graphics context clipped to the window opening. */
    protected abstract void paintOutdoors(Graphics2D sky, int width, int height);

    static void fillSky(Graphics2D sky, int width, int height, Color top, Color bottom) {
        sky.setPaint(new GradientPaint(0, 0, top, 0, height, bottom));
        sky.fillRect(0, 0, width, height);
    }

    private static void paintFurniture(Graphics2D graphics, int width, int height) {
        graphics.setColor(new Color(133, 99, 90));
        graphics.fillRect(0, height * 79 / 100, width, height);
        graphics.setColor(new Color(173, 127, 107));
        graphics.fillRect(0, height * 77 / 100, width, height * 3 / 100);
        graphics.setColor(new Color(106, 73, 65));
        graphics.fillRoundRect(width * 49 / 100, height * 74 / 100, width * 48 / 100, height / 12, 18, 18);
        graphics.setColor(new Color(207, 169, 139));
        graphics.fillRoundRect(width * 48 / 100, height * 71 / 100, width * 50 / 100, height / 12, 18, 18);
        graphics.setColor(new Color(104, 127, 101));
        graphics.fillOval(width * 88 / 100, height * 55 / 100, width / 12, height / 7);
        graphics.fillOval(width * 84 / 100, height * 58 / 100, width / 12, height / 8);
        graphics.setColor(new Color(164, 111, 89));
        graphics.fillRoundRect(width * 88 / 100, height * 67 / 100, width / 16, height / 12, 8, 8);
    }
}
