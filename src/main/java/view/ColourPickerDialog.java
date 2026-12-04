package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * A colour picker that shows a grid of swatches and a colour square side by side,
 * so the user can either click a swatch or select a colour from the square and adjust hue bar.
 */
public class ColourPickerDialog extends JDialog {

    private static final int SQUARE_SIZE = 180;
    private static final int HUE_BAR_WIDTH = 20;
    private static final int CELL = 12;
    private static final int GRID_COLUMNS = 16;
    private static final int GRID_ROWS = 9;
    private static final int RECENT_COUNT = 8;

    /** Colours chosen recently, while the app is running. */
    private static final List<Color> RECENT_COLOURS = new ArrayList<>();

    private float hue;
    private float saturation;
    private float brightness;

    private final SaturationBrightnessSquare square = new SaturationBrightnessSquare();
    private final HueBar hueBar = new HueBar();
    private final ColourSwatchButton preview = new ColourSwatchButton(34);
    private final JTextField hexField = new JTextField(8);
    private boolean updatingHexField;

    private Color result;

    /**
     * Shows the picker and waits for the user.
     * @param parent the window to show it over
     * @param initial the colour to start with
     * @return the chosen colour, or null if the user cancelled
     */
    public static Color pickColour(Component parent, Color initial) {
        final ColourPickerDialog dialog =
                new ColourPickerDialog(SwingUtilities.getWindowAncestor(parent), initial);
        dialog.setVisible(true);
        return dialog.result;
    }

