package view.components;

import view.style.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.Path2D;
import java.text.AttributedCharacterIterator;
import java.util.ArrayList;
import java.util.List;

/**
 * The conversation, drawn like an AI chat: the user's messages in a rounded bubble on the right,
 * the assistant's answers on the left next to a small sparkle avatar (typed out letter by letter as
 * they arrive, with a Copy link underneath), and three pulsing dots while the assistant is
 * thinking.
 *
 * <p>Put it inside a JScrollPane. Everything is drawn here rather than with one component per
 * message, which keeps wrapping, scrolling and the typing effect simple. All calls must be made on
 * the UI thread.
 */
public class ChatTranscript extends JComponent implements Scrollable {
    private enum Kind {
        USER,
        ASSISTANT,
        ERROR
    }

    /** One wrapped line of text. layout is null for an empty line (a gap between paragraphs). */
    private static final class Line {
        final TextLayout layout;
        final float ascent;
        final float below; // descent + leading
        final float height;
        final boolean center; // a display formula, centred on its own line

        Line(TextLayout layout, float ascent, float below, float height, boolean center) {
            this.layout = layout;
            this.ascent = ascent;
            this.below = below;
            this.height = height;
            this.center = center;
        }
    }

    private static final class Wrapped {
        final List<Line> lines = new ArrayList<>();
        float height;
        float maxWidth;
        float wrapWidth;
    }

    private static final class Entry {
        final Kind kind;
        final String raw;
        final MarkdownLite.Parsed parsed;
        int visible; // how many characters are shown so far (all, unless still typing)
        boolean animating;
        boolean copied;

        Wrapped wrapped; // cache, valid for wrappedWidth / wrappedVisible
        int wrappedWidth = -1;
        int wrappedVisible = -1;

        int y;
        int height;
        int bubbleWidth;
        Rectangle copyRect;

        Entry(Kind kind, String raw, MarkdownLite.Parsed parsed) {
            this.kind = kind;
            this.raw = raw;
            this.parsed = parsed;
            this.visible = parsed.text.length();
        }
    }

    private final double scale;
    private final MarkdownLite markdown;
    private final Font copyFont;
    private final FontRenderContext frc = new FontRenderContext(null, true, true);
    private final int preferredWidth;

    private final List<Entry> entries = new ArrayList<>();
    private boolean thinking;
    private int dotPhase;
    private Entry typing;
    private int totalHeight;
    private int thinkingY;
    private long stickUntil; // until then, growing keeps the view pinned to the bottom

    private final javax.swing.Timer typingTimer;
    private final javax.swing.Timer dotsTimer;

    // sizes, scaled to the window
    private final int edge;
    private final int gap;
    private final int padX;
    private final int padY;
    private final int avatar;
    private final int avatarGap;
    private final int copyHeight;

