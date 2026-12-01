package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class FrisbeeGameView extends JPanel {

    public static final String VIEW_NAME = "frisbee game";

    private final JButton pauseButton = new JButton("Pause");
    private final JLabel timeLabel = new JLabel("Time: 0 seconds");
    private final PlayArea playArea = new PlayArea();
    private final JButton exitButton = new JButton("Exit");

    public FrisbeeGameView() {
        setLayout(new BorderLayout());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(exitButton);
        toolbar.add(pauseButton);
        toolbar.add(timeLabel);

        add(toolbar, BorderLayout.NORTH);
        add(playArea, BorderLayout.CENTER);
    }

    public void setExitAction(Runnable action) {
        exitButton.addActionListener(event -> action.run());
    }

    public void setPauseAction(Runnable action) {
        pauseButton.addActionListener(event -> action.run());
    }

    public void setPetImage(Image image) {
        playArea.petImage = image;
        playArea.repaint();
    }

    private static class PlayArea extends JPanel {

        private int frisbeeX = 200;
        private int frisbeeY = 200;
        private BufferedImage backgroundImage;
        private Image petImage;
        private double petX = 100;
        private double petY = 100;
        private static final int PET_RADIUS = 35;

        PlayArea() {
            setBackground(new Color(210, 235, 200));
            URL resource = FrisbeeGameView.class.getResource(
                    "/image/summer-park.jpg"
            );

            if (resource != null) {
                try {
                    backgroundImage = ImageIO.read(resource);
                } catch (IOException exception) {
                    System.err.println("Could not load the park background.");
                }
            }

            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent event) {
                    updateFrisbee(event);
                }

                @Override
                public void mouseDragged(MouseEvent event) {
                    updateFrisbee(event);
                }

                private void updateFrisbee(MouseEvent event) {
                    frisbeeX = event.getX();
                    frisbeeY = event.getY();
                    repaint();
                }
            };

            addMouseMotionListener(mouseHandler);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g2 = (Graphics2D) graphics.create();

            try {
                if (backgroundImage != null) {
                    double scale = Math.max(
                            (double) getWidth() / backgroundImage.getWidth(),
                            (double) getHeight() / backgroundImage.getHeight()
                    );

                    int width = (int) Math.ceil(backgroundImage.getWidth() * scale);
                    int height = (int) Math.ceil(backgroundImage.getHeight() * scale);

                    int x = (getWidth() - width) / 2;
                    int y = (getHeight() - height) / 2;

                    g2.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR
                    );

                    g2.drawImage(backgroundImage, x, y, width, height, null);
                }
                int petLeft = (int) Math.round(petX) - PET_RADIUS;
                int petTop = (int) Math.round(petY) - PET_RADIUS;
                int petSize = PET_RADIUS * 2;

                Graphics2D petGraphics = (Graphics2D) g2.create();

                try {
                    // Display the pet inside a circle.
                    petGraphics.clip(new java.awt.geom.Ellipse2D.Double(
                            petLeft, petTop, petSize, petSize
                    ));

                    if (petImage != null) {
                        petGraphics.drawImage(
                                petImage,
                                petLeft, petTop,
                                petSize, petSize,
                                this
                        );
                    } else {
                        petGraphics.setColor(Color.GRAY);
                        petGraphics.fillOval(petLeft, petTop, petSize, petSize);
                    }
                } finally {
                    petGraphics.dispose();
                }

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(petLeft, petTop, petSize, petSize);

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.ORANGE);
                g2.fillOval(frisbeeX - 18, frisbeeY - 18, 36, 36);

                g2.setColor(Color.WHITE);
                g2.drawOval(frisbeeX - 12, frisbeeY - 12, 24, 24);
            } finally {
                g2.dispose();
            }
        }
    }
}