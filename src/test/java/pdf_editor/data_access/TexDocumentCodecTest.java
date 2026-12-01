package pdf_editor.data_access;

import entity.graph.GraphDefinition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.PdfMaterial;
import pdf_editor.domain.SavedPdfDocument;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

/** The document is stored as LaTeX: everything must come back exactly, and the .tex must be real LaTeX. */
class TexDocumentCodecTest {
    @TempDir Path temp;

    private static final String NASTY = "a\\b {c} $d$ & #e _f %g ^h ~i\nnext\tline  two  spaces " + "￼" + "\u0001 中文 ü";

    private static byte[] png(int w, int h) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB), "png", out);
        return out.toByteArray();
    }

    private static SavedPdfDocument nastyDocument() throws Exception {
        PdfDocument doc = new PdfDocument();
        doc.setBody(0, List.of(
                new PdfDocument.NoteSpan(NASTY, true, false, true, 13, "Times New Roman"),
                PdfDocument.NoteSpan.formula("\\frac{1}{2}", 13, "Times New Roman"),
                new PdfDocument.NoteSpan(PdfDocument.NoteSpan.FORMULA_CHAR, false, true, false, 13, "Arial", "\\frac{1}{"),
                new PdfDocument.NoteSpan(PdfDocument.NoteSpan.FORMULA_CHAR, false, false, false, 9, "Arial", "50\\% # x\\"),
                new PdfDocument.NoteSpan("tail", false, true, false, 72, "Courier {New}")));
        PdfMaterial behind = PdfMaterial.restore("ink-1", "Hand writing {x}", "", "", png(30, 20), 30, 20, null);
        PdfMaterial graph = PdfMaterial.restore("graph 2!", "Graph", "y=x^2", "", png(40, 25), 40, 25,
                GraphDefinition.of("y=x^2"));
        PdfMaterial formula = PdfMaterial.restore("calc-3", "Calculation", "x^2+1=", "=2", null, 0, 0, null);
        PdfMaterial broken = PdfMaterial.restore("calc-4", "Broken", "\\sqrt{", "%5", null, 0, 0, null);
        doc.add(0, PdfDocument.Placement.restore("p-front", formula, 0.1f, 1.0E-5f, 123.456f, 80f, null, List.of(),
                0, 16, PdfDocument.ImageLayer.IN_FRONT_OF_TEXT, PdfDocument.AnchorMode.MOVE_WITH_TEXT, 42));
        doc.add(0, PdfDocument.Placement.restore("p-behind", behind, 10f, 20f, 30f, 40f, null, List.of(),
                0, 16, PdfDocument.ImageLayer.BEHIND_TEXT, PdfDocument.AnchorMode.FIXED_ON_PAGE, -1));
        doc.add(0, PdfDocument.Placement.restore("p-note", null, 50f, 60f, 200f, 70f, NASTY + "x",
                List.of(new PdfDocument.NoteSpan(NASTY + "x", false, false, false, 14, "Georgia")), 1, 14,
                PdfDocument.ImageLayer.BEHIND_TEXT, PdfDocument.AnchorMode.FIXED_ON_PAGE, -1));
        doc.add(0, PdfDocument.Placement.restore("p-wrap", graph, 300f, 400f, 160f, 100f, null, List.of(),
                0, 16, PdfDocument.ImageLayer.WRAP_TEXT, PdfDocument.AnchorMode.FIXED_ON_PAGE, -1));
        doc.addPage();
        doc.add(1, PdfDocument.Placement.restore("p-legacy-note", null, 70f, 70f, 120f, 50f, "plain {old} note",
                List.of(), 2, 18, PdfDocument.ImageLayer.BEHIND_TEXT, PdfDocument.AnchorMode.FIXED_ON_PAGE, -1));
        doc.add(1, PdfDocument.Placement.restore("p-same-graph", graph, 20f, 30f, 160f, 100f, null, List.of(),
                0, 16, PdfDocument.ImageLayer.IN_FRONT_OF_TEXT, PdfDocument.AnchorMode.FIXED_ON_PAGE, -1));
        doc.add(1, PdfDocument.Placement.restore("p-broken", broken, 20f, 300f, 160f, 60f, null, List.of(),
                0, 16, PdfDocument.ImageLayer.IN_FRONT_OF_TEXT, PdfDocument.AnchorMode.FIXED_ON_PAGE, -1));
        return new SavedPdfDocument(UUID.randomUUID(), "Notes – 微积分 & 50% {draft}", Instant.ofEpochMilli(1_700_000_123_456L),
                doc, 1, 1.25);
    }

    private static void assertSameDocument(SavedPdfDocument expected, SavedPdfDocument actual) {
        assertEquals(expected.id(), actual.id());
        assertEquals(expected.name(), actual.name());
        assertEquals(expected.modifiedAt(), actual.modifiedAt());
        assertEquals(expected.page(), actual.page());
        assertEquals(expected.zoom(), actual.zoom());
        PdfDocument a = expected.document(), b = actual.document();
        assertEquals(a.pageCount(), b.pageCount());
        for (int page = 0; page < a.pageCount(); page++) {
            assertEquals(a.body(page), b.body(page), "body of page " + page);
            List<PdfDocument.Placement> pa = a.placements(page), pb = b.placements(page);
            assertEquals(pa.size(), pb.size());
            for (int i = 0; i < pa.size(); i++) {
                var x = pa.get(i);
                var y = pb.get(i);
                String where = "page " + page + " item " + i + " (" + x.id() + ")";
                assertEquals(x.id(), y.id(), where + ": stacking order");
                assertEquals(x.x(), y.x(), where); assertEquals(x.y(), y.y(), where);
                assertEquals(x.width(), y.width(), where); assertEquals(x.height(), y.height(), where);
                assertEquals(x.noteText(), y.noteText(), where);
                assertEquals(x.noteSpans(), y.noteSpans(), where);
                assertEquals(x.noteStyle(), y.noteStyle(), where); assertEquals(x.noteSize(), y.noteSize(), where);
                assertEquals(x.imageLayer(), y.imageLayer(), where);
                assertEquals(x.anchorMode(), y.anchorMode(), where);
                assertEquals(x.bodyAnchorOffset(), y.bodyAnchorOffset(), where);
                if (x.material() == null) { assertNull(y.material(), where); continue; }
                var m = x.material();
                var n = y.material();
                assertEquals(m.id(), n.id(), where); assertEquals(m.title(), n.title(), where);
                assertEquals(m.formula(), n.formula(), where); assertEquals(m.result(), n.result(), where);
                assertEquals(m.imageWidth(), n.imageWidth(), where); assertEquals(m.imageHeight(), n.imageHeight(), where);
                assertTrue(Arrays.equals(m.imagePng(), n.imagePng()), where + ": picture bytes");
                assertEquals(m.graphDefinition(), n.graphDefinition(), where);
            }
        }
    }

    private static Map<String, byte[]> unzip(byte[] bytes) throws Exception {
        Map<String, byte[]> files = new HashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            for (ZipEntry e; (e = zip.getNextEntry()) != null; ) files.put(e.getName(), zip.readAllBytes());
        }
        return files;
    }

    @Test void everythingSurvivesTheRoundTripThroughLatex() throws Exception {
        SavedPdfDocument original = nastyDocument();
        TexDocumentCodec codec = new TexDocumentCodec();
        byte[] project = codec.bytes(original, png(8, 8));
        assertSameDocument(original, codec.read(new ByteArrayInputStream(project)));
        var header = codec.header(new ByteArrayInputStream(project));
        assertEquals(original.name(), header.name());
        assertEquals(2, header.pages());
        assertNotNull(header.thumbnail());
    }

    @Test void theStoredFileIsALatexProject() throws Exception {
        SavedPdfDocument original = nastyDocument();
        Map<String, byte[]> files = unzip(new TexDocumentCodec().bytes(original, null));
        String tex = new String(files.get("main.tex"), StandardCharsets.UTF_8);
        assertTrue(tex.contains("\\documentclass{article}"));
        assertTrue(tex.contains("\\begin{document}") && tex.strip().endsWith("\\end{document}"));
        assertTrue(tex.contains("\\mls{Times New Roman}{13}{bu}{a\\textbackslash{}b \\{c\\} \\$d\\$"), "text is escaped LaTeX");
        assertTrue(tex.contains("\\mlm{Times New Roman}{13}{}{\\frac{1}{2}}"), "formulas are plain LaTeX");
        assertTrue(tex.contains("\\mlm{Arial}{13}{i}{\\mlraw{"), "unbalanced LaTeX is kept safely");
        assertTrue(tex.contains("\\includegraphics") || tex.contains("figures/"), "pictures are files next to main.tex");
        assertEquals(2, files.keySet().stream().filter(n -> n.startsWith("figures/")).count(),
                "one file per picture, even when placed twice");
        // braces in the document part are balanced, so LaTeX can read every command
        int depth = 0;
        String body = tex.substring(tex.indexOf("\\begin{document}"));
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '\\') { i++; continue; }
            if (c == '{') depth++;
            if (c == '}') depth--;
            assertTrue(depth >= 0, "unbalanced } at " + i);
        }
        assertEquals(0, depth);
        assertFalse(body.contains("%") && body.replace("\\%", "").contains("%"),
                "no raw % that would comment out the rest of a line");
    }

    @Test void repositorySavesLatexAndStillOpensOldBinaryFiles() throws Exception {
        FilePdfDocumentRepository repository = new FilePdfDocumentRepository(temp.resolve("docs dir"));
        SavedPdfDocument doc = nastyDocument();
        repository.save(doc, png(8, 8));
        Path file = temp.resolve("docs dir").resolve(doc.id() + ".mlpdf");
        assertTrue(unzip(Files.readAllBytes(file)).containsKey("main.tex"), "saved as a LaTeX project");
        assertSameDocument(doc, repository.open(doc.id()));
        assertEquals(doc.name(), repository.list().get(0).name());
        var renamed = repository.rename(doc.id(), "Renamed", Instant.ofEpochMilli(5));
        assertEquals("Renamed", repository.open(doc.id()).name());
        assertEquals(renamed.name(), repository.list().get(0).name());

        // a file written by the previous version (binary format) opens unchanged
        PdfDocument old = new PdfDocument();
        old.setBody(0, List.of(new PdfDocument.NoteSpan("old text", false, false, false, 12)));
        SavedPdfDocument legacy = new SavedPdfDocument(UUID.randomUUID(), "Old", Instant.EPOCH, old, 0, 1.0);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new PdfDocumentCodec().write(new DataOutputStream(bytes), legacy, null);
        Files.write(temp.resolve("docs dir").resolve(legacy.id() + ".mlpdf"), bytes.toByteArray());
        assertEquals(old.body(0), repository.open(legacy.id()).document().body(0));
        assertEquals(2, repository.list().size());
    }
}
