package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.edit_card.EditCardController;
import interface_adapter.edit_card.EditCardViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.settings.SettingsViewModel;
import view.components.LabelHoverZoom;
import view.components.OutlinedLabel;
import view.components.PillButton;
import view.components.SpinningIconButton;
import view.style.FontLoader;
import view.style.IconLoader;
import view.style.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.text.View;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Shows one flash card the way it is studied: a rounded card with the front (title, divider, question)
 * or the back (answer), a Flip button to turn it over and an Edit button that makes the text on the
 * card editable. While editing, the Edit button becomes Save.
 */
public class EditCardView extends JPanel {

    private static final double BASE_W = 651.0;
    private static final double BASE_H = 394.0;
    private static final String DEFAULT_TITLE = "Card";

    private final double s;
    private final EditCardController controller;
    private final EditCardViewModel viewModel;
    private final PropertyChangeListener listener = this::displayResult;

    private final OutlinedLabel titleFlash;
    private final SpinningIconButton settingsButton;
    private final CardFace card;
    private final JTextPane textPane = new JTextPane();
    private final JScrollPane textScroll;
    private final PillButton flipButton;
    private final PillButton editButton;
    private final PillButton cancelButton;
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    private final Font cardFont;
    private final Font titleFont;

    private Rectangle textRegion = new Rectangle();

    // what is on screen
    private Integer selectedDeckId;
    private Integer selectedCardId;
    private String cardTitle = DEFAULT_TITLE;
    private String question = "";           // last saved values
    private String answer = "";
    private String draftQuestion = "";      // what the editor holds while editing
    private String draftAnswer = "";
    private boolean showingBack = false;
    private boolean editing = false;
    private boolean loadingText = false;    // ignore document events while text is set from code
    private boolean recenterPending = false;

    private int sc(double v) { return (int) Math.round(v * s); }

    private void styleAndFit(OutlinedLabel label, double strokeW, Font f, int shadowX, int shadowY) {
        label.setFont(f);
        label.setStrokeWidth((float) (strokeW * s));
        label.setShadowColor(new Color(0, 20, 40, 150));
        label.setShadowOffset(sc(shadowX), sc(shadowY));
        FontMetrics fm = label.getFontMetrics(f);
        int pad = sc(8);
        label.setSize(fm.stringWidth(label.getText()) + 2 * pad, fm.getHeight() + 2 * pad);
    }

