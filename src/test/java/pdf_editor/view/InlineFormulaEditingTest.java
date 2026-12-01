package pdf_editor.view;

import org.junit.jupiter.api.Test;
import pdf_editor.domain.NoteSpans;
import pdf_editor.domain.PdfDocument;
import pdf_editor.rendering.NoteTextDocumentFactory;
import pdf_editor.rendering.PdfBodyFlowLayout;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.use_case.NoteFormatting;

import javax.swing.SwingUtilities;
import java.awt.geom.Rectangle2D;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Formulas inside page text and text boxes: model, layout, typing and editor/page agreement. */
@org.junit.jupiter.api.Timeout(60)   // an editor feedback loop must fail here, not hang the build
class InlineFormulaEditingTest {
    private static PdfDocument.NoteSpan text(String s) { return new PdfDocument.NoteSpan(s, false, false, false, 12); }
    private static PdfDocument.NoteSpan formula(String latex) { return PdfDocument.NoteSpan.formula(latex, 12, "Times New Roman"); }

    @Test void aFormulaIsOneCharacterThatSlicingAndFormattingKeep() {
        var spans = List.of(text("ab"), formula("x^2"), text("cd"));
        assertEquals("ab" + PdfDocument.NoteSpan.FORMULA_CHAR + "cd", NoteSpans.plainText(spans));
        assertEquals(List.of(formula("x^2"), text("c")), NoteSpans.slice(spans, 2, 4));
        var bold = NoteFormatting.toggle(spans, "", 12, NoteFormatting.Style.BOLD);
        assertEquals("x^2", bold.get(1).math(), "bold keeps the formula");
        assertThrows(IllegalArgumentException.class,
                () -> new PdfDocument.NoteSpan("xy", false, false, false, 12, "Arial", "x"));
    }

    @Test void layoutGivesTheFormulaItsOwnPieceAndATallFractionALargerLine() {
        var plain = PdfWrapTextLayout.page(List.of(text("one line")), 0, List.of()).lines().get(0);
        var withFraction = PdfWrapTextLayout.page(List.of(text("half is "), formula("\\frac{1}{2}")), 0, List.of())
                .lines().get(0);
        assertTrue(withFraction.segments().stream().anyMatch(s -> s.style().isFormula()));
        assertTrue(withFraction.height() > plain.height(), "a fraction needs more room than plain text");
        assertNotNull(PdfWrapTextLayout.render(List.of(text("a "), formula("\\sqrt{2}")), List.of(), 400, 300));
    }

