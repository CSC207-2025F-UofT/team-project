package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

/**
 * The game's look, kept in one place: its colours and fonts, and small
 * helpers that make a button, a heading or a card the same way on every
 * screen. A screen asks Theme for its parts and never picks a colour or
 * a font size itself, so changing the look means changing this file.
 */
public final class Theme {

    /** Behind everything. */
    public static final Color BACKGROUND = new Color(243, 245, 250);
    /** Panels that hold content, and the plain buttons. */
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(214, 220, 231);
    /** Normal text. */
    public static final Color INK = new Color(28, 37, 54);
    /** Quieter text: hints, notes and things that are switched off. */
    public static final Color MUTED = new Color(104, 114, 131);
    /** The main colour: titles, the button a screen wants pressed. */
    public static final Color NAVY = new Color(0, 42, 92);
    public static final Color GOOD = new Color(22, 138, 74);
    public static final Color WARNING = new Color(214, 126, 10);
    public static final Color BAD = new Color(198, 40, 40);
    /** What a button that cannot be pressed is filled with. */
    public static final Color DISABLED = new Color(229, 232, 239);

    private static final String FONT_NAME = "SansSerif";
    public static final Font TEXT_FONT = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font(FONT_NAME, Font.PLAIN, 12);
    public static final Font HEADING_FONT = new Font(FONT_NAME, Font.BOLD, 20);
    public static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, 40);

    /** The gap between a screen's edge and what is on it. */
    public static final int PADDING = 16;
    /** The gap between two buttons that sit next to each other. */
    public static final int GAP = 8;

    private Theme() {
        // Only static helpers, so nobody needs to make one.
    }

    /**
     * Sets the look of the standard Swing parts (text boxes, tables,
     * scroll bars, popups) so they match on every computer. Called once
     * by Main, before any screen is built.
     */
    public static void install() {
        // These have to be set before the look and feel is loaded.
        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusFocus", new Color(95, 150, 220));
        UIManager.put("nimbusSelectionBackground", NAVY);
        UIManager.put("text", INK);
        UIManager.put("defaultFont", TEXT_FONT);
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ex) {
            // The game still works with whatever look this computer has.
        }
    }

    /** The button a screen most wants pressed, e.g. "New Game". */
    public static JButton primaryButton(String text) {
        return new RoundButton(text, NAVY, Color.WHITE, null);
    }

    /** An ordinary button. */
    public static JButton button(String text) {
        return new RoundButton(text, CARD, INK, BORDER);
    }

    /** A button for something that throws work away, e.g. "Quit Game". */
    public static JButton dangerButton(String text) {
        return new RoundButton(text, CARD, BAD, BORDER);
    }

    /** The big name on the login screen and the main menu. */
    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(NAVY);
        return label;
    }

    /** The name of a screen or of the thing it is about. */
    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING_FONT);
        label.setForeground(NAVY);
        return label;
    }

    /** Normal text. */
    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TEXT_FONT);
        label.setForeground(INK);
        return label;
    }

    /** Quieter text, for hints and notes. */
    public static JLabel note(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TEXT_FONT);
        label.setForeground(MUTED);
        return label;
    }

    /** Where an error message goes. Starts empty but keeps its height. */
    public static JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(TEXT_FONT);
        label.setForeground(BAD);
        return label;
    }

    /** A see-through panel, for grouping things on the page background. */
    public static JPanel clearPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    /** A white panel with a thin outline that holds a block of content. */
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                padding(PADDING)));
        return panel;
    }

    /** Empty space of the same size on all four sides. */
    public static Border padding(int size) {
        return BorderFactory.createEmptyBorder(size, size, size, size);
    }

    /**
     * Text to read that can be several lines long. A text area (not a
     * label) so it wraps, and so text from the LLM is never read as HTML.
     */
    public static JTextArea readOnlyText() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(TEXT_FONT);
        area.setForeground(INK);
        area.setBorder(BorderFactory.createEmptyBorder());
        return area;
    }

    /** Gives a box the player types into the same thin outline as a card. */
    public static void styleField(JTextComponent field) {
        field.setFont(TEXT_FONT);
        field.setForeground(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    /** Taller rows and a flat bold header, for the transcript and the lists of saves and runs. */
    public static void styleTable(JTable table) {
        table.setFont(TEXT_FONT);
        table.setForeground(INK);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        // Save names and replies are typed by people (or the LLM), so a
        // cell must never read its text as HTML.
        DefaultTableCellRenderer cells = new DefaultTableCellRenderer();
        cells.putClientProperty("html.disable", Boolean.TRUE);
        table.setDefaultRenderer(Object.class, cells);

        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                // The standard renderer resets these every time, so set them after it.
                setFont(BOLD_FONT);
                setForeground(NAVY);
                setBackground(DISABLED);
                setBorder(BorderFactory.createEmptyBorder(7, 6, 7, 6));
                return this;
            }
        });
    }

    /** Puts a table or a text box in a scroll pane with the same thin outline as a card. */
    public static JScrollPane scrollPane(Component content) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(CARD);
        return scrollPane;
    }
}