    public EditCardView(int width, ViewManagerModel viewManagerModel,
                        EditCardController controller, EditCardViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;
        s = width / BASE_W;
        int height = sc(BASE_H);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));

        // --- Flash title (top-left, click to go home) ---
        titleFlash = new OutlinedLabel("FlashShare");
        Font f1 = FontLoader.loadDamion((float) (26f * s));
        styleAndFit(titleFlash, 0.9, f1, 2, 3);
        titleFlash.setLocation(0, 0);
        LabelHoverZoom.attach(titleFlash, f1, (float) (0.9 * s), sc(2), sc(3), sc(8), 1.08,
                () -> viewManagerModel.navigate(HomeViewModel.VIEW_NAME, false));

        // --- Settings button (top-right) ---
        int margin = sc(10);
        int settingsSlot = sc(40);
        int lift = sc(8);
        int iconSize = settingsSlot - sc(6);
        ImageIcon rawIcon = IconLoader.load("settings2.jpeg");
        Image scaledIcon = rawIcon.getImage().getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH);
        settingsButton = new SpinningIconButton(scaledIcon);
        settingsButton.setSize(settingsSlot, settingsSlot);
        settingsButton.setToolTipText("Settings");
        settingsButton.setLocation(width - margin - settingsSlot,
                margin - lift + (titleFlash.getHeight() - settingsSlot) / 2);
        settingsButton.addActionListener(e ->
                viewManagerModel.navigate(SettingsViewModel.VIEW_NAME, true));

        // --- The card ---
        cardFont = FontLoader.loadAdlam((float) (17f * s));
        titleFont = FontLoader.loadAdlam((float) (24f * s)).deriveFont(Font.BOLD);
        int cardW = sc(366);
        int cardH = sc(216);
        card = new CardFace();
        card.setLayout(null);
        card.setBounds((width - cardW) / 2, sc(105), cardW, cardH);

        textPane.setFont(cardFont);
        textPane.setOpaque(false);
        textPane.setBackground(new Color(0, 0, 0, 0));
        textPane.setEditable(false);
        textPane.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { onTextEdited(); }
            @Override public void removeUpdate(DocumentEvent e)  { onTextEdited(); }
            @Override public void changedUpdate(DocumentEvent e) { onTextEdited(); }
        });
        textScroll = new JScrollPane(textPane,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        textScroll.setBorder(null);
        textScroll.setOpaque(false);
        textScroll.getViewport().setOpaque(false);
        textScroll.getVerticalScrollBar().setPreferredSize(new Dimension(sc(8), 0));
        card.add(textScroll);

        // --- Flip / Edit buttons ---
        Font buttonFont = FontLoader.loadAdlam((float) (15f * s));
        int bw = sc(94);
        int bh = sc(32);
        int by = sc(355);
        flipButton = new PillButton("Flip", buttonFont, Theme.pill(), (float) (0.6 * s));
        flipButton.setBounds(card.getX() + (int) (cardW * 0.2) - bw / 2, by, bw, bh);
        flipButton.addActionListener(e -> onFlip());

        editButton = new PillButton("Edit", buttonFont, Theme.pill(), (float) (0.6 * s));
        editButton.setBounds(card.getX() + (int) (cardW * 0.8) - bw / 2, by, bw, bh);
        editButton.addActionListener(e -> onEditOrSave());

        // Cancel sits between Flip and Edit and only shows while editing
        cancelButton = new PillButton("Cancel", buttonFont, Theme.pill(), (float) (0.6 * s));
        cancelButton.setBounds(card.getX() + cardW / 2 - bw / 2, by, bw, bh);
        cancelButton.addActionListener(e -> onCancel());
        cancelButton.setVisible(false);

        // --- Message line (errors and confirmations) ---
        messageLabel.setFont(FontLoader.loadAdlam((float) (13f * s)));
        messageLabel.setBounds(0, sc(72), width, sc(24));

        add(titleFlash);
        add(settingsButton);
        add(messageLabel);
        add(card);
        add(flipButton);
        add(editButton);
        add(cancelButton);

        viewModel.addPropertyChangeListener(listener);
        Theme.addListener(this::applyTheme);
        applyTheme();
        showFace();
    }

    // ----- public API -----

    /** Opens a card for viewing and editing, with a default title. */
    public void openCard(int deckId, int cardId, String question, String answer) {
        openCard(deckId, cardId, DEFAULT_TITLE, question, answer);
    }

    /** Opens a card; the title (for example the deck name) is shown above the front text. */
    public void openCard(int deckId, int cardId, String title, String question, String answer) {
        selectedDeckId = deckId;
        selectedCardId = cardId;
        cardTitle = (title == null || title.isBlank()) ? DEFAULT_TITLE : title;
        this.question = question == null ? "" : question;
        this.answer = answer == null ? "" : answer;
        draftQuestion = this.question;
        draftAnswer = this.answer;
        showingBack = false;
        editing = false;
        messageLabel.setText(" ");
        showFace();
    }

    public void dispose() {
        viewModel.removePropertyChangeListener(listener);
    }

    // ----- actions -----

    private void onFlip() {
        if (selectedCardId == null) {
            messageLabel.setText("Please select a card first.");
            return;
        }
        captureVisibleText();
        showingBack = !showingBack;
        showFace();
    }

    private void onEditOrSave() {
        if (selectedDeckId == null || selectedCardId == null) {
            messageLabel.setText("Please select a card first.");
            return;
        }
        if (!editing) {
            editing = true;
            draftQuestion = question;
            draftAnswer = answer;
            messageLabel.setText(" ");
            showFace();
            textPane.requestFocusInWindow();
        } else {
            captureVisibleText();
            controller.execute(selectedDeckId, selectedCardId, draftQuestion, draftAnswer);
        }
    }

    /** Throws away what was typed and goes back to the last saved text. */
    private void onCancel() {
        if (!editing) return;
        editing = false;
        draftQuestion = question;
        draftAnswer = answer;
        messageLabel.setText(" ");
        showFace();
    }

    private void displayResult(PropertyChangeEvent event) {
        if (EditCardViewModel.CARD_UPDATED.equals(event.getPropertyName())) {
            question = viewModel.getQuestion();
            answer = viewModel.getAnswer();
            draftQuestion = question;
            draftAnswer = answer;
            editing = false;
            messageLabel.setText(viewModel.getMessage());
            showFace();
        } else if (EditCardViewModel.ERROR.equals(event.getPropertyName())) {
            messageLabel.setText(viewModel.getError());     // stay in edit mode so the user can fix it
        }
    }

    // ----- drawing the current face -----

    /** While editing, remember what is typed on the side that is showing before it goes away. */
    private void captureVisibleText() {
        if (!editing) return;
        if (showingBack) draftAnswer = textPane.getText();
        else draftQuestion = textPane.getText();
    }

    private void showFace() {
        String text;
        if (selectedCardId == null) {
            text = "No card selected";
        } else if (editing) {
            text = showingBack ? draftAnswer : draftQuestion;
        } else {
            text = showingBack ? answer : question;
        }
        loadingText = true;
        textPane.setText(text);
        StyledDocument doc = textPane.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);
        // a JTextPane ignores setFont for styled text, so set the look on the text itself (and on new typing)
        SimpleAttributeSet look = new SimpleAttributeSet();
        StyleConstants.setFontFamily(look, cardFont.getFamily());
        StyleConstants.setFontSize(look, cardFont.getSize());
        StyleConstants.setBold(look, true);
        StyleConstants.setForeground(look, Theme.cardText());
        doc.setCharacterAttributes(0, doc.getLength(), look, false);
        textPane.getInputAttributes().addAttributes(look);
        textPane.setEditable(editing);
        textPane.setCaretPosition(editing ? doc.getLength() : 0);
        loadingText = false;

        editButton.setText(editing ? "Save" : "Edit");
        cancelButton.setVisible(editing);
        layoutTextRegion();
        card.repaint();
    }

    private void layoutTextRegion() {
        int w = card.getWidth();
        int h = card.getHeight();
        int top = showingBack ? sc(22) : sc(54);      // the front leaves room for the title and divider
        int bottom = sc(22);
        int side = sc(44);
        textRegion = new Rectangle(side, top, w - 2 * side, h - top - bottom);
        textScroll.setBounds(textRegion);
        recenterText();
    }

    /** Keeps short text vertically centred in its area by padding the top of the text pane. */
    private void recenterText() {
        if (textRegion.width <= 0) return;
        textPane.setBorder(BorderFactory.createEmptyBorder());
        View root = textPane.getUI().getRootView(textPane);
        root.setSize(textRegion.width, Integer.MAX_VALUE);
        int contentH = (int) Math.ceil(root.getPreferredSpan(View.Y_AXIS));
        int pad = Math.max(0, (textRegion.height - contentH) / 2);
        textPane.setBorder(BorderFactory.createEmptyBorder(pad, 0, 0, 0));
    }

    /**
     * Called from inside a document change. The text pane's own views have not caught up with the
     * change yet (our listener runs first), so measuring them now can loop forever. Wait until the
     * change has finished, and merge several changes into one update.
     */
    private void onTextEdited() {
        if (loadingText || recenterPending) return;
        recenterPending = true;
        SwingUtilities.invokeLater(() -> {
            recenterPending = false;
            recenterText();
            card.repaint();
        });
    }

    private void applyTheme() {
        setBackground(Theme.background());
        titleFlash.setForeground(Theme.flashFill());
        titleFlash.setStrokeColor(Theme.flashStroke());
        messageLabel.setForeground(Theme.textColor());
        textPane.setForeground(Theme.cardText());
        textPane.setCaretColor(Theme.cardText());
        textPane.setSelectionColor(new Color(255, 255, 255, 90));
        textPane.setSelectedTextColor(Theme.cardText());
        repaint();
    }

    /** The rounded card: background, and on the front a title with a divider line under it. */
    private final class CardFace extends JPanel {
        CardFace() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(Theme.cardFill());
            int arc = (int) (h * 0.8);                        // corner radius is about 40% of the height
            g2.fillRoundRect(0, 0, w, h, arc, arc);

            if (!showingBack) {
                g2.setFont(titleFont);
                FontMetrics fm = g2.getFontMetrics();
                String t = fit(cardTitle, fm, w - 2 * sc(49));
                g2.setColor(Theme.cardText());
                g2.drawString(t, (w - fm.stringWidth(t)) / 2, sc(8) + fm.getAscent());

                g2.setColor(new Color(0, 0, 0, 170));
                g2.setStroke(new BasicStroke(Math.max(1f, (float) s)));
                int lineY = sc(46);
                g2.drawLine(sc(49), lineY, w - sc(49), lineY);
            }

            if (editing) {                                   // faint outline marks the editable area
                g2.setColor(new Color(255, 255, 255, 110));
                g2.setStroke(new BasicStroke(Math.max(1f, (float) (1.5 * s))));
                int pad = sc(6);
                g2.drawRoundRect(textRegion.x - pad, textRegion.y - pad,
                        textRegion.width + 2 * pad, textRegion.height + 2 * pad, sc(18), sc(18));
            }
            g2.dispose();
        }

        private String fit(String text, FontMetrics fm, int maxWidth) {
            if (fm.stringWidth(text) <= maxWidth) return text;
            String ellipsis = "\u2026";
            String t = text;
            while (!t.isEmpty() && fm.stringWidth(t + ellipsis) > maxWidth) {
                t = t.substring(0, t.length() - 1);
            }
            return t + ellipsis;
        }
    }
}