package view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.function.Consumer;
import java.awt.event.ActionListener;

/**
 * The first screen: quiz title, a name box and a Start quiz button.
 * There is no use case behind it; Main decides what Start does.
 */
public class HomeView extends JPanel {
    public static final String VIEW_NAME = "home";

    private static final Color BACKGROUND = new Color(0xF7F4EE);
    private static final Color ACCENT = new Color(0x2D4A8A);
    private static final Color KICKER = new Color(0x6B4A0F);
    private static final Color FIELD_BORDER = new Color(0xB9B9B9);
    private static final Color ERROR = new Color(0xA12B2B);
    private static final int PADDING = 40;
    private static final int GAP = 14;
    private static final int FIELD_WIDTH = 300;
    private static final int FIELD_HEIGHT = 44;
    private static final int TITLE_WIDTH = 440;
    private static final float TITLE_SIZE = 30f;
    private static final float FIELD_TEXT_SIZE = 15f;

    private final JTextField nameField = new PillTextField();
    private final JButton startButton = new PillButton("Start quiz!");
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton editQuizButton = new JButton("Edit quiz");

    // What Start does with the typed name (set by Main)
    private Consumer<String> onStart = name -> { };

    public HomeView() {
        setBackground(BACKGROUND);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        JLabel kickerLabel = new JLabel("A UOFT BUZZFEED QUIZ");
        kickerLabel.setForeground(KICKER);

        // HTML lets the title wrap onto two centred lines
        JLabel titleLabel = new JLabel("<html><div style='text-align:center; width:" + TITLE_WIDTH + "px'>"
                + "Which UofT library will you meet the love of your life?</div></html>");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, TITLE_SIZE));
        titleLabel.setForeground(ACCENT);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);   // HTML labels stretch to the full width

        JLabel nameLabel = new JLabel("Your name");

        Dimension fieldSize = new Dimension(FIELD_WIDTH, FIELD_HEIGHT);
        nameField.setPreferredSize(fieldSize);
        nameField.setMaximumSize(fieldSize);
        nameField.setFont(nameField.getFont().deriveFont(FIELD_TEXT_SIZE));

        startButton.setFont(startButton.getFont().deriveFont(Font.BOLD, FIELD_TEXT_SIZE));
        errorLabel.setForeground(ERROR);

        // Start button or Enter in the name box -> start
        startButton.addActionListener(e -> start());
        nameField.addActionListener(e -> start());

        add(Box.createVerticalGlue());
        for (JComponent c : new JComponent[] {kickerLabel, titleLabel, nameLabel, nameField, startButton, errorLabel}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(c);
            add(Box.createVerticalStrut(GAP));
        }
        add(Box.createVerticalGlue());

        editQuizButton.setContentAreaFilled(false);
        editQuizButton.setBorderPainted(false);
        editQuizButton.setFocusPainted(false);
        editQuizButton.setForeground(ACCENT);
        editQuizButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editQuizButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(editQuizButton);
    }

    /** Sets what happens when the user starts the quiz with a (non-blank, trimmed) name. */
    public void setOnStart(Consumer<String> onStart) {
        this.onStart = onStart;
    }

    /** Sets what the Edit quiz link does. */
    public void addEditQuizListener(ActionListener listener) {
        editQuizButton.addActionListener(listener);
    }

    /** Empties the name box, ready for the next person. */
    public void clear() {
        nameField.setText("");
        errorLabel.setText(" ");
    }

    private void start() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Please enter a name.");
            return;
        }
        errorLabel.setText(" ");
        onStart.accept(name);
    }

    /** A text field with fully rounded ends. */
    private static class PillTextField extends JTextField {
        PillTextField() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, GAP, 0, GAP));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.setColor(FIELD_BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** A filled button with fully rounded ends. */
    private static class PillButton extends JButton {
        PillButton(String text) {
            super(text);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(0, PADDING - GAP, 0, PADDING - GAP));
        }

        // Sized from the current font, so it still fits after setFont()
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, FIELD_HEIGHT);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? ACCENT.darker() : ACCENT);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
