package pdf_editor.data_access;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import pdf_editor.rendering.TexArtwork;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** The bundled pdfTeX as a subprocess. Skipped where tex-engine/ isn't present (it isn't committed). */
@Timeout(180)
class PdfTexTypesetterTest {
    private static Path engine;
    private Path work;
    private final List<PdfTexTypesetter> opened = new java.util.ArrayList<>();

    @BeforeAll static void findEngine() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent())
            if (Files.isDirectory(dir.resolve("tex-engine/texmf"))) { engine = dir.resolve("tex-engine"); return; }
    }

    // inside the build folder: a plain path without dot folders, writable wherever the build runs
    @org.junit.jupiter.api.BeforeEach void workFolder() throws Exception {
        work = Files.createDirectories(Path.of("target", "tex-test", java.util.UUID.randomUUID().toString()))
                .toAbsolutePath();
    }

    @org.junit.jupiter.api.AfterEach void cleanUp() throws Exception {
        opened.forEach(PdfTexTypesetter::close);   // the waiting pdfTeX keeps its log open
        if (work == null || !Files.exists(work)) return;
        try (var files = Files.walk(work)) {
            files.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }

    private PdfTexTypesetter typesetter() throws Exception {
        assumeTrue(engine != null, "no bundled tex-engine/ here");
        return open(new PdfTexTypesetter(engine, work, Runnable::run));
    }

    private PdfTexTypesetter open(PdfTexTypesetter tex) { opened.add(tex); return tex; }

    // ask until the engine answers (the first call also builds the formats, a few seconds)
    private static TexArtwork await(PdfTexTypesetter tex, String latex) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(120);
        while (System.nanoTime() < deadline) {
            TexArtwork art = tex.artwork(latex);
            if (art != null) return art;
            Thread.sleep(50);
        }
        return null;
    }

    private static void settle(PdfTexTypesetter tex, List<String> formulas) throws InterruptedException {
        for (int i = 0; i < 400; i++) {   // until every formula is either ready or given up
            boolean pending = false;
            for (String f : formulas) if (tex.artwork(f) == null && !gaveUp(tex, f)) pending = true;
            if (!pending) return;
            Thread.sleep(50);
        }
    }

    private static boolean gaveUp(PdfTexTypesetter tex, String latex) {
        try {
            var field = PdfTexTypesetter.class.getDeclaredField("failed");
            field.setAccessible(true);
            return ((java.util.Set<?>) field.get(tex)).contains(latex);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    @Test void formulasComeBackWithTheirExactBoxes() throws Exception {
        PdfTexTypesetter tex = typesetter();
        tex.artwork("x^2");
        TexArtwork fraction = await(tex, "\\frac{a+b}{c}");
        TexArtwork square = await(tex, "x^2");
        assertNotNull(fraction);
        assertNotNull(square);
        assertTrue(fraction.depth() > 2, "a fraction reaches below the baseline");
        assertEquals(0.0, square.depth(), 1e-9, "x^2 sits on the baseline");
        assertTrue(fraction.width() > square.width());
    }

    @Test void oneBadFormulaDoesNotSpoilTheRestAndFilesOutsideAreRefused() throws Exception {
        PdfTexTypesetter tex = typesetter();
        List<String> formulas = List.of("\\sqrt{2}", "\\notacommand{x}", "\\input{C:/Windows/win.ini}",
                "\\input{/etc/passwd}", "e^{i\\pi}+1=0");
        formulas.forEach(tex::artwork);
        settle(tex, formulas);
        assertNotNull(tex.artwork("\\sqrt{2}"));
        assertNotNull(tex.artwork("e^{i\\pi}+1=0"));
        assertNull(tex.artwork("\\notacommand{x}"), "TeX errors leave the formula to JLaTeXMath");
        assertNull(tex.artwork("\\input{C:/Windows/win.ini}"), "file access never reaches TeX");
        assertNull(tex.artwork("\\input{/etc/passwd}"));
    }

    @Test void secondEngineReadsTheDiskCache() throws Exception {
        PdfTexTypesetter first = typesetter();
        TexArtwork compiled = await(first, "\\int_0^1 x\\,dx");
        assertNotNull(compiled);
        PdfTexTypesetter second = open(new PdfTexTypesetter(engine, work, Runnable::run));
        long start = System.nanoTime();
        TexArtwork cached = await(second, "\\int_0^1 x\\,dx");
        long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertNotNull(cached);
        assertEquals(compiled.width(), cached.width(), 1e-9);
        assertTrue(millis < 1000, "served from the cache without compiling (" + millis + " ms)");
    }

    @Test void unsafeOrBrokenInputNeverReachesTex() {
        assertFalse(PdfTexTypesetter.acceptable("\\frac{1}{"));
        assertFalse(PdfTexTypesetter.acceptable("x}{y"));
        assertFalse(PdfTexTypesetter.acceptable("a % comment"));
        assertFalse(PdfTexTypesetter.acceptable("\\end{document}\\input{x}"));
        assertFalse(PdfTexTypesetter.acceptable("\\input{secret}"));
        assertFalse(PdfTexTypesetter.acceptable("\\csname input\\endcsname{secret}"), "names built in disguise");
        assertFalse(PdfTexTypesetter.acceptable("\\^^69nput{secret}"), "^^ escapes");
        assertFalse(PdfTexTypesetter.acceptable("\\catcode`\\|=0 |input{secret}"));
        assertFalse(PdfTexTypesetter.acceptable("\\scantokens{\\input x}"));
        assertFalse(PdfTexTypesetter.acceptable("\\pdfprimitive\\input{x}"));
        assertFalse(PdfTexTypesetter.acceptable("\\immediate\\openout1=cache/x.pdf"));
        assertFalse(PdfTexTypesetter.acceptable("\\def\\a{\\a}\\a"), "no macro definitions");
        assertTrue(PdfTexTypesetter.acceptable("50\\% \\{x\\}"));
        assertTrue(PdfTexTypesetter.acceptable("\\begin{pmatrix}1&2\\\\3&4\\end{pmatrix}"), "\\end{pmatrix} is fine");
        assertTrue(PdfTexTypesetter.acceptable("\\inputs + \\readings"), "only whole command names are blocked");
    }

    @Test void evenPastTheFilterTexCannotReadFiles() throws Exception {
        PdfTexTypesetter tex = typesetter();
        assertNotNull(await(tex, "x"), "engine works");   // builds the format
        Files.writeString(work.resolve("secret.tex"), "SECRET");
        var compile = PdfTexTypesetter.class.getDeclaredMethod("compile", List.class);
        compile.setAccessible(true);
        assertNull(compile.invoke(tex, List.of("\\input{secret}")), "\\input is switched off inside formulas");
        assertNull(compile.invoke(tex, List.of("\\makeatletter\\@@input secret ")), "so is LaTeX's copy of it");
        assertNotNull(compile.invoke(tex, List.of("\\frac{1}{2}")), "ordinary formulas still compile");
    }
}
