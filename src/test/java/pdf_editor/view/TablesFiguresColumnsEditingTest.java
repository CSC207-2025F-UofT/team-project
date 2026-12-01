package pdf_editor.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pdf_editor.domain.NoteSpans;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.Picture;
import pdf_editor.domain.Structure;
import pdf_editor.domain.StructureNumbering;
import pdf_editor.domain.Tabular;
import pdf_editor.rendering.ColumnLayout;
import pdf_editor.rendering.NoteTextDocumentFactory;
import pdf_editor.rendering.ParagraphFormats;
import pdf_editor.rendering.PdfBodyFlowLayout;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.rendering.TableBlock;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tables (tabular, array), figure and table floats with numbered captions, minipages and multicols: typed
 * or inserted, they look the same while editing as on the page afterwards, at any zoom.
 */
@Timeout(60)
class TablesFiguresColumnsEditingTest {
    private static final String F = PdfDocument.NoteSpan.FORMULA_CHAR;
    private static final String TIMES = "Times New Roman";
    private static final String WORDS = "words that go on and on until they wrap onto another line of the column";

    private interface EdtTest { void run(InlineNoteEditor editor) throws Exception; }

    private static InlineNoteEditor editor(List<PdfDocument.NoteSpan> spans, double zoom) {
        var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), zoom, s -> { }, () -> { });
        editor.useBorderlessFrame();
        editor.setSize(Math.round(PdfDocument.BODY_WIDTH * (float) zoom), Math.round(PdfDocument.BODY_HEIGHT * (float) zoom));
        editor.setTablePrompt((kind, table) -> null);   // no dialogs in tests
        return editor;
    }

    private static void onEdt(Runnable step) throws Exception {
        Throwable[] failure = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> { try { step.run(); } catch (Throwable t) { failure[0] = t; } });
        if (failure[0] instanceof Exception e) throw e;
        if (failure[0] instanceof Error e) throw e;
    }

    private static void onEditor(double zoom, EdtTest test) throws Exception {
        onEdt(() -> {
            try { test.run(editor(EMPTY, zoom)); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    private static final List<PdfDocument.NoteSpan> EMPTY = List.of(new PdfDocument.NoteSpan("", false, false, false, 16));

    private static void type(InlineNoteEditor editor, String keys) {
        var enter = editor.getActionMap().get(javax.swing.text.DefaultEditorKit.insertBreakAction);
        for (char c : keys.toCharArray()) {
            if (c == '\n') enter.actionPerformed(new java.awt.event.ActionEvent(editor, java.awt.event.ActionEvent.ACTION_PERFORMED, "\n"));
            else editor.replaceSelection(String.valueOf(c));
        }
    }

    private static List<PdfDocument.NoteSpan> spans(InlineNoteEditor editor) { return NoteTextDocumentFactory.toSpans(editor); }

    private static List<String> kinds(List<PdfDocument.NoteSpan> spans) {
        List<String> out = new ArrayList<>();
        for (var s : spans) if (s.structure() != null) out.add(s.structure().texName() + (s.number() == null ? "" : "=" + s.number()));
        return out;
    }

    /** Every piece of every line: where the editor draws it (back in page points) and where the page does. */
    static int assertSameLines(InlineNoteEditor editor, List<PdfDocument.NoteSpan> before, double zoom) throws Exception {
        editor.doLayout();
        var page = StructureNumbering.number(before, spans(editor));
        String plain = NoteSpans.plainText(page);
        int offset = 0, lines = 0;
        var layout = PdfWrapTextLayout.page(before, page, 0, List.of());
        assertEquals(plain.length(), layout.until(), "the sample fits on its page");
        for (var line : layout.lines()) {
            for (var segment : line.segments()) {
                Rectangle2D typed = editor.modelToView2D(offset);
                assertEquals(segment.x(), PdfDocument.BODY_LEFT + typed.getX() / zoom, 1.0,
                        "piece at " + offset + " (" + segment.text().strip() + ") moved sideways at zoom " + zoom);
                assertEquals(line.top(), PdfDocument.BODY_TOP + typed.getY() / zoom, 1.0,
                        "row of " + offset + " (" + segment.text().strip() + ") moved up or down at zoom " + zoom);
                offset += segment.text().length();
            }
            if (offset < plain.length() && plain.charAt(offset) == '\n') offset++;
            lines++;
        }
        return lines;
    }

    static Picture picture(int w, int h) {
        try {
            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            var g = image.createGraphics();
            g.setColor(java.awt.Color.BLUE);
            g.fillOval(0, 0, w, h);
            g.dispose();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "png", out);
            return new Picture(out.toByteArray(), w, h);
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }

    private static Tabular sample() {
        return Tabular.parse("{|l|c|r|}\\hline Name & $x^2$ & Value \\\\ \\hline alpha & $\\frac{1}{2}$ & 12 \\\\ beta & b & 3 \\\\ \\hline");
    }

    // ---- parity ----

    @ParameterizedTest
    @ValueSource(doubles = {0.5, 0.8, 1.0, 1.5, 2.0})
    void multicolsBalanceTheSameWhileEditing(double zoom) throws Exception {
        onEditor(zoom, editor -> {
            type(editor, "Before the columns.\n");
            type(editor, "\\begin{multicols}{2}\\begin{enumerate}One " + WORDS + "\nTwo\nThree " + WORDS
                    + "\nFour\nFive " + WORDS + "\n\n");
            type(editor, "A paragraph in the columns " + WORDS + ".\n\\end ");
            type(editor, "After the columns, across the whole page " + WORDS + ".");
            var formats = ParagraphFormats.of(List.of(), spans(editor));
            assertNotNull(formats.get(1).column(), "the list is in the columns");
            assertNull(formats.get(formats.size() - 1).column(), "the text after \\end is not: " + kinds(spans(editor))
                    + " " + NoteSpans.plainText(spans(editor)).replace(F, "#").replace(WORDS, "W"));
            assertTrue(assertSameLines(editor, List.of(), zoom) > 8);
            // the columns really stand side by side: some item starts right of the middle
            var page = PdfWrapTextLayout.page(StructureNumbering.number(List.of(), spans(editor)), 0, List.of());
            float middle = PdfDocument.BODY_LEFT + PdfDocument.BODY_WIDTH / 2;
            assertTrue(page.lines().stream().anyMatch(l -> !l.segments().isEmpty() && l.segments().get(0).x() > middle),
                    "a second column");
        });
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.8, 1.0, 1.5})
    void minipagesStandSideBySideWhileEditing(double zoom) throws Exception {
        onEditor(zoom, editor -> {
            type(editor, "\\begin{minipage}{0.45\\textwidth}Left box " + WORDS + "\nsecond line\n\\end ");
            type(editor, "\\begin{minipage}{0.4\\textwidth}Right box " + WORDS + "\n\\end ");
            type(editor, "Below both.");
            var s = spans(editor);
            assertEquals(List.of("minipage", "end=minipage", "minipage", "end=minipage"), kinds(s));
            assertEquals("0.45\\textwidth", s.get(0).source());
            var formats = ParagraphFormats.of(List.of(), s);
            assertEquals(formats.get(0).column().group(), formats.get(2).column().group(), "one row of minipages");
            assertNotEquals(formats.get(0).column().box(), formats.get(2).column().box());
            assertSameLines(editor, List.of(), zoom);
            String plain = NoteSpans.plainText(s);
            Rectangle2D left = editor.modelToView2D(plain.indexOf("Left")), right = editor.modelToView2D(plain.indexOf("Right"));
            assertEquals(left.getY(), right.getY(), 0.5, "both boxes start at the top of the row");
            assertTrue(right.getX() / zoom > PdfDocument.BODY_WIDTH / 2, "the second box is on the right");
        });
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.8, 1.0, 1.5})
    void figuresAndTablesLookTheSameAndNumberTheirCaptions(double zoom) throws Exception {
        onEditor(zoom, editor -> {
            editor.setPicturePrompt(() -> picture(120, 80));
            editor.setTablePrompt((kind, table) -> sample());
            type(editor, "Some text first " + WORDS + ".\n");
            editor.insertStructure(Structure.FIGURE);
            type(editor, "A blue circle");
            editor.setCaretPosition(editor.getDocument().getLength());
            type(editor, "Between them.\n");
            editor.insertStructure(Structure.TABLE);
            type(editor, "Some values");
            editor.setCaretPosition(editor.getDocument().getLength());
            type(editor, "\\begin{figure}");
            editor.insertTable(Structure.ARRAY, Tabular.parse("{cc}a & b \\\\ c & \\sqrt{d}"));
            type(editor, "\\caption Second figure\n\\end ");
            var s = spans(editor);
            assertEquals(List.of("figure", "includegraphics", "caption=Figure 1", "end=figure",
                    "table", "caption=Table 1", "tabular", "end=table",
                    "figure", "array", "caption=Figure 2", "end=figure"), kinds(s));
            String plain = NoteSpans.plainText(s);
            assertTrue(plain.contains(F + "A blue circle" + F + "\n"), plain);
            var formats = ParagraphFormats.of(List.of(), s);
            assertEquals(ParagraphFormats.Align.CENTER, formats.get(1).align(), "a figure's content is centred");
            assertSameLines(editor, List.of(), zoom);
        });
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.8, 1.5})
    void columnsContinuedFromThePageBeforeLookTheSame(double zoom) throws Exception {
        var multicols = PdfDocument.NoteSpan.label(Structure.MULTICOLS, "3", false, false, 12, TIMES);
        var earlier = List.of(multicols, new PdfDocument.NoteSpan("started on page one\n", false, false, false, 12));
        List<PdfDocument.NoteSpan> here = new ArrayList<>();
        for (int i = 1; i <= 9; i++) here.add(new PdfDocument.NoteSpan("Entry " + i + (i % 3 == 0 ? " " + WORDS : "") + "\n",
                false, false, false, 12));
        here.add(PdfDocument.NoteSpan.label(Structure.END, false, false, 12, TIMES));
        here.add(new PdfDocument.NoteSpan("\nafter", false, false, false, 12));
        onEdt(() -> {
            try {
                var editor = editor(here, zoom);
                editor.setSurroundings(List.of(earlier), List.of());
                assertNotNull(ParagraphFormats.of(earlier, spans(editor)).get(0).column(), "still in the columns");
                assertSameLines(editor, earlier, zoom);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ---- typing ----

    @Test void typedTabularGetsItsColumnsAndOpensTheCellEditor() throws Exception {
        AtomicReference<InlineNoteEditor> made = new AtomicReference<>();
        AtomicReference<Tabular> asked = new AtomicReference<>();
        onEdt(() -> {
            var editor = editor(EMPTY, 1.0);
            editor.setTablePrompt((kind, table) -> {
                asked.set(table);
                return table.withCell(0, 0, "filled").withCell(1, 2, "$x$");
            });
            made.set(editor);
            type(editor, "\\begin{tabular}");
            assertEquals(List.of(), kinds(spans(editor)), "waits for the column spec");
            type(editor, "{|l|c|r|}");
        });
        onEdt(() -> { });   // the cell editor opens once the typing is over
        onEdt(() -> {
            var editor = made.get();
            assertNotNull(asked.get(), "the cell editor was opened");
            assertEquals("|l|c|r|", asked.get().spec());
            assertEquals(2, asked.get().rows().size());
            var s = spans(editor);
            assertEquals(List.of("tabular"), kinds(s));
            Tabular now = Tabular.parse(s.get(0).source());
            assertEquals("filled", now.cell(0, 0));
            assertEquals("$x$", now.cell(1, 2));
            var icon = StyleConstants.getIcon(editor.getStyledDocument().getCharacterElement(0).getAttributes());
            assertInstanceOf(TableBlock.class, icon);
        });
    }

    @Test void typedColumnsTakeTheirArgumentOrTheDefault() throws Exception {
        onEditor(1.0, editor -> {
            type(editor, "\\begin{multicols}{3}a\nb\n\\end \\begin{minipage} x\n\\end ");
            var s = spans(editor);
            assertEquals(List.of("multicols", "end=multicols", "minipage", "end=minipage"), kinds(s));
            assertEquals("3", s.get(0).source());
            assertEquals(Structure.MINIPAGE.defaultArgument(),
                    s.stream().filter(x -> x.structure() == Structure.MINIPAGE).findFirst().orElseThrow().source(),
                    "\\begin{minipage} and a space: the default width");
            var formats = ParagraphFormats.of(List.of(), s);
            assertEquals(3, formats.get(0).column().count());
        });
    }

    @Test void aCaptionIsOnlyTypedInsideAFloat() throws Exception {
        onEditor(1.0, editor -> {
            type(editor, "\\caption outside");
            assertEquals(List.of(), kinds(spans(editor)), "outside a float it stays text");
            editor.setText("");
            type(editor, "\\begin{table}\\caption Inside\n\\end ");
            assertEquals(List.of("table", "caption=Table 1", "end=table"), kinds(spans(editor)));
        });
    }

    @Test void doubleClickingATableEditsIt() throws Exception {
        onEditor(1.0, editor -> {
            editor.setTablePrompt((kind, table) -> table.withColumnAt(table.columns().size()).withCell(0, 2, "new"));
            editor.insertTable(Structure.TABULAR, Tabular.empty(2, 2));
            editor.doLayout();
            var at = editor.modelToView2D(0);
            assertTrue(editor.editFormulaAt(new java.awt.Point((int) at.getCenterX() + 2, (int) at.getCenterY())));
            Tabular now = Tabular.parse(spans(editor).get(0).source());
            assertEquals(3, now.columns().size());
            assertEquals("new", now.cell(0, 2));
        });
    }

    @Test void theTableEditorEditsCellsColumnsAndRules() throws Exception {
        onEdt(() -> {
            var editor = new TableEditorDialog.Editor(Structure.TABULAR, Tabular.empty(2, 2));
            editor.grid.setValueAt("Tom & Jerry", 0, 0);
            editor.setCell(1, 1, "two\\\\lines");
            editor.cycleAlign(1);
            editor.addColumn();
            editor.grid.changeSelection(0, 0, false, false);
            editor.addRow();
            editor.lines.setSelectedIndex(Tabular.Lines.GRID.ordinal());
            Tabular t = editor.result();
            assertEquals("Tom \\& Jerry", t.cell(0, 0), "a bare & stays in its cell");
            assertEquals("two lines", t.cell(2, 1), "\\\\ can't end a row from inside a cell (now one row lower)");
            assertEquals(List.of(Tabular.Align.LEFT, Tabular.Align.CENTER, Tabular.Align.CENTER), t.columns());
            assertEquals(3, t.rows().size());
            assertEquals("", t.cell(1, 0), "the new row went under the selected one");
            assertEquals(Tabular.Lines.GRID, t.lines());
            assertEquals(t, Tabular.parse(t.toLatex()));
            assertEquals("2 · centre", editor.grid.getColumnName(1));
        });
    }

    @Test void theColumnLayoutAttributeFollowsTheParagraphs() throws Exception {
        onEditor(1.0, editor -> {
            type(editor, "\\begin{multicols}{2}a\nb\n\\end ");
            var root = editor.getStyledDocument().getDefaultRootElement();
            assertTrue(root.getElement(0).getAttributes().getAttribute(ColumnLayout.KEY) instanceof ColumnLayout.Column c
                    && c.count() == 2);
            editor.setText("plain");
            assertEquals(ColumnLayout.FLOW, editor.getStyledDocument().getDefaultRootElement().getElement(0)
                    .getAttributes().getAttribute(ColumnLayout.KEY));
        });
    }
}
