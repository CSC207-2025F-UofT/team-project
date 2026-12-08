package view;

import interface_adapter.add_annotation.NoteDisplay;
import interface_adapter.add_annotation.NotePart;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import org.scilab.forge.jlatexmath.TeXConstants;
import org.scilab.forge.jlatexmath.TeXFormula;
import org.scilab.forge.jlatexmath.TeXIcon;

/**
 * Draws a note: text wraps at word boundaries, math between {@code \( \)} is drawn with
 * JLaTeXMath on the text's baseline, and math between {@code \[ \]} is centred on a line
 * of its own. LaTeX that JLaTeXMath cannot read is drawn as red source instead, and
 * {@link #getLatexProblem()} says why, so a typo never breaks the note.
 */
public final class NoteView extends JComponent {
  private static final long serialVersionUID = 1L;
  /** Colour of LaTeX that could not be drawn. */
  private static final Color ERROR_COLOR = new Color(190, 30, 30);
  /** Colour of the placeholder shown for an empty note. */
  private static final Color PLACEHOLDER_COLOR = Color.GRAY;
  /** Math is drawn slightly larger than text so it reads at the same size. */
  private static final float MATH_SCALE = 1.15f;
  /** Space above and below display math, in pixels. */
  private static final int DISPLAY_GAP = 4;
  /** Default wrap width, in pixels. */
  private static final int DEFAULT_WRAP_WIDTH = 240;
  /** Font used when the component has none yet. */
  private static final Font FALLBACK_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

  /** Something laid out on a line. */
  private abstract static class Token {
    abstract int width();

    abstract int ascent();

    abstract int descent();

    abstract void paint(Graphics2D graphics, int x, int baseline);
  }

  /** A word, or a run of spaces, of plain text. */
  private static final class WordToken extends Token {
    private final String word;
    private final FontMetrics metrics;
    private final Color color;
    private final boolean space;

    WordToken(final String text, final FontMetrics fontMetrics, final Color textColor) {
      this.word = text;
      this.metrics = fontMetrics;
      this.color = textColor;
      this.space = text.trim().isEmpty();
    }

    @Override
    int width() {
      return metrics.stringWidth(word);
    }

    @Override
    int ascent() {
      return metrics.getAscent();
    }

    @Override
    int descent() {
      return metrics.getDescent();
    }

    @Override
    void paint(final Graphics2D graphics, final int x, final int baseline) {
      if (color != null) {
        graphics.setColor(color);
      }
      graphics.setFont(metrics.getFont());
      graphics.drawString(word, x, baseline);
    }
  }

  /** A line break: hard for a typed newline, soft around display math. */
  private static final class BreakToken extends Token {
    private final boolean hard;

    BreakToken(final boolean hardBreak) {
      this.hard = hardBreak;
    }

    @Override
    int width() {
      return 0;
    }

    @Override
    int ascent() {
      return 0;
    }

    @Override
    int descent() {
      return 0;
    }

    @Override
    void paint(final Graphics2D graphics, final int x, final int baseline) {
      // A break draws nothing.
    }
  }

  /** A formula drawn by JLaTeXMath. */
  private static final class MathToken extends Token {
    private final TeXIcon icon;
    private final JComponent owner;
    private final boolean display;

    MathToken(final TeXIcon texIcon, final JComponent component, final boolean displayMath) {
      this.icon = texIcon;
      this.owner = component;
      this.display = displayMath;
    }

    @Override
    int width() {
      return icon.getIconWidth();
    }

    @Override
    int ascent() {
      return icon.getIconHeight() - icon.getIconDepth();
    }

    @Override
    int descent() {
      return icon.getIconDepth();
    }

    @Override
    void paint(final Graphics2D graphics, final int x, final int baseline) {
      icon.paintIcon(owner, graphics, x, baseline - ascent());
    }
  }

  /** One laid-out line. */
  private static final class Line {
    private final List<Token> tokens = new ArrayList<>();
    private final List<Integer> offsets = new ArrayList<>();
    private int width;
    private int ascent;
    private int descent;
    private boolean centred;