    private ColourPickerDialog(Window owner, Color initial) {
        super(owner, "Choose a base colour", ModalityType.APPLICATION_MODAL);
        setColour(initial != null ? initial : Color.WHITE);

        final JPanel mainPanel = new JPanel(new BorderLayout(0, 14));
        mainPanel.setBorder(new EmptyBorder(16, 20, 14, 20));

        // The colour square and hue bar
        final JPanel squarePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        squarePanel.add(square);
        squarePanel.add(hueBar);

        // Colour swatches and recent colours
        final JPanel swatchesPanel = new JPanel();
        swatchesPanel.setLayout(new BoxLayout(swatchesPanel, BoxLayout.Y_AXIS));
        swatchesPanel.add(leftAligned(new JLabel("Swatches")));
        swatchesPanel.add(Box.createVerticalStrut(4));
        swatchesPanel.add(leftAligned(new SwatchGrid(swatchColours(), GRID_COLUMNS)));
        swatchesPanel.add(Box.createVerticalStrut(10));
        swatchesPanel.add(leftAligned(new JLabel("Recent")));
        swatchesPanel.add(Box.createVerticalStrut(4));
        swatchesPanel.add(leftAligned(new SwatchGrid(recentColours(), RECENT_COUNT)));

        final JPanel centrePanel = new JPanel(new BorderLayout(20, 0));
        centrePanel.add(squarePanel, BorderLayout.WEST);
        centrePanel.add(swatchesPanel, BorderLayout.CENTER);
        mainPanel.add(centrePanel, BorderLayout.CENTER);

        // The chosen colour, its hex code, and the buttons
        preview.setEnabled(false);
        preview.setCursor(Cursor.getDefaultCursor());
        final JPanel chosenPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chosenPanel.add(new JLabel("Colour:"));
        chosenPanel.add(preview);
        chosenPanel.add(hexField);

        final JButton cancelButton = new JButton("Cancel");
        final JButton chooseButton = new JButton("Choose");
        final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(chooseButton);

        final JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(chosenPanel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        hexField.addActionListener(e -> applyHexField());
        hexField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyHexField();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyHexField();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyHexField();
            }
        });
        cancelButton.addActionListener(e -> dispose());
        chooseButton.addActionListener(e -> {
            result = currentColour();
            remember(result);
            dispose();
        });
        getRootPane().setDefaultButton(chooseButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setContentPane(mainPanel);
        updateDisplays();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static JComponent leftAligned(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    // Current colour!
    private Color currentColour() {
        return Color.getHSBColor(hue, saturation, brightness);
    }

    /**
     * Changes the colour being edited, i.e. when a swatch is clicked.
     */
    private void setColour(Color colour) {
        final float[] hsb = Color.RGBtoHSB(colour.getRed(), colour.getGreen(), colour.getBlue(), null);
        if (hsb[1] > 0) {
            hue = hsb[0];
        }
        saturation = hsb[1];
        brightness = hsb[2];
    }

    /**
     * Shows the current colour in the square, hue bar, preview and hex box.
     */
    private void updateDisplays() {
        square.refresh();
        hueBar.repaint();
        preview.setColour(currentColour());
        updatingHexField = true;
        hexField.setText(toHex(currentColour()));
        updatingHexField = false;
    }

    private void applyHexField() {
        if (updatingHexField) {
            return;
        }
        final String text = hexField.getText().trim();
        if (text.matches("#[0-9A-Fa-f]{6}")) {
            setColour(Color.decode(text));
            square.refresh();
            hueBar.repaint();
            preview.setColour(currentColour());
        }
    }

    private void chooseSwatch(Color colour) {
        setColour(colour);
        updateDisplays();
    }

    static String toHex(Color colour) {
        return String.format("#%02X%02X%02X", colour.getRed(), colour.getGreen(), colour.getBlue());
    }

    private static void remember(Color colour) {
        RECENT_COLOURS.remove(colour);
        RECENT_COLOURS.add(0, colour);
        while (RECENT_COLOURS.size() > RECENT_COUNT) {
            RECENT_COLOURS.remove(RECENT_COLOURS.size() - 1);
        }
    }

    private static List<Color> recentColours() {
        final List<Color> colours = new ArrayList<>(RECENT_COLOURS);
        while (colours.size() < RECENT_COUNT) {
            colours.add(null);   // empty slot
        }
        return colours;
    }

    /**
     * The colour swatches: a column of greys, then 15 hues from light to dark (top to bottom).
     */
    private static List<Color> swatchColours() {
        final float[] saturations = {0.2f, 0.4f, 0.6f, 0.8f, 1f, 1f, 1f, 1f, 1f};
        final float[] brightnesses = {1f, 1f, 1f, 1f, 1f, 0.8f, 0.6f, 0.42f, 0.25f};
        final List<Color> colours = new ArrayList<>();
        for (int row = 0; row < GRID_ROWS; row++) {
            final float grey = 1f - row / (float) (GRID_ROWS - 1);
            colours.add(Color.getHSBColor(0, 0, grey));
            for (int column = 1; column < GRID_COLUMNS; column++) {
                final float h = (column - 1) / (float) (GRID_COLUMNS - 1);
                colours.add(Color.getHSBColor(h, saturations[row], brightnesses[row]));
            }
        }
        return colours;
    }

    /**
     * left to right is saturation (grey to full colour),
     * top to bottom is brightness (bright to black), for the current hue.
     */
    private class SaturationBrightnessSquare extends JComponent {
        private BufferedImage image;
        private float imageHue = -1;

        SaturationBrightnessSquare() {
            setPreferredSize(new Dimension(SQUARE_SIZE, SQUARE_SIZE));
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            final MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    pick(e.getX(), e.getY());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    pick(e.getX(), e.getY());
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private void pick(int x, int y) {
            saturation = clamp(x / (float) (SQUARE_SIZE - 1));
            brightness = 1f - clamp(y / (float) (SQUARE_SIZE - 1));
            updateDisplays();
        }

        void refresh() {
            if (imageHue != hue) {
                image = new BufferedImage(SQUARE_SIZE, SQUARE_SIZE, BufferedImage.TYPE_INT_RGB);
                for (int y = 0; y < SQUARE_SIZE; y++) {
                    for (int x = 0; x < SQUARE_SIZE; x++) {
                        image.setRGB(x, y, Color.HSBtoRGB(hue, x / (float) (SQUARE_SIZE - 1),
                                1f - y / (float) (SQUARE_SIZE - 1)));
                    }
                }
                imageHue = hue;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (image == null) {
                refresh();
            }
            final Graphics2D g2 = (Graphics2D) g.create();
            g2.drawImage(image, 0, 0, null);
            g2.setColor(Color.GRAY);
            g2.drawRect(0, 0, SQUARE_SIZE - 1, SQUARE_SIZE - 1);

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            final int x = Math.round(saturation * (SQUARE_SIZE - 1));
            final int y = Math.round((1f - brightness) * (SQUARE_SIZE - 1));
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(brightness > 0.6f ? Color.BLACK : Color.WHITE);
            g2.drawOval(x - 6, y - 6, 12, 12);
            g2.dispose();
        }
    }

    private class HueBar extends JComponent {

        HueBar() {
            setPreferredSize(new Dimension(HUE_BAR_WIDTH, SQUARE_SIZE));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    pick(e.getY());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    pick(e.getY());
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private void pick(int y) {
            hue = clamp(y / (float) (SQUARE_SIZE - 1));
            if (saturation == 0) {
                saturation = 1f;
                brightness = Math.max(brightness, 0.5f);
            }
            updateDisplays();
        }

        @Override
        protected void paintComponent(Graphics g) {
            for (int y = 0; y < SQUARE_SIZE; y++) {
                g.setColor(Color.getHSBColor(y / (float) (SQUARE_SIZE - 1), 1f, 1f));
                g.drawLine(0, y, HUE_BAR_WIDTH - 1, y);
            }
            g.setColor(Color.GRAY);
            g.drawRect(0, 0, HUE_BAR_WIDTH - 1, SQUARE_SIZE - 1);

            // A marker shows the current hue
            final int y = Math.round(hue * (SQUARE_SIZE - 1));
            g.setColor(Color.WHITE);
            g.drawRect(0, y - 2, HUE_BAR_WIDTH - 1, 4);
            g.setColor(Color.BLACK);
            g.drawRect(1, y - 1, HUE_BAR_WIDTH - 3, 2);
        }
    }

    /**
     * A grid of small swatches. Clicking one picks its colour.
     */
    private class SwatchGrid extends JComponent {
        private final List<Color> colours;
        private final int columns;

        SwatchGrid(List<Color> colours, int columns) {
            this.colours = colours;
            this.columns = columns;
            final int rows = (colours.size() + columns - 1) / columns;
            final Dimension size = new Dimension(columns * (CELL + 1) + 1, rows * (CELL + 1) + 1);
            setPreferredSize(size);
            setMaximumSize(size);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    final Color colour = colourAt(e.getX(), e.getY());
                    if (colour != null) {
                        chooseSwatch(colour);
                    }
                }
            });
        }

        private Color colourAt(int x, int y) {
            final int column = (x - 1) / (CELL + 1);
            final int row = (y - 1) / (CELL + 1);
            final int index = row * columns + column;
            if (x < 1 || y < 1 || column >= columns || index >= colours.size()) {
                return null;
            }
            return colours.get(index);
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            final Color colour = colourAt(e.getX(), e.getY());
            return colour == null ? null : toHex(colour);
        }

        @Override
        protected void paintComponent(Graphics g) {
            for (int i = 0; i < colours.size(); i++) {
                final int x = 1 + (i % columns) * (CELL + 1);
                final int y = 1 + (i / columns) * (CELL + 1);
                final Color colour = colours.get(i);
                g.setColor(colour != null ? colour : Color.WHITE);
                g.fillRect(x, y, CELL, CELL);
                g.setColor(colour != null ? colour.darker() : Color.LIGHT_GRAY);
                g.drawRect(x - 1, y - 1, CELL + 1, CELL + 1);
            }
        }
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
