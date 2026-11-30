package view;

import entity.Companion;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionViewModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Companion scene. The default room is drawn locally and can be replaced by an image. */
public final class CompanionPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(54, 49, 55);
    private static final Color MUTED = new Color(103, 92, 92);
    private static final Color ACCENT = new Color(118, 79, 82);
    private final JPanel card = new RoundedCard();
    private JPanel focusHud;
    private JPanel musicOverlay;
    private JButton sessionsButton;
    private final JLabel name = new JLabel();
    private final JLabel userLabel = new JLabel();
    private final JLabel progress = new JLabel();
    private final JTextArea message = new JTextArea(3, 20);
    private final JTextField nameInput = new JTextField(14);
    private final JProgressBar progressBar = new JProgressBar(0, 6);
    private final JPanel editPanel = new JPanel(new BorderLayout(8, 0));
    private final JButton editButton = new JButton("Set your name");
    private final Image character;
    private Image sceneBackground;
    private CompanionController controller;

    public CompanionPanel() {
        super(null);
        setPreferredSize(new Dimension(1100, 700));
        setMinimumSize(new Dimension(900, 640));
        character = loadCharacter();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = label("YOUR STUDY COMPANION", 12, Font.BOLD, MUTED);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(15));
        name.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        name.setForeground(INK);
        name.setAlignmentX(LEFT_ALIGNMENT);
        name.setText(Companion.CHARACTER_NAME.toUpperCase(Locale.ROOT));
        card.add(name);
        card.add(Box.createVerticalStrut(4));
        JLabel description = label("Your study companion", 14, Font.PLAIN, MUTED);
        description.setAlignmentX(LEFT_ALIGNMENT);
        card.add(description);
        card.add(Box.createVerticalStrut(7));
        userLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        userLabel.setForeground(INK);
        userLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(userLabel);
        card.add(Box.createVerticalStrut(7));
        progress.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        progress.setForeground(MUTED);
        progress.setAlignmentX(LEFT_ALIGNMENT);
        card.add(progress);
        card.add(Box.createVerticalStrut(10));

        progressBar.setAlignmentX(LEFT_ALIGNMENT);
        progressBar.setForeground(ACCENT);
        progressBar.setBackground(new Color(227, 216, 207));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(320, 10));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        card.add(progressBar);
        card.add(Box.createVerticalStrut(24));

        message.setEditable(false);
        message.setFocusable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        message.setForeground(INK);
        message.setBackground(new Color(245, 236, 225));
        message.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 214, 202)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        message.setAlignmentX(LEFT_ALIGNMENT);
        message.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        card.add(message);
        card.add(Box.createVerticalStrut(20));

        JButton interact = new JButton("Interact");
        interact.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        interact.setForeground(Color.WHITE);
        interact.setBackground(ACCENT);
        interact.setOpaque(true);
        interact.setBorderPainted(false);
        interact.setFocusPainted(true);
        interact.setAlignmentX(LEFT_ALIGNMENT);
        interact.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        interact.addActionListener(event -> controller.interact());
        card.add(interact);
        card.add(Box.createVerticalStrut(14));

        editButton.setAlignmentX(LEFT_ALIGNMENT);
        editButton.addActionListener(event -> {
            editPanel.setVisible(!editPanel.isVisible());
            if (editPanel.isVisible()) {
                nameInput.requestFocusInWindow();
            }
        });
        card.add(editButton);

        editPanel.setOpaque(false);
        editPanel.setAlignmentX(LEFT_ALIGNMENT);
        editPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JButton rename = new JButton("Save your name");
        rename.addActionListener(event -> controller.setUserName(nameInput.getText()));
        nameInput.addActionListener(event -> controller.setUserName(nameInput.getText()));
        nameInput.getAccessibleContext().setAccessibleName("Your name");
        editPanel.add(nameInput, BorderLayout.CENTER);
        editPanel.add(rename, BorderLayout.EAST);
        editPanel.setVisible(false);
        card.add(Box.createVerticalStrut(8));
        card.add(editPanel);

        card.setPreferredSize(new Dimension(350, 460));
        add(card);
    }

    /** Adds the demo timer controls over the room without changing the background API. */
    public void setFocusOverlay(JPanel hud, JButton sessions) {
        if (focusHud != null) {
            remove(focusHud);
            remove(sessionsButton);
        }
        focusHud = hud;
        sessionsButton = sessions;
        add(hud);
        add(sessions);
        revalidate();
        repaint();
    }

    /** Adds a compact music view over the shared room. */
    public void setMusicOverlay(JPanel music) {
        if (musicOverlay != null) {
            remove(musicOverlay);
        }
        musicOverlay = music;
        add(music);
        revalidate();
        repaint();
    }

    @Override
    public void doLayout() {
        int margin = Math.max(20, Math.min(42, getWidth() / 28));
        int cardWidth = Math.min(350, getWidth() - 2 * margin);
        int cardHeight = Math.min(460, getHeight() - 110);
        card.setBounds(margin, Math.max(20, (getHeight() - cardHeight) / 2 - 15),
                cardWidth, cardHeight);
        if (focusHud != null) {
            Dimension size = focusHud.getPreferredSize();
            focusHud.setBounds(getWidth() - margin - size.width, margin, size.width, size.height);
            sessionsButton.setBounds(margin, getHeight() - 52, 150, 32);
        }
        if (musicOverlay != null) {
            int left = margin + cardWidth + 16;
            musicOverlay.setBounds(left, getHeight() - 100, getWidth() - left - margin, 84);
        }
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel result = new JLabel(text, SwingConstants.LEFT);
        result.setFont(new Font(Font.SANS_SERIF, style, size));
        result.setForeground(color);
        return result;
    }

    private Image loadCharacter() {
        URL resource = CompanionPanel.class.getResource("/companion/placeholder.png");
        if (resource != null) {
            try {
                return ImageIO.read(resource);
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }

    /** On the EDT, supply a background image or null to restore the default room. */
    public void setSceneBackground(Image background) {
        sceneBackground = background;
        repaint();
    }

    public void setController(CompanionController controller) {
        this.controller = controller;
    }

    public void display(CompanionViewModel model) {
        userLabel.setText(model.userName == null ? "Studying with: set your name"
                : "Studying with: " + model.userName);
        editButton.setText(model.userName == null ? "Set your name" : "Edit your name");
        progress.setText(model.progress + " points  ·  " + model.stage);
        progressBar.setValue(Math.min(model.progress, 6));
        progressBar.setToolTipText(model.progress >= 6
                ? "Final temporary stage unlocked"
                : model.progress + " of 6 points towards the final temporary stage");
        message.setText(model.message);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        if (sceneBackground == null) {
            paintDefaultRoom(g, width, height);
        } else {
            g.drawImage(sceneBackground, 0, 0, width, height, this);
        }
        paintCharacter(g, width, height);
        g.dispose();
    }

    private void paintDefaultRoom(Graphics2D g, int width, int height) {
        // "default-room": a locally drawn placeholder scene, with no external artwork.
        g.setPaint(new GradientPaint(0, 0, new Color(231, 213, 199),
                0, height, new Color(191, 158, 142)));
        g.fillRect(0, 0, width, height);
        int windowX = width * 62 / 100;
        int windowY = height * 11 / 100;
        int windowWidth = width * 29 / 100;
        int windowHeight = height * 48 / 100;
        g.setColor(new Color(245, 231, 213));
        g.fillRoundRect(windowX - 14, windowY - 14, windowWidth + 28, windowHeight + 28, 12, 12);
        g.setPaint(new GradientPaint(0, windowY, new Color(153, 169, 176),
                0, windowY + windowHeight, new Color(232, 190, 160)));
        g.fillRect(windowX, windowY, windowWidth, windowHeight);
        g.setColor(new Color(249, 232, 204, 170));
        g.fillOval(windowX + windowWidth * 65 / 100, windowY + windowHeight / 6, 55, 55);
        g.setStroke(new BasicStroke(9));
        g.setColor(new Color(245, 231, 213));
        g.drawLine(windowX + windowWidth / 2, windowY, windowX + windowWidth / 2, windowY + windowHeight);
        g.drawLine(windowX, windowY + windowHeight / 2, windowX + windowWidth, windowY + windowHeight / 2);
        g.setColor(new Color(133, 99, 90));
        g.fillRect(0, height * 79 / 100, width, height);
        g.setColor(new Color(173, 127, 107));
        g.fillRect(0, height * 77 / 100, width, height * 3 / 100);
        g.setColor(new Color(106, 73, 65));
        g.fillRoundRect(width * 49 / 100, height * 74 / 100, width * 48 / 100, height / 12, 18, 18);
        g.setColor(new Color(207, 169, 139));
        g.fillRoundRect(width * 48 / 100, height * 71 / 100, width * 50 / 100, height / 12, 18, 18);
        g.setColor(new Color(104, 127, 101));
        g.fillOval(width * 88 / 100, height * 55 / 100, width / 12, height / 7);
        g.fillOval(width * 84 / 100, height * 58 / 100, width / 12, height / 8);
        g.setColor(new Color(164, 111, 89));
        g.fillRoundRect(width * 88 / 100, height * 67 / 100, width / 16, height / 12, 8, 8);
    }

    private void paintCharacter(Graphics2D g, int width, int height) {
        int size = Math.min(width * 24 / 100, height * 35 / 100);
        int x = width * 72 / 100 - size / 2;
        int y = height * 86 / 100 - size;
        g.setColor(new Color(79, 55, 50, 40));
        g.fillOval(x + size / 10, y + size * 91 / 100, size * 8 / 10, size / 10);
        if (character != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            Shape previousClip = g.getClip();
            g.clip(new Ellipse2D.Double(x, y, size, size));
            g.drawImage(character, x, y, size, size, this);
            g.setClip(previousClip);
        } else {
            g.setColor(INK);
            g.drawString("Character image unavailable", x, y + size / 2);
        }
    }

    private static final class RoundedCard extends JPanel {
        private static final long serialVersionUID = 1L;

        RoundedCard() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(255, 251, 244, 242));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