    @Test void typingDollarsMakesAFormulaButPricesStayText() throws Exception {
        assertEquals(0, DollarMath.opening("$x^2$", 4));
        assertEquals(-1, DollarMath.opening("costs $5 and $", 13), "space before the closing $");
        assertEquals(-1, DollarMath.opening("$ x$", 3), "space after the opening $");
        assertEquals(-1, DollarMath.opening("\\$x$", 3), "escaped dollar");
        assertEquals(-1, DollarMath.opening("$x$5", 2), "closing $ followed by a digit");

        List<PdfDocument.NoteSpan>[] saved = new List[1];
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(List.of()), 1.0, s -> saved[0] = s, () -> { });
            for (char c : "Area $\\pi r^2$ ok".toCharArray()) {
                editor.setCaretPosition(editor.getDocument().getLength());
                editor.replaceSelection(String.valueOf(c));
                drain();   // let the $...$ conversion run, as it would between keystrokes
            }
            editor.finish();
        });
        assertEquals(List.of("\\pi r^2"), saved[0].stream().filter(PdfDocument.NoteSpan::isFormula)
                .map(PdfDocument.NoteSpan::math).toList());
        int textSize = saved[0].get(0).size();
        assertTrue(saved[0].stream().filter(PdfDocument.NoteSpan::isFormula).allMatch(s -> s.size() == textSize),
                "the formula is as large as the text it was typed in");
        assertTrue(NoteSpans.plainText(saved[0]).endsWith(" ok"), "typing continued as text after the formula");
    }

    @Test void zoomedEditorGivesBackTheSameFormulas() throws Exception {
        var spans = List.of(text("x "), formula("\\int_0^1 f"), formula("\\int_0^1 f"), text(" y"));
        SwingUtilities.invokeAndWait(() -> {
            var pane = NoteTextDocumentFactory.createEditable(PdfBodyFlowLayout.displayNote(spans), 1.5);
            assertEquals(spans, NoteTextDocumentFactory.toSpans(pane, 1.5), "two identical formulas stay two");
        });
    }

    @Test void editorAndPageAgreeOnLinesWithFormulas() throws Exception {
        var spans = List.of(text("Text before a fraction "), formula("\\frac{a+b}{c^2}"),
                text(" and after it, long enough to wrap onto another line of the page body. "),
                formula("x_1^2"), text(" end."));
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), 1.0, s -> { }, () -> { });
            editor.useBorderlessFrame();
            editor.setSize(Math.round(PdfDocument.BODY_WIDTH), Math.round(PdfDocument.BODY_HEIGHT));
            editor.doLayout();
            int offset = 0;
            try {
                for (var line : PdfWrapTextLayout.page(spans, 0, List.of()).lines()) {
                    for (var segment : line.segments()) {
                        Rectangle2D typed = editor.modelToView2D(offset);
                        assertEquals(segment.x(), PdfDocument.BODY_LEFT + typed.getX(), 0.5,
                                "piece at offset " + offset + " moved sideways");
                        offset += segment.text().length();
                    }
                    Rectangle2D lineStart = editor.modelToView2D(offset - lineLength(line));
                    assertEquals(line.top(), PdfDocument.BODY_TOP + lineStart.getY(), 0.5, "line moved vertically");
                }
            } catch (javax.swing.text.BadLocationException e) { fail(e); }
        });
    }

    /** The strongest check: where the editor and the page actually draw each line's first piece, in pixels. */
    @Test void textDoesNotMoveWhenTheEditorClosesAtAnySize() throws Exception {
        int scale = 4;
        for (int size : new int[] {10, 12, 14, 16, 20, 24}) {
            var spans = List.of(new PdfDocument.NoteSpan("Area ", false, false, false, size),
                    PdfDocument.NoteSpan.formula("\\pi r^2", size, "Times New Roman"),
                    new PdfDocument.NoteSpan(" with a fraction ", false, false, false, size),
                    PdfDocument.NoteSpan.formula("\\frac{a+b}{c}", size, "Times New Roman"),
                    new PdfDocument.NoteSpan(" in a long sentence that has to wrap onto the next line of the page.\n"
                            + "Last line ends with ", false, false, false, size),
                    PdfDocument.NoteSpan.formula("x_1^2", size, "Times New Roman"));
            var editorPixels = new java.awt.image.BufferedImage(451 * scale, 300 * scale, java.awt.image.BufferedImage.TYPE_INT_RGB);
            var pagePixels = new java.awt.image.BufferedImage(451 * scale, 300 * scale, java.awt.image.BufferedImage.TYPE_INT_RGB);
            SwingUtilities.invokeAndWait(() -> {
                var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), 1.0, s -> { }, () -> { });
                editor.useBorderlessFrame();
                editor.setSize(451, 300);
                editor.doLayout();
                var g = white(editorPixels);
                g.scale(scale, scale);
                editor.printAll(g);
                g.dispose();
            });
            var g = white(pagePixels);
            g.scale(scale, scale);
            PdfWrapTextLayout.paint(g, spans, List.of(), (int) PdfDocument.BODY_WIDTH, (int) PdfDocument.BODY_HEIGHT);
            g.dispose();
            for (var line : PdfWrapTextLayout.page(spans, 0, List.of()).lines()) {
                float top = line.top() - PdfDocument.BODY_TOP, x = line.segments().get(0).x() - PdfDocument.BODY_LEFT;
                int onPage = lowestInk(pagePixels, x, top, top + line.height(), scale);
                int typed = lowestInk(editorPixels, x, top, top + line.height(), scale);
                assertEquals(onPage, typed, 2.0, "size " + size + ", line at " + top + "pt moved (pixels at " + scale + "x)");
            }
        }
    }

    private static java.awt.Graphics2D white(java.awt.image.BufferedImage image) {
        var g = image.createGraphics();
        g.setColor(java.awt.Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        return g;
    }

    // bottom edge of the ink in a 4pt-wide column at the start of a line
    private static int lowestInk(java.awt.image.BufferedImage image, float x, float top, float bottom, int scale) {
        int last = -1;
        for (int py = (int) (top * scale); py < Math.min(image.getHeight(), (bottom + 2) * scale); py++)
            for (int px = (int) (x * scale); px < (int) ((x + 4) * scale); px++)
                if ((image.getRGB(px, py) & 0xff) < 128) last = py;
        return last + 1;
    }

    private static int lineLength(PdfWrapTextLayout.Line line) {
        return line.segments().stream().mapToInt(s -> s.text().length()).sum();
    }

    private static void drain() {
        // run queued EDT work (we're already on the EDT inside invokeAndWait)
        java.awt.EventQueue queue = java.awt.Toolkit.getDefaultToolkit().getSystemEventQueue();
        try {
            while (queue.peekEvent() != null) {
                java.awt.AWTEvent event = queue.getNextEvent();
                if (event instanceof java.awt.ActiveEvent active) active.dispatch();
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
