package pdf_editor.view;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import pdf_editor.domain.PdfDocument;
import pdf_editor.rendering.InlineFormula;
import pdf_editor.rendering.PdfBodyFlowLayout;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.rendering.TexArtwork;
import pdf_editor.rendering.TexTypesetter;

import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** When TeX's version of a formula arrives, page, editor and export all switch to it together. */
@Timeout(60)
class TexFormulaIntegrationTest {
    /** A stand-in engine: queued formulas become ready when the test says so. Only \mlfake… formulas. */
    static final class FakeTex implements TexTypesetter {
        final Map<String, TexArtwork> ready = new ConcurrentHashMap<>();
        final List<String> queued = new CopyOnWriteArrayList<>();
        final List<Runnable> listeners = new CopyOnWriteArrayList<>();
        final AtomicBoolean paintedAsVector = new AtomicBoolean();

        @Override public TexArtwork artwork(String latex) {
            if (!latex.startsWith("\\mlfake")) return null;
            TexArtwork art = ready.get(latex);
            if (art == null && !queued.contains(latex)) queued.add(latex);
            return art;
        }
        @Override public void addListener(Runnable listener) { listeners.add(listener); }

        void release() {
            for (String latex : queued) ready.put(latex, artwork(20 + latex.length(), 9, 4));
            queued.clear();
            listeners.forEach(Runnable::run);
        }

        TexArtwork artwork(double w, double h, double d) {
            return new TexArtwork() {
                public double width() { return w; }
                public double height() { return h; }
                public double depth() { return d; }
                public void paint(Graphics2D g, float x, float top, float scale) {
                    if (Boolean.TRUE.equals(g.getRenderingHint(InlineFormula.VECTOR_OUTPUT))) paintedAsVector.set(true);
                    g.setColor(Color.BLACK);
                    g.fill(new Rectangle2D.Double(x, top, w * 72 / 72.27 * scale, (h + d) * 72 / 72.27 * scale));
                }
            };
        }
    }

    private FakeTex fake;

    @BeforeEach void install() { fake = new FakeTex(); InlineFormula.useTex(fake); }
    @AfterEach void remove() { InlineFormula.useTex(TexTypesetter.NONE); }

    private static int unique = 0;
    private static String formula() { return "\\mlfake" + "abcdefghij".charAt(unique++ % 10) + System.nanoTime(); }

    @Test void formulasTakeTexSizesWhenTheArtworkArrivesAndListenersHear() {
        String latex = formula();
        InlineFormula f = InlineFormula.of(latex, 12);
        int before = f.getIconWidth();
        assertFalse(f.byTex(), "not ready yet: JLaTeXMath (or its fallback) draws it");
        AtomicInteger heard = new AtomicInteger();
        Runnable listener = heard::incrementAndGet;
        InlineFormula.addTexListener(listener);
        fake.release();
        assertTrue(f.byTex());
        double scale = 12 / 10.0, bp = 72 / 72.27;
        assertEquals((int) Math.ceil((20 + latex.length()) * bp * scale), f.getIconWidth());
        assertEquals((int) Math.ceil(9 * bp * scale), f.ascent(), "TeX's baseline");
        assertEquals(f.ascent() + (int) Math.ceil(4 * bp * scale), f.getIconHeight());
        assertNotEquals(before, f.getIconWidth());
        assertEquals(1, heard.get());
    }

    @Test void anOpenEditorReMeasuresAndStillAgreesWithThePage() throws Exception {
        String a = formula(), b = formula();
        var spans = List.of(new PdfDocument.NoteSpan("Text before ", false, false, false, 12),
                PdfDocument.NoteSpan.formula(a, 12, "Times New Roman"),
                new PdfDocument.NoteSpan(" words that go on long enough to wrap onto another line of the page "
                        + "body text area for sure, then ", false, false, false, 12),
                PdfDocument.NoteSpan.formula(b, 12, "Times New Roman"),
                new PdfDocument.NoteSpan(" end.", false, false, false, 12));
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), 1.0, s -> { }, () -> { });
            editor.useBorderlessFrame();
            editor.setSize(Math.round(PdfDocument.BODY_WIDTH), Math.round(PdfDocument.BODY_HEIGHT));
            editor.doLayout();
            fake.release();            // TeX's versions arrive while the editor is open
            editor.refreshFormulas();  // what the page does when it hears about it
            editor.doLayout();
            int offset = 0;
            try {
                for (var line : PdfWrapTextLayout.page(spans, 0, List.of()).lines())
                    for (var segment : line.segments()) {
                        Rectangle2D typed = editor.modelToView2D(offset);
                        assertEquals(segment.x(), PdfDocument.BODY_LEFT + typed.getX(), 0.5,
                                "piece at " + offset + " moved sideways");
                        offset += segment.text().length();
                    }
            } catch (javax.swing.text.BadLocationException e) { fail(e); }
        });
    }

    @Test void pdfExportDrawsTexFormulasAsVectors() throws Exception {
        String latex = formula();
        InlineFormula.of(latex, 12).getIconWidth();   // asks for it
        fake.release();
        var editor = new pdf_editor.use_case.DocumentEditor();
        editor.updateFlowingBody(0, List.of(List.of(new PdfDocument.NoteSpan("Area ", false, false, false, 12),
                PdfDocument.NoteSpan.formula(latex, 12, "Times New Roman"))));
        java.nio.file.Path file = java.nio.file.Files.createTempFile(
                java.nio.file.Path.of("target").toAbsolutePath(), "tex-export", ".pdf");
        try {
            new pdf_editor.data_access.PdfBoxOutputAdapter().export(editor.snapshot(), file);
            assertTrue(fake.paintedAsVector.get(), "export asks TeX artwork for vector shapes");
        } finally { java.nio.file.Files.deleteIfExists(file); }
    }
}
