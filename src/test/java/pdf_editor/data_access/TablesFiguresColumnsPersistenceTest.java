package pdf_editor.data_access;

import org.junit.jupiter.api.Test;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.Picture;
import pdf_editor.domain.SavedPdfDocument;
import pdf_editor.domain.Structure;
import pdf_editor.domain.Tabular;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Tables, figures with pictures and captions, minipages and multicols are saved as LaTeX and read back exactly. */
class TablesFiguresColumnsPersistenceTest {
    private static final String TIMES = "Times New Roman";

    private static PdfDocument.NoteSpan text(String s) { return new PdfDocument.NoteSpan(s, false, false, false, 12, TIMES); }
    private static PdfDocument.NoteSpan mark(Structure kind) { return PdfDocument.NoteSpan.label(kind, false, false, 12, TIMES); }

    private static Picture picture() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(6, 4, BufferedImage.TYPE_INT_ARGB), "png", out);
        return new Picture(out.toByteArray(), 150f, 100.5f);
    }

    private static List<PdfDocument.NoteSpan> body() throws Exception {
        Tabular table = Tabular.parse("{|l|r|}\\hline a & $x^2$ \\\\ \\hline 50\\% & \\#1 \\\\ \\hline");
        return List.of(
                mark(Structure.FIGURE), PdfDocument.NoteSpan.block(Structure.GRAPHICS, picture().encode(), 12, TIMES), text("\n"),
                mark(Structure.CAPTION), text("A picture"), mark(Structure.END), text("\n"),
                mark(Structure.TABLE), mark(Structure.CAPTION), text("Values\n"),
                PdfDocument.NoteSpan.block(Structure.TABULAR, table.toLatex(), 12, TIMES), mark(Structure.END), text("\n"),
                PdfDocument.NoteSpan.label(Structure.MULTICOLS, "3", false, false, 12, TIMES), text("in columns\n"),
                PdfDocument.NoteSpan.block(Structure.ARRAY, "{cc}1 & 0 \\\\ 0 & 1", 12, TIMES), mark(Structure.END), text("\n"),
                PdfDocument.NoteSpan.label(Structure.MINIPAGE, "0.45\\textwidth", false, false, 12, TIMES), text("boxed"),
                mark(Structure.END), text("\nafter"));
    }

    @Test void theyComeBackFromTheSavedProject() throws Exception {
        PdfDocument doc = new PdfDocument();
        doc.setBody(0, pdf_editor.domain.StructureNumbering.number(List.of(), body()));
        SavedPdfDocument saved = new SavedPdfDocument(UUID.randomUUID(), "Floats", Instant.ofEpochMilli(1000), doc, 0, 1.0);
        TexDocumentCodec codec = new TexDocumentCodec();
        byte[] project = codec.bytes(saved, null);
        PdfDocument back = codec.read(new ByteArrayInputStream(project)).document();
        assertEquals(doc.body(0), back.body(0), "every span, source and number");

        Map<String, byte[]> files = unzip(project);
        String tex = new String(files.get("main.tex"), StandardCharsets.UTF_8);
        String png = files.keySet().stream().filter(n -> n.startsWith("figures/picture-")).findFirst().orElseThrow();
        assertArrayEquals(picture().png(), files.get(png), "the picture is a file beside main.tex");
        assertTrue(tex.contains("{includegraphics}{[width=150bp,height=100.5bp]{" + png + "}}"), "real \\includegraphics");
        assertTrue(tex.contains("{tabular}{{|l|r|}\\hline a & $x^2$ \\\\ \\hline 50\\% & \\#1 \\\\ \\hline}")
                || tex.contains("{tabular}{\\mlraw{"), "the table's LaTeX, or base64 when it can't sit in braces");
        assertTrue(tex.contains("{multicols}{3}"), "the column count");
        assertTrue(tex.contains("{minipage}{0.45\\textwidth}"), "the box width");
        assertTrue(tex.contains("\\usepackage{float,multicol}"));
        assertTrue(tex.contains("\\@namedef{ml@d@tabular}#1{\\begin{tabular}#1\\end{tabular}}"), "LaTeX draws tables itself");
    }

    @Test void aMissingPictureIsAnError() throws Exception {
        String tex = TexDocumentCodec.spans(List.of(PdfDocument.NoteSpan.block(Structure.GRAPHICS, picture().encode(), 12, TIMES)),
                new HashMap<>());
        assertThrows(java.io.IOException.class, () -> TexDocumentCodec.parseSpans(tex, Map.of()));
        var inline = TexDocumentCodec.spans(List.of(PdfDocument.NoteSpan.block(Structure.GRAPHICS, picture().encode(), 12, TIMES)));
        assertEquals(picture().encode(), TexDocumentCodec.parseSpans(inline).get(0).source(), "without files, kept in the command");
    }

    private static Map<String, byte[]> unzip(byte[] project) throws Exception {
        Map<String, byte[]> files = new HashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(project))) {
            for (ZipEntry e; (e = zip.getNextEntry()) != null; ) files.put(e.getName(), zip.readAllBytes());
        }
        return files;
    }
}