    int height() {
      return ascent + descent;
    }
  }

  /** The note being drawn. */
  private transient NoteDisplay note = new NoteDisplay(List.of(), null);
  /** Text shown in grey when the note is empty, or null. */
  private String placeholder;
  /** Widest a line may be before it wraps, in pixels, excluding insets. */
  private int wrapWidth = DEFAULT_WRAP_WIDTH;
  /** The note broken into tokens, or null when it must be rebuilt. */
  private transient List<Token> tokens;
  /** First LaTeX error met while building tokens, or null. */
  private String latexProblem;

  /** Creates an empty note view. */
  public NoteView() {
    setOpaque(false);
  }

  /**
   * Sets the note to draw.
   *
   * @param display the note
   */
  public void setNote(final NoteDisplay display) {
    this.note = display;
    invalidateTokens();
  }

  /**
   * Sets text shown in grey while the note is empty.
   *
   * @param text the placeholder, or null for none
   */
  public void setPlaceholder(final String text) {
    this.placeholder = text;
    invalidateTokens();
  }

  /**
   * Sets the widest a line may be before it wraps.
   *
   * @param width the width in pixels, excluding insets
   */
  public void setWrapWidth(final int width) {
    this.wrapWidth = Math.max(1, width);
    revalidate();
    repaint();
  }

  /**
   * Returns why some LaTeX in the note could not be drawn.
   *
   * @return the first LaTeX error, or null if every formula was drawn
   */
  public String getLatexProblem() {
    tokens();
    return latexProblem;
  }

  @Override
  public void setFont(final Font font) {
    super.setFont(font);
    invalidateTokens();
  }

  @Override
  public void setForeground(final Color color) {
    super.setForeground(color);
    invalidateTokens();
  }

  @Override
  public Dimension getPreferredSize() {
    if (isPreferredSizeSet()) {
      return super.getPreferredSize();
    }
    final Insets insets = getInsets();
    int width = 0;
    int height = 0;
    for (Line line : layout(wrapWidth)) {
      width = Math.max(width, line.width);
      height += line.height();
    }
    return new Dimension(
        width + insets.left + insets.right, height + insets.top + insets.bottom);
  }

