package pdf_editor.view;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import pdf_editor.domain.NoteSpans;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.Structure;
import pdf_editor.domain.StructureNumbering;
import pdf_editor.rendering.NoteTextDocumentFactory;
import pdf_editor.rendering.PdfBodyFlowLayout;
import pdf_editor.rendering.PdfWrapTextLayout;

import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import java.awt.Point;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What is seen while typing is what the page shows afterwards, at any zoom: the editor lays the text out
 * at 100% exactly like the page and only draws it larger or smaller.
 */
@Timeout(60)
class ZoomedEditingParityTest {
    private interface EdtTest { void run(InlineNoteEditor editor) throws Exception; }

    private static void onEditor(List<PdfDocument.NoteSpan> spans, double zoom, AtomicReference<List<PdfDocument.NoteSpan>> committed,
                                 EdtTest test) throws Exception {
        Throwable[] failure = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), zoom, committed::set, () -> { });
            editor.useBorderlessFrame();   // as the page sets up body editing
            editor.setSize(Math.round(PdfDocument.BODY_WIDTH * (float) zoom), Math.round(PdfDocument.BODY_HEIGHT * (float) zoom));
            try { test.run(editor); } catch (Throwable t) { failure[0] = t; }
        });
        if (failure[0] instanceof Exception e) throw e;
        if (failure[0] instanceof Error e) throw e;
    }

    private static void type(InlineNoteEditor editor, String keys) {
        for (char c : keys.toCharArray()) editor.replaceSelection(String.valueOf(c));
    }

    // every line of the page, against where the editor draws it (scaled back to page points)
    private static void assertSameLines(InlineNoteEditor editor, List<PdfDocument.NoteSpan> page, double zoom) throws Exception {
        String text = NoteSpans.plainText(page);
        int offset = 0, lines = 0;
        for (var line : PdfWrapTextLayout.page(page, 0, List.of()).lines()) {
            for (var segment : line.segments()) {
                Rectangle2D typed = editor.modelToView2D(offset);
                assertEquals(segment.x(), PdfDocument.BODY_LEFT + typed.getX() / zoom, 1.0,
                        "piece at " + offset + " moved sideways at zoom " + zoom);
                assertEquals(line.top(), PdfDocument.BODY_TOP + typed.getY() / zoom, 1.0,
                        "row of " + offset + " moved up or down at zoom " + zoom);
                offset += segment.text().length();
            }
            if (offset < text.length() && text.charAt(offset) == '\n') offset++;
            lines++;
        }
        assertTrue(lines >= 2, "the sample spans several lines");
    }

    private static final String LONG = "The quick brown fox jumps over the lazy dog. Pack my box with five dozen liquor "
            + "jugs. How vexingly quick daft zebras jump! Sphinx of black quartz, judge my vow.\nSecond paragraph.";

    @ParameterizedTest
    @ValueSource(doubles = {0.5, 0.8, 1.0, 1.25, 1.5, 2.0})
    void plainTextBreaksWhereThePageBreaksIt(double zoom) throws Exception {
        var spans = List.of(new PdfDocument.NoteSpan(LONG, false, false, false, 16));
        onEditor(spans, zoom, new AtomicReference<>(), editor -> assertSameLines(editor, spans, zoom));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.8, 1.5})
    void typedStructureLooksTheSameAfterEditing(double zoom) throws Exception {
        var committed = new AtomicReference<List<PdfDocument.NoteSpan>>();
        onEditor(List.of(new PdfDocument.NoteSpan("", false, false, false, 16)), zoom, committed, editor -> {
            type(editor, "\\section Limits\n");
            type(editor, "\\definition A sequence converges when its terms stay as close to the limit as we like.\n");
            type(editor, "So $$\\sum_{k=0}^{\\infty} q^k = \\frac{1}{1-q}$$");
            type(editor, "\\theorem Bounded monotone sequences $a_n$ converge.\n");
            editor.insertDisplayFormula("E=mc^2", true);
            type(editor, "The end.");
            editor.doLayout();
            var page = StructureNumbering.number(List.of(), NoteTextDocumentFactory.toSpans(editor));
            assertSameLines(editor, page, zoom);
            editor.finish();
            assertEquals(page, StructureNumbering.number(List.of(), committed.get()), "the page gets what was typed");
        });
    }

    @Test void aStatementAfterAHeadingIsTypedInTheTextSizeNotTheHeadingSize() throws Exception {
        onEditor(List.of(new PdfDocument.NoteSpan("", false, false, false, 16)), 1.5, new AtomicReference<>(), editor -> {
            type(editor, "\\section Limits\n\\definition Words");
            var spans = NoteTextDocumentFactory.toSpans(editor);
            var definition = spans.stream().filter(s -> s.structure() == Structure.DEFINITION).findFirst().orElseThrow();
            var heading = spans.stream().filter(s -> s.structure() == Structure.SECTION).findFirst().orElseThrow();
            assertTrue(heading.size() > definition.size(), "headings are larger");
            String plain = editor.getDocument().getText(0, editor.getDocument().getLength());
            var words = editor.getStyledDocument().getCharacterElement(plain.indexOf("Words")).getAttributes();
            assertEquals(definition.size(), StyleConstants.getFontSize(words));
            assertFalse(StyleConstants.isBold(words));
            assertEquals(StyleConstants.getFontFamily(words), definition.fontFamily(), "same font as the text");
            assertNotEquals("Monospaced", definition.fontFamily());
        });
    }

    // what the keyboard does: Enter runs Swing's insert-break action (which restores the old typing style)
    private static void press(InlineNoteEditor editor, String keys) {
        var enter = editor.getActionMap().get(javax.swing.text.DefaultEditorKit.insertBreakAction);
        assertSame(enter, editor.getActionMap().get(editor.getInputMap().get(
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ENTER, 0))), "what Enter is bound to");
        for (char c : keys.toCharArray()) {
            if (c == '\n') enter.actionPerformed(new java.awt.event.ActionEvent(editor, java.awt.event.ActionEvent.ACTION_PERFORMED, "\n"));
            else editor.replaceSelection(String.valueOf(c));   // what a typed key does
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"\\section ", "\\title ", "menu"})
    void pressingEnterAfterAHeadingOrStatementGoesBackToTheText(String how) throws Exception {
        onEditor(List.of(new PdfDocument.NoteSpan("Mathematics Analysis\n", false, false, false, 16)), 1.82,
                new AtomicReference<>(), editor -> {
            editor.setCaretPosition(editor.getDocument().getLength());
            if (how.equals("menu")) editor.insertStructure(Structure.SECTION); else press(editor, how);
            press(editor, "First section\n\nhi");
            var spans = NoteTextDocumentFactory.toSpans(editor);
            var hi = spans.get(spans.size() - 1);
            assertEquals("hi", hi.text());
            assertEquals(16, hi.size(), "back to the text's size");
            assertFalse(hi.bold(), "not bold");
            assertFalse(hi.italic(), "not italic");
            var empty = spans.get(spans.size() - 2);
            assertEquals(16, empty.size(), "the empty line after it is plain text too");
        });
    }

    @Test void resizingAHeadingResizesItsNumberAndResizingFormulasRedrawsThem() throws Exception {
        onEditor(List.of(new PdfDocument.NoteSpan("", false, false, false, 16)), 1.5, new AtomicReference<>(), editor -> {
            type(editor, "\\section First section\nArea $x^2$ here");
            String plain = editor.getDocument().getText(0, editor.getDocument().getLength());
            int textStart = 1, textEnd = plain.indexOf('\n');
            editor.select(textStart, textEnd);   // the heading's words, as a drag across them selects
            editor.fontSize(30);
            var spans = NoteTextDocumentFactory.toSpans(editor);
            var number = spans.get(0);
            assertEquals(Structure.SECTION, number.structure());
            assertEquals(30, number.size(), "the number follows its heading");
            var drawn = (pdf_editor.rendering.StructureLabel) StyleConstants.getIcon(
                    editor.getStyledDocument().getCharacterElement(0).getAttributes());
            assertEquals(pdf_editor.rendering.InlineObjects.of(number).getIconHeight(), drawn.getIconHeight(),
                    "and is drawn at that size");
            assertEquals(textStart, editor.getSelectionStart(), "the selection is left as it was");

            int formula = plain.indexOf(PdfDocument.NoteSpan.FORMULA_CHAR, textEnd);
            int before = StyleConstants.getIcon(editor.getStyledDocument().getCharacterElement(formula).getAttributes()).getIconHeight();
            editor.select(formula, formula + 1);
            editor.fontSize(32);
            int after = StyleConstants.getIcon(editor.getStyledDocument().getCharacterElement(formula).getAttributes()).getIconHeight();
            assertTrue(after > before, "a resized formula is drawn larger");
            assertSameLines(editor, StructureNumbering.number(List.of(), NoteTextDocumentFactory.toSpans(editor)), 1.5);
        });
    }

    @Test void anyRepaintRequestRedrawsTheWholeEditor() throws Exception {
        // views ask in 100% coordinates, the caret in zoomed ones: a part would be left with stale pixels
        org.junit.jupiter.api.Assumptions.assumeFalse(java.awt.GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(List.of(
                    new PdfDocument.NoteSpan("Text", false, false, false, 16))), 1.82, s -> { }, () -> { });
            var frame = new javax.swing.JFrame();
            try {
                frame.add(editor);
                frame.setSize(400, 300);
                frame.setVisible(true);
                var manager = javax.swing.RepaintManager.currentManager(editor);
                manager.paintDirtyRegions();
                editor.repaint(10, 10, 2, 2);
                assertEquals(new java.awt.Rectangle(0, 0, editor.getWidth(), editor.getHeight()),
                        manager.getDirtyRegion(editor));
            } finally { frame.dispose(); }
        });
    }

    @Test void clicksLandOnTheCharacterUnderTheMouseAtAnyZoom() throws Exception {
        var spans = List.of(new PdfDocument.NoteSpan(LONG, false, false, false, 16));
        for (double zoom : new double[] {0.8, 2.0}) {
            onEditor(spans, zoom, new AtomicReference<>(), editor -> {
                int target = LONG.indexOf("zebras");
                Rectangle2D at = editor.modelToView2D(target);
                int hit = editor.viewToModel2D(new Point((int) Math.round(at.getX() + 2 * zoom),
                        (int) Math.round(at.getCenterY())));
                assertEquals(target, hit, "click at zoom " + zoom);
                assertTrue(editor.getPreferredSize().height < editor.getHeight(), "measured at this zoom");
            });
        }
    }
}
