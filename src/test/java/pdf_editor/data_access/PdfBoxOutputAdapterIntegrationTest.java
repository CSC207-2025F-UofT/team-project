package pdf_editor.data_access;

import pdf_editor.adapter.PngImages;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import pdf_editor.use_case.MaterialStore;
import pdf_editor.domain.PdfDocument;
import pdf_editor.use_case.DocumentEditor;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** Real PDFBox round-trip tests, not a fake export port. */
class PdfBoxOutputAdapterIntegrationTest {
    @TempDir Path temp;
    private final PdfBoxOutputAdapter adapter = new PdfBoxOutputAdapter();

    @Test void emptyDocumentExportsOneA4Page() throws Exception {
        Path file = temp.resolve("empty.pdf");
        adapter.export(new PdfDocument(), file);
        try (PDDocument pdf = PDDocument.load(file.toFile())) {
            assertEquals(1, pdf.getNumberOfPages());
            assertEquals(PDRectangle.A4.getWidth(), pdf.getPage(0).getMediaBox().getWidth());
            assertEquals(PDRectangle.A4.getHeight(), pdf.getPage(0).getMediaBox().getHeight());
        }
    }
    @Test void formulaExportKeepsCopyableLatexAppendix() throws Exception {
        var editor = new DocumentEditor();
        editor.place(0, new MaterialStore().addCalculation("x^2+1=", "=2"), 45, 60, 300, 110);
        Path file = temp.resolve("formula.pdf");
        adapter.export(editor.snapshot(), file);
        try (PDDocument pdf = PDDocument.load(file.toFile())) {
            assertEquals(2, pdf.getNumberOfPages());
            String text = new PDFTextStripper().getText(pdf);
            assertTrue(text.contains("Appendix"));
            assertTrue(text.contains("x^2+1="));
            assertTrue(text.contains("Result: =2"));
            var artwork = pdf.getPage(0).getResources().getXObjectNames().iterator();
            assertTrue(artwork.hasNext(), "Formula page must actually contain embedded artwork");
            assertTrue(pdf.getPage(0).getResources().getXObject(artwork.next()) instanceof PDFormXObject,
                    "Formula is placed as vector form content");
            assertEquals(0, imagesIn(pdf.getPage(0).getResources()), "Formula is not a bitmap");
            assertTrue(drawsPaths(pdf.getPage(0).getResources()), "Formula glyphs are vector outlines");
        }
    }
    @Test void bodyTextAndNotesExportAsVectorsNotBitmaps() throws Exception {
        var editor = new DocumentEditor();
        editor.addNote(0, "Note content", 20, 280);
        editor.place(0, new MaterialStore().addFormula("\\frac{a}{b}+\\sqrt{x}"), 40, 40, 200, 80);
        Path file = temp.resolve("vector.pdf");
        adapter.export(editor.snapshot(), file);
        try (PDDocument pdf = PDDocument.load(file.toFile())) {
            assertEquals(0, imagesIn(pdf.getPage(0).getResources()), "No rasterized text or formulas");
            assertTrue(drawsPaths(pdf.getPage(0).getResources()));
        }
    }
    @Test void graphPictureStaysAnEmbeddedImage() throws Exception {
        var graphPixels = new BufferedImage(100, 60, BufferedImage.TYPE_INT_RGB);
        var editor = new DocumentEditor();
        editor.place(0, MaterialStore.region("plot", PngImages.encode(graphPixels)), 20, 20, 300, 200);
        Path file = temp.resolve("picture.pdf");
        adapter.export(editor.snapshot(), file);
        try (PDDocument pdf = PDDocument.load(file.toFile())) {
            assertEquals(1, imagesIn(pdf.getPage(0).getResources()), "A picture is still a picture");
        }
    }

    private static int imagesIn(PDResources resources) throws java.io.IOException {
        if (resources == null) return 0;
        int count = 0;
        for (COSName name : resources.getXObjectNames()) {
            PDXObject x = resources.getXObject(name);
            if (x instanceof PDImageXObject) count++;
            else if (x instanceof PDFormXObject form) count += imagesIn(form.getResources());
        }
        return count;
    }

    // A form whose content stream fills or strokes paths: glyph outlines and rules, not pixels.
    private static boolean drawsPaths(PDResources resources) throws java.io.IOException {
        if (resources == null) return false;
        for (COSName name : resources.getXObjectNames()) {
            if (!(resources.getXObject(name) instanceof PDFormXObject form)) continue;
            var parser = new org.apache.pdfbox.pdfparser.PDFStreamParser(form);
            parser.parse();
            for (Object token : parser.getTokens())
                if (token instanceof org.apache.pdfbox.contentstream.operator.Operator op
                        && java.util.Set.of("f", "f*", "B", "B*", "S").contains(op.getName())) return true;
            if (drawsPaths(form.getResources())) return true;
        }
        return false;
    }
    @Test void graphAndNoteExportDoNotCreateLatexAppendix() throws Exception {
        var graphPixels = new BufferedImage(100, 60, BufferedImage.TYPE_INT_RGB);
        for (int y=0; y<60; y++) for (int x=0; x<100; x++) graphPixels.setRGB(x,y,Color.BLUE.getRGB());
        var editor = new DocumentEditor();
        editor.place(0, MaterialStore.region("plot", PngImages.encode(graphPixels)), 20, 20, 300, 200);
        editor.addNote(0, "Note content", 20, 280);
        Path file = temp.resolve("graph.pdf");
        adapter.export(editor.snapshot(), file);
        try (PDDocument pdf = PDDocument.load(file.toFile())) {
            assertEquals(1, pdf.getNumberOfPages());
            assertTrue(pdf.getPage(0).getResources().getXObjectNames().iterator().hasNext());
        }
    }
    @Test void multiPageAndPreviewPreserveDocumentState() throws Exception {
        var editor = new DocumentEditor();
        editor.place(0, new MaterialStore().addFormula("a+b"), 20, 20, 200, 80);
        editor.addPage();
        editor.addNote(1, "Second page", 20, 20);
        var snapshot = editor.snapshot();
        var previews = adapter.preview(snapshot, 72);
        assertEquals(3, previews.size(), "Two content pages plus LaTeX appendix");
        assertEquals(2, snapshot.pageCount());
        for (var preview : previews) assertTrue(preview.png().length > 100);
    }
    @Test void invalidPreviewDpiIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> adapter.preview(new PdfDocument(), 0));
        assertThrows(IllegalArgumentException.class, () -> adapter.preview(new PdfDocument(), -1));
    }
    @Test void duplicateMaterialOnSeveralPagesHasSingleAppendixEntry() throws Exception {
        var source = new MaterialStore().addFormula("z^3");
        var editor = new DocumentEditor();
        editor.place(0, source, 40, 40, 200, 100);
        editor.addPage();
        editor.place(1, source, 40, 40, 200, 100);
        Path file = temp.resolve("duplicate.pdf");
        adapter.export(editor.snapshot(), file);
        try (PDDocument pdf = PDDocument.load(file.toFile())) {
            assertEquals(3, pdf.getNumberOfPages());
            String appendix = new PDFTextStripper().getText(pdf);
            // String.split takes a REGEX: a raw ^ is an anchor, not the
            // literal caret in z^3. Count the exact string instead.
            assertEquals(1, appendix.split(java.util.regex.Pattern.quote("Formula: z^3"), -1).length - 1);
        }
    }
}