  @Override
  protected void paintComponent(final Graphics graphics) {
    super.paintComponent(graphics);
    if (isOpaque()) {
      graphics.setColor(getBackground());
      graphics.fillRect(0, 0, getWidth(), getHeight());
    }
    final Graphics2D g2 = (Graphics2D) graphics.create();
    try {
      g2.setRenderingHint(
          RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      final Insets insets = getInsets();
      final int available = Math.max(1, getWidth() - insets.left - insets.right);
      int top = insets.top;
      for (Line line : layout(Math.min(wrapWidth, available))) {
        final int baseline = top + line.ascent;
        final int shift = line.centred ? Math.max(0, (available - line.width) / 2) : 0;
        for (int i = 0; i < line.tokens.size(); i++) {
          g2.setColor(getForeground());
          line.tokens.get(i).paint(g2, insets.left + shift + line.offsets.get(i), baseline);
        }
        top += line.height();
      }
    } finally {
      g2.dispose();
    }
  }

  private void invalidateTokens() {
    tokens = null;
    revalidate();
    repaint();
  }

  /** Breaks the note into tokens. */
  private List<Token> tokens() {
    if (tokens != null) {
      return tokens;
    }
    latexProblem = null;
    final List<Token> built = new ArrayList<>();
    final FontMetrics metrics = getFontMetrics(textFont());
    if (note.getParts().isEmpty() && placeholder != null) {
      addWords(built, placeholder, metrics, PLACEHOLDER_COLOR);
    }
    for (NotePart part : note.getParts()) {
      switch (part.getKind()) {
        case INLINE_MATH:
          built.add(mathToken(part.getText(), false, metrics));
          break;
        case DISPLAY_MATH:
          built.add(new BreakToken(false));
          built.add(mathToken(part.getText(), true, metrics));
          built.add(new BreakToken(false));
          break;
        default:
          addWords(built, part.getText(), metrics, null);
          break;
      }
    }
    tokens = built;
    return built;
  }

  private Token mathToken(final String latex, final boolean display, final FontMetrics metrics) {
    try {
      final TeXIcon icon =
          new TeXFormula(latex)
              .createTeXIcon(
                  display ? TeXConstants.STYLE_DISPLAY : TeXConstants.STYLE_TEXT,
                  textFont().getSize2D() * MATH_SCALE);
      icon.setForeground(getForeground());
      if (display) {
        icon.setInsets(new Insets(DISPLAY_GAP, 0, DISPLAY_GAP, 0));
      }
      return new MathToken(icon, this, display);
    } catch (RuntimeException exception) {
      // JLaTeXMath reports bad LaTeX with unchecked exceptions; show the source instead.
      if (latexProblem == null) {
        latexProblem = exception.getMessage();
      }
      final String source = display ? "\\[" + latex + "\\]" : "\\(" + latex + "\\)";
      return new WordToken(source, metrics, ERROR_COLOR);
    }
  }

  /** Adds text as words and runs of spaces, with a forced break for each newline. */
  private static void addWords(
      final List<Token> out, final String text, final FontMetrics metrics, final Color color) {
    final StringBuilder run = new StringBuilder();
    boolean runIsSpace = false;
    for (int i = 0; i < text.length(); i++) {
      final char current = text.charAt(i);
      if (current == '\n') {
        flushWord(out, run, metrics, color);
        out.add(new BreakToken(true));
      } else {
        final boolean isSpace = Character.isWhitespace(current);
        if (run.length() > 0 && isSpace != runIsSpace) {
          flushWord(out, run, metrics, color);
        }
        runIsSpace = isSpace;
        run.append(isSpace ? ' ' : current);
      }
    }
    flushWord(out, run, metrics, color);
  }

  private static void flushWord(
      final List<Token> out, final StringBuilder run, final FontMetrics metrics,
      final Color color) {
    if (run.length() > 0) {
      out.add(new WordToken(run.toString(), metrics, color));
      run.setLength(0);
    }
  }

  /** Places tokens on lines no wider than {@code maxWidth}, where possible. */
  private List<Line> layout(final int maxWidth) {
    final FontMetrics metrics = getFontMetrics(textFont());
    final List<Line> lines = new ArrayList<>();
    Line line = newLine(metrics);
    int cursor = 0;
    for (Token token : tokens()) {
      if (startsNewLine(token, line, cursor, maxWidth)) {
        lines.add(line);
        line = newLine(metrics);
        cursor = 0;
      }
      if (token instanceof BreakToken || isSpace(token) && line.tokens.isEmpty()) {
        continue;
      }
      line.tokens.add(token);
      line.offsets.add(cursor);
      cursor += token.width();
      if (!isSpace(token)) {
        line.width = cursor;
      }
      line.ascent = Math.max(line.ascent, token.ascent());
      line.descent = Math.max(line.descent, token.descent());
      line.centred = token instanceof MathToken && ((MathToken) token).display;
    }
    if (!line.tokens.isEmpty() || lines.isEmpty()) {
      lines.add(line);
    }
    return lines;
  }

  /** Returns whether {@code token} must go on a new line. */
  private static boolean startsNewLine(
      final Token token, final Line line, final int cursor, final int maxWidth) {
    if (token instanceof BreakToken) {
      return ((BreakToken) token).hard || !line.tokens.isEmpty();
    }
    return !isSpace(token) && !line.tokens.isEmpty() && cursor + token.width() > maxWidth;
  }

  private static boolean isSpace(final Token token) {
    return token instanceof WordToken && ((WordToken) token).space;
  }

  private static Line newLine(final FontMetrics metrics) {
    final Line line = new Line();
    line.ascent = metrics.getAscent();
    line.descent = metrics.getDescent();
    return line;
  }

  private Font textFont() {
    final Font font = getFont();
    return font != null ? font : FALLBACK_FONT;
  }
}