    public ChatTranscript(Font baseFont, double scale, int preferredWidth) {
        this.scale = scale;
        this.preferredWidth = preferredWidth;
        this.markdown = new MarkdownLite(baseFont);
        this.copyFont = baseFont.deriveFont(baseFont.getSize2D() * 0.78f);

        edge = sc(2);
        gap = sc(16);
        padX = sc(14);
        padY = sc(9);
        avatar = sc(26);
        avatarGap = sc(10);
        copyHeight = sc(22);

        setOpaque(false);

        typingTimer = new javax.swing.Timer(16, e -> typeNextChunk());
        dotsTimer =
                new javax.swing.Timer(
                        90,
                        e -> {
                            dotPhase++;
                            repaint();
                        });

        addComponentListener(
                new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        revalidate();
                        repaint();
                        if (System.currentTimeMillis() < stickUntil) {
                            SwingUtilities.invokeLater(ChatTranscript.this::scrollNow);
                        }
                    }
                });
        addMouseMotionListener(
                new MouseAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent e) {
                        setCursor(
                                copyEntryAt(e.getPoint()) != null
                                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                                        : Cursor.getDefaultCursor());
                    }
                });
        addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        final Entry entry = copyEntryAt(e.getPoint());
                        if (entry != null) {
                            copyToClipboard(entry);
                        }
                    }
                });
    }

    private int sc(double v) {
        return (int) Math.round(v * scale);
    }

    /** Prepares the maths font in the background (call once when the chat screen is created). */
    public static void warmUp() {
        MathRenderer.warmUp();
    }

    // ----- what the panel can do -----

    public int getEntryCount() {
        return entries.size();
    }

    public void clear() {
        stopTyping();
        entries.clear();
        setThinking(false);
        revalidate();
        repaint();
    }

    public void addUser(String text) {
        add(new Entry(Kind.USER, text, markdown.plain(text)), true);
    }

    /**
     * @param animate true to type the answer out; false to show it at once
     */
    public void addAssistant(String text, boolean animate) {
        final Entry entry = new Entry(Kind.ASSISTANT, text, markdown.parse(text));
        if (animate && entry.parsed.text.length() > 0) {
            entry.visible = 0;
            entry.animating = true;
        }
        add(entry, nearBottom());
    }

    public void addError(String text) {
        add(new Entry(Kind.ERROR, text, markdown.plain(text)), true);
    }

    public void setThinking(boolean on) {
        if (thinking == on) {
            return;
        }
        final boolean stick = nearBottom();
        thinking = on;
        if (on) {
            dotsTimer.start();
        } else {
            dotsTimer.stop();
        }
        revalidate();
        repaint();
        if (on && stick) {
            scrollToBottom();
        }
    }

    private void add(Entry entry, boolean scroll) {
        finishTyping(); // a newer message arrived: show an unfinished one in full
        entries.add(entry);
        if (entry.animating) {
            typing = entry;
            typingTimer.start();
        }
        revalidate();
        repaint();
        if (scroll) {
            scrollToBottom();
        }
    }

    // ----- typing effect -----

    private void typeNextChunk() {
        if (typing == null) {
            typingTimer.stop();
            return;
        }
        final int length = typing.parsed.text.length();
        final int step =
                Math.max(2, length / 150); // long answers speed up: about 2.5 seconds at most
        final boolean stick = nearBottom();
        typing.visible = Math.min(length, typing.visible + step);
        if (typing.visible >= length) {
            finishTyping();
        }
        revalidate();
        repaint();
        if (stick) {
            scrollToBottom();
        }
    }

    private void finishTyping() {
        if (typing != null) {
            typing.visible = typing.parsed.text.length();
            typing.animating = false;
            typing = null;
        }
        typingTimer.stop();
    }

    private void stopTyping() {
        typing = null;
        typingTimer.stop();
    }

    // ----- scrolling -----

    private JScrollPane scrollPane() {
        return (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
    }

    private boolean nearBottom() {
        final JScrollPane pane = scrollPane();
        if (pane == null) {
            return true;
        }
        final JScrollBar bar = pane.getVerticalScrollBar();
        return bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - sc(80);
    }

    /**
     * Scrolls to the newest message once the new size has been laid out. Layout can finish a moment
     * after this is called (and the text re-wraps once when the scroll bar first appears), so for a
     * short while every resize of the transcript scrolls to the bottom again.
     */
    private void scrollToBottom() {
        stickUntil = System.currentTimeMillis() + 400;
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(this::scrollNow));
    }

    private void scrollNow() {
        final JScrollPane pane = scrollPane();
        if (pane != null) {
            final JScrollBar bar = pane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        }
    }

    // ----- copy -----

    private Entry copyEntryAt(Point p) {
        for (Entry entry : entries) {
            if (entry.kind == Kind.ASSISTANT
                    && !entry.animating
                    && entry.copyRect != null
                    && entry.copyRect.contains(p)) {
                return entry;
            }
        }
        return null;
    }

    private void copyToClipboard(Entry entry) {
        try {
            Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new StringSelection(entry.raw), null);
        } catch (IllegalStateException | HeadlessException ignored) {
            return;
        }
        entry.copied = true;
        repaint();
        final javax.swing.Timer reset =
                new javax.swing.Timer(
                        1500,
                        e -> {
                            entry.copied = false;
                            repaint();
                        });
        reset.setRepeats(false);
        reset.start();
    }

    // ----- text wrapping -----

    private Wrapped wrap(MarkdownLite.Parsed parsed, int visible, float wrapWidth) {
        final Wrapped result = new Wrapped();
        final String text = parsed.text;
        final int end = Math.min(visible, text.length());
        final float blankHeight = copyFont.getSize2D() * 1.1f;
        final float formulaPad =
                copyFont.getSize2D() * 0.35f; // breathing room above and below a display formula
        final float width = Math.max(20f, wrapWidth);
        result.wrapWidth = width;

        int start = 0;
        while (true) {
            final int newline = text.indexOf('\n', start);
            final boolean last = newline < 0 || newline >= end;
            final int stop = last ? end : newline;

            if (stop > start) {
                final AttributedCharacterIterator iterator =
                        parsed.attributed.getIterator(null, start, stop);
                final boolean displayFormula =
                        stop - start == 1
                                && text.charAt(start) == MarkdownLite.FORMULA
                                && isDisplayFormula(iterator);
                final LineBreakMeasurer measurer = new LineBreakMeasurer(iterator, frc);
                while (measurer.getPosition() < stop) {
                    final TextLayout layout = measurer.nextLayout(width);
                    final float pad = displayFormula ? formulaPad : 0f;
                    final float ascent = layout.getAscent() + pad;
                    final float below = layout.getDescent() + layout.getLeading() + pad;
                    result.lines.add(
                            new Line(layout, ascent, below, ascent + below, displayFormula));
                    result.height += ascent + below;
                    result.maxWidth = Math.max(result.maxWidth, layout.getVisibleAdvance());
                }
            } else {
                result.lines.add(new Line(null, 0, 0, blankHeight, false));
                result.height += blankHeight;
            }
            if (last) {
                break;
            }
            start = newline + 1;
        }
        return result;
    }

    private static boolean isDisplayFormula(AttributedCharacterIterator iterator) {
        final Object attribute = iterator.getAttribute(TextAttribute.CHAR_REPLACEMENT);
        return attribute instanceof MathGraphic && ((MathGraphic) attribute).isDisplay();
    }

    private void ensureWrapped(Entry entry, int textWidth) {
        if (entry.wrapped == null
                || entry.wrappedWidth != textWidth
                || entry.wrappedVisible != entry.visible) {
            entry.wrapped = wrap(entry.parsed, entry.visible, textWidth);
            entry.wrappedWidth = textWidth;
            entry.wrappedVisible = entry.visible;
        }
    }

    // ----- layout -----

    private void layoutEntries(int width) {
        final int textX = avatar + avatarGap;
        int y = sc(4);
        for (Entry entry : entries) {
            entry.y = y;
            switch (entry.kind) {
                case USER:
                {
                    final int maxBubble = (int) (width * 0.80);
                    ensureWrapped(entry, maxBubble - 2 * padX);
                    entry.bubbleWidth = (int) Math.ceil(entry.wrapped.maxWidth) + 2 * padX;
                    entry.height = (int) Math.ceil(entry.wrapped.height) + 2 * padY;
                    break;
                }
                case ERROR:
                {
                    final int maxBubble = width - textX - sc(30);
                    ensureWrapped(entry, maxBubble - 2 * padX);
                    entry.bubbleWidth = (int) Math.ceil(entry.wrapped.maxWidth) + 2 * padX;
                    entry.height = (int) Math.ceil(entry.wrapped.height) + 2 * padY;
                    break;
                }
                default:
                {
                    ensureWrapped(entry, width - textX - edge);
                    final int body =
                                Math.max(avatar, (int) Math.ceil(entry.wrapped.height) + sc(6));
                    entry.height = body + (entry.animating ? 0 : copyHeight);
                    entry.copyRect =
                                new Rectangle(
                                        textX,
                                        entry.y + body,
                                        copyWidth(entry) + sc(8),
                                        copyHeight);
                    break;
                }
            }
            y += entry.height + gap;
        }
        thinkingY = y;
        if (thinking) {
            y += avatar + gap;
        }
        totalHeight = y;
    }

    private int copyWidth(Entry entry) {
        final String label = entry.copied ? "Copied" : "Copy";
        return (int) Math.ceil(new TextLayout(label, copyFont, frc).getAdvance());
    }

    @Override
    public Dimension getPreferredSize() {
        final int width = getWidth() > 0 ? getWidth() : preferredWidth;
        layoutEntries(width);
        return new Dimension(width, Math.max(1, totalHeight));
    }

    // ----- painting -----

    private static Color assistantText() {
        return Theme.isDark() ? new Color(0xF1FBFE) : Theme.inputText();
    }

    @Override
    protected void paintComponent(Graphics g) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        final int width = getWidth();
        layoutEntries(width);
        final Rectangle clip = g2.getClipBounds();

        for (Entry entry : entries) {
            if (clip != null
                    && (entry.y + entry.height < clip.y || entry.y > clip.y + clip.height)) {
                continue;
            }
            paintEntry(g2, entry, width);
        }
        if (thinking) {
            paintThinking(g2);
        }
        g2.dispose();
    }

    private void paintEntry(Graphics2D g2, Entry entry, int width) {
        final int textX = avatar + avatarGap;
        switch (entry.kind) {
            case USER:
            {
                final int x = width - entry.bubbleWidth - edge;
                g2.setColor(Theme.pill());
                g2.fillRoundRect(x, entry.y, entry.bubbleWidth, entry.height, sc(24), sc(24));
                g2.setColor(Theme.pillText());
                drawLines(g2, entry.wrapped, x + padX, entry.y + padY);
                break;
            }
            case ERROR:
            {
                final boolean dark = Theme.isDark();
                drawAvatar(g2, edge, entry.y);
                g2.setColor(dark ? new Color(0x5A2B33) : new Color(0xFDE8E8));
                g2.fillRoundRect(
                            textX, entry.y, entry.bubbleWidth, entry.height, sc(18), sc(18));
                g2.setColor(dark ? new Color(0xE29AA5) : new Color(0xD99A9A));
                g2.drawRoundRect(
                            textX,
                            entry.y,
                            entry.bubbleWidth - 1,
                            entry.height - 1,
                            sc(18),
                            sc(18));
                g2.setColor(dark ? new Color(0xFFDDE0) : new Color(0x8A1F1F));
                drawLines(g2, entry.wrapped, textX + padX, entry.y + padY);
                break;
            }
            default:
            {
                drawAvatar(g2, edge, entry.y);
                g2.setColor(assistantText());
                drawLines(g2, entry.wrapped, textX, entry.y + sc(3));
                if (!entry.animating && entry.copyRect != null) {
                    final Color muted = Theme.textColor();
                    g2.setColor(
                                new Color(muted.getRed(), muted.getGreen(), muted.getBlue(), 200));
                    final TextLayout label =
                                new TextLayout(entry.copied ? "Copied" : "Copy", copyFont, frc);
                    label.draw(
                                g2, entry.copyRect.x, entry.copyRect.y + sc(4) + label.getAscent());
                }
                break;
            }
        }
    }

    private void drawLines(Graphics2D g2, Wrapped wrapped, float x, float top) {
        float y = top;
        for (Line line : wrapped.lines) {
            if (line.layout != null) {
                if (line.center) {
                    drawCentered(g2, line, wrapped.wrapWidth, x, y + line.ascent);
                } else {
                    line.layout.draw(g2, x, y + line.ascent);
                }
            }
            y += line.height;
        }
    }

    /**
     * A display formula: centred in the column, and shrunk to fit if it is wider than the column.
     */
    private void drawCentered(
            Graphics2D g2, Line line, float columnWidth, float x, float baseline) {
        final float advance = line.layout.getAdvance();
        if (advance > columnWidth && advance > 0) {
            final float k = columnWidth / advance;
            final Graphics2D shrunk = (Graphics2D) g2.create();
            shrunk.translate(x, baseline);
            shrunk.scale(k, k);
            line.layout.draw(shrunk, 0, 0);
            shrunk.dispose();
        } else {
            line.layout.draw(g2, x + (columnWidth - advance) / 2, baseline);
        }
    }

    private void paintThinking(Graphics2D g2) {
        drawAvatar(g2, edge, thinkingY);
        final Color base = assistantText();
        final int radius = sc(4);
        final int spacing = sc(15);
        final int cy = thinkingY + avatar / 2;
        for (int i = 0; i < 3; i++) {
            final double t = ((dotPhase + i * 3) % 12) / 12.0;
            final double strength = 0.30 + 0.70 * Math.abs(Math.sin(t * Math.PI));
            g2.setColor(
                    new Color(
                            base.getRed(),
                            base.getGreen(),
                            base.getBlue(),
                            (int) (255 * strength)));
            final int cx = avatar + avatarGap + radius + sc(4) + i * spacing;
            g2.fillOval(cx - radius, cy - radius, 2 * radius, 2 * radius);
        }
    }

    /** A teal disc with a four-point sparkle. */
    private void drawAvatar(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(0x8AD1D1));
        g2.fillOval(x, y, avatar, avatar);

        final double cx = x + avatar / 2.0;
        final double cy = y + avatar / 2.0;
        final double r = avatar * 0.30;
        final Path2D star = new Path2D.Double();
        star.moveTo(cx, cy - r);
        star.quadTo(cx, cy, cx + r, cy);
        star.quadTo(cx, cy, cx, cy + r);
        star.quadTo(cx, cy, cx - r, cy);
        star.quadTo(cx, cy, cx, cy - r);
        star.closePath();
        g2.setColor(new Color(0x1F3A4D));
        g2.fill(star);
    }

    // ----- Scrollable -----

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return new Dimension(preferredWidth, sc(300));
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return sc(24);
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return Math.max(sc(24), visibleRect.height - sc(24));
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true; // the text wraps to the visible width
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
