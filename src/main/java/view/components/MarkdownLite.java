package view.components;

import java.awt.Font;
import java.awt.font.TextAttribute;
import java.text.AttributedString;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the little bit of Markdown that chat answers use into styled text:
 * **bold**, *italic*, `code`, "# headings" (shown bold), "- bullets" (shown as a dot) and ``` code blocks.
 * Anything fancier (tables, links, images) is left as the plain text it came as.
 */
public final class MarkdownLite {
    private static final int BOLD = 1;
    private static final int ITALIC = 2;
    private static final int CODE = 4;

    private static final Pattern HEADING = Pattern.compile("^\\s{0,3}#{1,6}\\s+(.*)$");
    private static final Pattern BULLET = Pattern.compile("^(\\s*)[-*+]\\s+(.*)$");
    private static final Pattern RULE = Pattern.compile("^\\s*([-*_])(\\s*\\1){2,}\\s*$");

    /** The text with the Markdown marks removed, and the same text carrying its fonts. */
    public static final class Parsed {
        public final String text;
        public final AttributedString attributed;

        Parsed(String text, AttributedString attributed) {
            this.text = text;
            this.attributed = attributed;
        }
    }

    private final Font base;
    private final Font bold;
    private final Font italic;
    private final Font boldItalic;
    private final Font mono;

    public MarkdownLite(Font base) {
        this.base = base;
        this.bold = base.deriveFont(Font.BOLD);
        this.italic = base.deriveFont(Font.ITALIC);
        this.boldItalic = base.deriveFont(Font.BOLD | Font.ITALIC);
        this.mono = new Font(Font.MONOSPACED, Font.PLAIN, Math.round(base.getSize2D() * 0.92f));
    }

    /** The text exactly as typed, in the base font (used for what the user wrote). */
    public Parsed plain(String text) {
        return build(text, new ArrayList<>());
    }

    public Parsed parse(String markdown) {
        final StringBuilder out = new StringBuilder();
        final List<int[]> spans = new ArrayList<>();
        boolean inCodeBlock = false;
        boolean lastWasBlank = false;

        for (String line : markdown.replace("\r\n", "\n").split("\n", -1)) {
            if (line.trim().startsWith("```")) {
                inCodeBlock = !inCodeBlock;
                continue;
            }
            if (inCodeBlock) {
                final int start = out.length();
                out.append(line);
                if (out.length() > start) {
                    spans.add(new int[] {start, out.length(), CODE});
                }
                out.append('\n');
                lastWasBlank = false;
                continue;
            }
            if (line.trim().isEmpty() || RULE.matcher(line).matches()) {
                if (!lastWasBlank && out.length() > 0) {
                    out.append('\n');                         // one blank line between paragraphs
                }
                lastWasBlank = true;
                continue;
            }
            lastWasBlank = false;

            final Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                inline(heading.group(1), BOLD, out, spans);
                out.append('\n');
                continue;
            }
            final Matcher bullet = BULLET.matcher(line);
            if (bullet.matches()) {
                out.append("    ".repeat(bullet.group(1).length() / 2)).append("\u2022 ");
                inline(bullet.group(2), 0, out, spans);
                out.append('\n');
                continue;
            }
            inline(line, 0, out, spans);
            out.append('\n');
        }

        while (out.length() > 0 && out.charAt(out.length() - 1) == '\n') {
            out.deleteCharAt(out.length() - 1);
        }
        return build(out.toString(), spans);
    }

    private Parsed build(String text, List<int[]> spans) {
        final AttributedString attributed = new AttributedString(text);
        if (!text.isEmpty()) {
            attributed.addAttribute(TextAttribute.FONT, base, 0, text.length());
            for (int[] span : spans) {
                final int start = span[0];
                final int end = Math.min(span[1], text.length());
                if (start >= end) {
                    continue;
                }
                attributed.addAttribute(TextAttribute.FONT, fontFor(span[2]), start, end);
            }
        }
        return new Parsed(text, attributed);
    }

    private Font fontFor(int mask) {
        if ((mask & CODE) != 0) {
            return mono;
        }
        if ((mask & BOLD) != 0 && (mask & ITALIC) != 0) {
            return boldItalic;
        }
        if ((mask & BOLD) != 0) {
            return bold;
        }
        return italic;
    }

    /** Appends one line of text to out, removing the **, * and ` marks and recording which stretches are styled. */
    private static void inline(String s, int mask, StringBuilder out, List<int[]> spans) {
        int runStart = out.length();
        int i = 0;
        final int n = s.length();
        while (i < n) {
            final char c = s.charAt(i);
            if (c == '`') {
                final int close = s.indexOf('`', i + 1);
                if (close > i + 1) {
                    flush(out, runStart, mask, spans);
                    final int start = out.length();
                    out.append(s, i + 1, close);
                    spans.add(new int[] {start, out.length(), mask | CODE});
                    i = close + 1;
                    runStart = out.length();
                    continue;
                }
            } else if (c == '*' && i + 1 < n && s.charAt(i + 1) == '*') {
                final int close = s.indexOf("**", i + 2);
                if (close > i + 2) {
                    flush(out, runStart, mask, spans);
                    inline(s.substring(i + 2, close), mask | BOLD, out, spans);
                    i = close + 2;
                    runStart = out.length();
                    continue;
                }
            } else if (c == '*' && i + 1 < n && !Character.isWhitespace(s.charAt(i + 1)) && s.charAt(i + 1) != '*') {
                final int close = s.indexOf('*', i + 1);
                if (close > i + 1 && !Character.isWhitespace(s.charAt(close - 1))
                        && (close + 1 >= n || s.charAt(close + 1) != '*')) {
                    flush(out, runStart, mask, spans);
                    inline(s.substring(i + 1, close), mask | ITALIC, out, spans);
                    i = close + 1;
                    runStart = out.length();
                    continue;
                }
            }
            out.append(c);
            i++;
        }
        flush(out, runStart, mask, spans);
    }

    private static void flush(StringBuilder out, int runStart, int mask, List<int[]> spans) {
        if (mask != 0 && out.length() > runStart) {
            spans.add(new int[] {runStart, out.length(), mask});
        }
    }
}
