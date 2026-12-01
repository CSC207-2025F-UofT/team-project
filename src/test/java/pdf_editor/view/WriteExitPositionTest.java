package pdf_editor.view;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import pdf_editor.domain.PdfDocument;
import pdf_editor.rendering.NoteTextDocumentFactory;
import pdf_editor.rendering.PdfBodyFlowLayout;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.use_case.DocumentEditor;

import javax.swing.SwingUtilities;
import java.awt.Insets;
import java.awt.geom.Rectangle2D;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Leaving Write must not move text: the editor and the page layout put every line in the same place. */
class WriteExitPositionTest {
    private static final String TEXT = "The quick brown fox jumps over the lazy dog. Pack my box with five dozen "
            + "liquor jugs. How vexingly quick daft zebras jump! Sphinx of black quartz, judge my vow.\n"
            + "Second paragraph here.\nThird.";

    @ParameterizedTest
    @ValueSource(ints = {10, 12, 16, 24})
    void bodyLinesStayWhereTheyWereTyped(int size) throws Exception {
        var spans = List.of(new PdfDocument.NoteSpan(TEXT, false, false, false, size));
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), 1.0, s -> { }, () -> { });
            editor.useBorderlessFrame();   // exactly as the page sets up Write
            editor.setSize(Math.round(PdfDocument.BODY_WIDTH), Math.round(PdfDocument.BODY_HEIGHT));
            editor.doLayout();
            var lines = PdfWrapTextLayout.page(spans, 0, List.of()).lines();
            assertTrue(lines.size() >= 3);
            int offset = 0;
            try {
                for (var line : lines) {
                    Rectangle2D typed = editor.modelToView2D(offset);
                    assertEquals(line.top(), PdfDocument.BODY_TOP + typed.getY(), 0.5,
                            "line at offset " + offset + " moved vertically");
                    assertEquals(line.segments().get(0).x(), PdfDocument.BODY_LEFT + typed.getX(), 0.5,
                            "line at offset " + offset + " moved sideways");
                    offset += line.segments().stream().mapToInt(s -> s.text().length()).sum();
                    if (offset < TEXT.length() && TEXT.charAt(offset) == '\n') offset++;
                }
            } catch (javax.swing.text.BadLocationException e) { fail(e); }
        });
    }

    @Test
    void textBoxEditorKeepsTheRenderedTextGapAtAnyZoom() throws Exception {
        var note = new DocumentEditor().addNote(0, "Note", 10, 10);
        SwingUtilities.invokeAndWait(() -> {
            Insets gap = NoteTextDocumentFactory.TEXT_INSETS;
            for (double zoom : new double[] {1.0, 2.0}) {
                Insets framed = new InlineNoteEditor(note, zoom, s -> { }, () -> { }).getInsets();
                assertEquals(Math.round(gap.top * zoom), framed.top, "top at zoom " + zoom);
                assertEquals(Math.round(gap.left * zoom), framed.left, "left at zoom " + zoom);
                var body = new InlineNoteEditor(note, zoom, s -> { }, () -> { });
                body.useBorderlessFrame();
                assertEquals(Math.round(gap.left * zoom), body.getInsets().left, "body left at zoom " + zoom);
            }
        });
    }
}
