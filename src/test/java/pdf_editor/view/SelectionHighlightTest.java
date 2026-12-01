package pdf_editor.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.Structure;
import pdf_editor.domain.StructureNumbering;
import pdf_editor.rendering.InlineObjects;
import pdf_editor.rendering.PdfBodyFlowLayout;

import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Selected structure marks and formulas show the selection like the text around them. */
@Timeout(60)
class SelectionHighlightTest {
    private static final String TIMES = "Times New Roman";

    private static double selectedShare(InlineNoteEditor editor, int offset, double zoom) throws Exception {
        Rectangle2D left = editor.modelToView2D(offset), right = editor.modelToView2D(offset + 1);
        int w = editor.getWidth(), h = editor.getHeight();
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        editor.paint(g);
        g.dispose();
        int selection = editor.getSelectionColor().getRGB() & 0xFFFFFF, hits = 0, all = 0;
        // the object's lower half: its text part (headings keep room above that isn't highlighted)
        for (int x = (int) left.getX() + 1; x < (int) right.getX() - 1; x++)
            for (int y = (int) (left.getCenterY()); y < (int) left.getMaxY() - 1; y++) {
                all++;
                if ((image.getRGB(x, y) & 0xFFFFFF) == selection) hits++;
            }
        return all == 0 ? 0 : hits / (double) all;
    }

    @Test void aSelectedHeadingNumberAndFormulaAreHighlighted() throws Exception {
        var spans = StructureNumbering.number(List.of(), List.of(
                PdfDocument.NoteSpan.label(Structure.CHAPTER, true, false, 27, TIMES),
                new PdfDocument.NoteSpan("Limits\n", true, false, false, 27, TIMES),
                new PdfDocument.NoteSpan("Area ", false, false, false, 16, TIMES),
                PdfDocument.NoteSpan.formula("x^2+y^2", 16, TIMES),
                new PdfDocument.NoteSpan(" here", false, false, false, 16, TIMES)));
        Throwable[] failure = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                for (double zoom : new double[] {1.0, 1.5}) {
                    var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), zoom, s -> { }, () -> { });
                    editor.useBorderlessFrame();
                    editor.setSize((int) Math.round(PdfDocument.BODY_WIDTH * zoom), 300);
                    editor.doLayout();
                    int formula = "￼Limits\nArea ".length();
                    assertTrue(InlineObjects.of(spans.get(0)).getIconWidth() > 0);
                    assertEquals(0.0, selectedShare(editor, 0, zoom), 0.01, "nothing selected yet");
                    editor.select(0, editor.getDocument().getLength());
                    editor.getCaret().setSelectionVisible(true);   // as when the editor has the focus
                    assertTrue(selectedShare(editor, 0, zoom) > 0.5, "the chapter number shows it is selected at zoom " + zoom);
                    assertTrue(selectedShare(editor, formula, zoom) > 0.3, "and so does the formula at zoom " + zoom);
                    editor.select(formula + 1, formula + 3);
                    assertEquals(0.0, selectedShare(editor, 0, zoom), 0.01, "unselected marks stay plain");
                }
            } catch (Throwable t) { failure[0] = t; }
        });
        if (failure[0] instanceof Exception e) throw e;
        if (failure[0] instanceof Error e) throw e;
    }
}
