package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.URI;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import entity.GuessResult;
import entity.GuessResultDirection;
import interface_adapter.game.GameState;
import interface_adapter.game.GameViewModel;
import interface_adapter.submit_guess.SubmitGuessController;
import interface_adapter.start_round.StartRoundController;

/**
 * view for the game use case
 */
public class GameView extends JPanel implements PropertyChangeListener {
    private final GameViewModel viewModel;
    private final SubmitGuessController submitGuessController;

    private final ImagePanel imagePanel = new ImagePanel();
    private final JPanel imageButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel attemptsLabel = new JLabel(" ");
    private final JLabel scoreLabel = new JLabel(" ");
    private final JTextField guessField = new JTextField(20);
    private final JButton guessButton = new JButton("Guess");
    private final JButton playAgainButton = new JButton("Play again");
    private final DefaultListModel<GuessResult> guessModel = new DefaultListModel<>();
    private final JList<GuessResult> guessList = new JList<>(guessModel);

    // Translucent dark panel that holds the guess list
    private final JPanel guessPanel = new JPanel(new BorderLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(new Color(0, 0, 0, 150)); // last value is alpha, 0-255
            g.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g);
        }
    };

    private String currentImageURL = "";

    public GameView(
      GameViewModel viewModel,
      StartRoundController startRoundController,
      SubmitGuessController submitGuessController,
      int imageSize
    ) {
        this.viewModel = viewModel;
        this.submitGuessController = submitGuessController;

        this.setLayout(new BorderLayout(10, 10));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.add(attemptsLabel, BorderLayout.WEST);
        top.add(scoreLabel, BorderLayout.EAST);
        top.add(messageLabel, BorderLayout.SOUTH);

        // Image with overlays: image buttons top-left, guess list bottom-right.
        // Preferred size is only the starting size; the panel grows with the window.
        imagePanel.setPreferredSize(new Dimension(imageSize, imageSize));
        imagePanel.setLayout(new BorderLayout());

        imageButtons.setOpaque(false);
        JPanel topOverlay = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topOverlay.setOpaque(false);
        topOverlay.add(imageButtons);

        guessList.setOpaque(false);
        guessList.setCellRenderer(new GuessRenderer());

        JScrollPane guessScroll = new JScrollPane(guessList);
        guessScroll.setOpaque(false);
        guessScroll.getViewport().setOpaque(false);
        guessScroll.setBorder(null);

        guessPanel.setOpaque(false);
        guessPanel.add(guessScroll, BorderLayout.CENTER);
        guessPanel.setPreferredSize(new Dimension(240, 120));
        guessPanel.setVisible(false);

        JPanel bottomOverlay = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bottomOverlay.setOpaque(false);
        bottomOverlay.add(guessPanel);

        imagePanel.add(topOverlay, BorderLayout.NORTH);
        imagePanel.add(bottomOverlay, BorderLayout.SOUTH);

        JPanel bottom = new JPanel();
        bottom.add(guessField);
        bottom.add(guessButton);
        bottom.add(playAgainButton);

        this.add(top, BorderLayout.NORTH);
        this.add(imagePanel, BorderLayout.CENTER);
        this.add(bottom, BorderLayout.SOUTH);

        guessButton.addActionListener(e -> submitGuess());
        guessField.addActionListener(e -> submitGuess());
        playAgainButton.addActionListener(e -> startRoundController.execute());

        viewModel.addPropertyChangeListener(this);
    }

    private void submitGuess() {
        submitGuessController.execute(guessField.getText());
        guessField.setText("");
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        GameState state = viewModel.getState();

        messageLabel.setText(state.getMessage());
        attemptsLabel.setText("Attempts left: " + state.getAttemptsLeft());
        scoreLabel.setText(state.isRoundOver() ? "Score: " + state.getScore() : " ");

        if (!currentImageURL.equals(state.getImageURL())) {
            currentImageURL = state.getImageURL();
            showImage(currentImageURL);
        }

        updateImageButtons(state);

        guessModel.clear();
        for (GuessResult result : state.getGuessResults()) {
            guessModel.addElement(result);
        }
        guessPanel.setVisible(!state.getGuessResults().isEmpty());

        guessField.setEnabled(!state.isRoundOver());
        guessButton.setEnabled(!state.isRoundOver());
        playAgainButton.setVisible(state.isRoundOver());
    }

    private void updateImageButtons(GameState state) {
        imageButtons.removeAll();

        for (int i = 0; i < state.getImageCount(); i++) {
            int index = i;
            JToggleButton button = new JToggleButton(String.valueOf(i + 1));
            button.setPreferredSize(new Dimension(32, 24));
            button.setMargin(new Insets(0, 0, 0, 0));
            button.setSelected(i == state.getSelectedImage());
            button.setFocusable(false);
            button.addActionListener(e -> {
                viewModel.getState().selectImage(index);
                viewModel.firePropertyChanged();
            });
            imageButtons.add(button);
        }

        imageButtons.revalidate();
        imageButtons.repaint();
    }

    private void showImage(String imageURL) {
        try {
            Image image = ImageIO.read(URI.create(imageURL).toURL());
            imagePanel.setImage(image, image == null ? "Could not load image" : null);
        } catch (IOException | IllegalArgumentException e) {
            imagePanel.setImage(null, "Could not load image");
        }
    }

    /** Paints an image scaled to fit the panel, keeping its aspect ratio. */
    private static class ImagePanel extends JPanel {
        private Image image;
        private String errorText;

        void setImage(Image image, String errorText) {
            this.image = image;
            this.errorText = errorText;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
              RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,
              RenderingHints.VALUE_RENDER_QUALITY);

            if (image != null) {
                int iw = image.getWidth(null);
                int ih = image.getHeight(null);
                if (iw > 0 && ih > 0) {
                    double scale = Math.min((double) getWidth() / iw, (double) getHeight() / ih);
                    int w = (int) Math.round(iw * scale);
                    int h = (int) Math.round(ih * scale);
                    g2.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
                }
            } else if (errorText != null) {
                int textWidth = g2.getFontMetrics().stringWidth(errorText);
                g2.drawString(errorText, (getWidth() - textWidth) / 2, getHeight() / 2);
            }
            g2.dispose();
        }
    }

    /** Renders one guess as "name - distance km" followed by an arrow icon. */
    private static class GuessRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, false, false);
            GuessResult result = (GuessResult) value;

            setOpaque(false);
            setForeground(Color.WHITE);
            setHorizontalTextPosition(SwingConstants.LEFT);
            setIconTextGap(8);

            if (result.getDistance() == 0) {
                setText(result.getName());
                setIcon(null);
            } else {
                setText(result.getName() + " - " + result.getDistance() + " km");
                setIcon(new ArrowIcon(result.getDirection(), result.getDistance()));
            }
            return this;
        }
    }

    /** An arrow drawn with Java2D, coloured by how close the guess was. */
    private static class ArrowIcon implements Icon {
        private static final int SIZE = 16;
        private static final int CLOSE_KM = 500;    // at or below: green
        private static final int MEDIUM_KM = 2000;  // at or below: yellow, above: red

        private final GuessResultDirection direction;
        private final int distance;

        ArrowIcon(GuessResultDirection direction, int distance) {
            this.direction = direction;
            this.distance = distance;
        }

        private Color colorForDistance() {
            if (distance <= CLOSE_KM) {
                return new Color(60, 200, 90);    // green
            }
            if (distance <= MEDIUM_KM) {
                return new Color(255, 196, 0);    // yellow
            }
            return new Color(230, 60, 60);        // red
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x + SIZE / 2.0, y + SIZE / 2.0);

            double quarterTurns;
            switch (direction) {
                case RIGHT:
                    quarterTurns = 1;
                    break;
                case DOWN:
                    quarterTurns = 2;
                    break;
                case LEFT:
                    quarterTurns = 3;
                    break;
                default:
                    quarterTurns = 0;
            }
            g2.rotate(Math.PI / 2 * quarterTurns);

            // Arrow pointing up, centered on the origin
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(0, -7);
            arrow.lineTo(6, 0);
            arrow.lineTo(2.5, 0);
            arrow.lineTo(2.5, 7);
            arrow.lineTo(-2.5, 7);
            arrow.lineTo(-2.5, 0);
            arrow.lineTo(-6, 0);
            arrow.closePath();

            g2.setColor(colorForDistance());
            g2.fill(arrow);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }
}