package pdf_editor.data_access;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** The pdfTeX started ahead of time. Skipped where tex-engine/ isn't present (it isn't committed). */
@Timeout(180)
class PdfTexProcessesTest {
    private static final String DOC = "\\begin{document}\\mlsandbox\n\\mlformula{x^2}\n\\end{document}\n";
    private static Path engine;
    private Path work;
    private PdfTexTypesetter tex;
    private PdfTexProcesses processes;

    @BeforeAll static void findEngine() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent())
            if (Files.isDirectory(dir.resolve("tex-engine/texmf"))) { engine = dir.resolve("tex-engine"); return; }
    }

    @BeforeEach void formats() throws Exception {
        assumeTrue(engine != null, "no bundled tex-engine/ here");
        work = Files.createDirectories(Path.of("target", "tex-test", UUID.randomUUID().toString())).toAbsolutePath();
        tex = new PdfTexTypesetter(engine, work, Runnable::run);
        var build = PdfTexTypesetter.class.getDeclaredMethod("ensureFormat");
        build.setAccessible(true);
        assertEquals(true, build.invoke(tex), "formats build");
        var field = PdfTexTypesetter.class.getDeclaredField("processes");
        field.setAccessible(true);
        processes = (PdfTexProcesses) field.get(tex);
    }

    @AfterEach void cleanUp() throws Exception {
        if (tex != null) tex.close();
        if (work == null || !Files.exists(work)) return;
        try (var files = Files.walk(work)) { files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete()); }
    }

    @Test void aProcessWaitsAfterTheFormatsAndTheJobUsesIt() throws Exception {
        Process spare = processes.waiting().orElseThrow(() -> new AssertionError("nothing waiting"));
        Thread.sleep(1500);   // let it finish loading, as it would while the user types
        assertTrue(spare.isAlive(), "it waits for its job instead of exiting");
        long start = System.nanoTime();
        String job = processes.typeset("mlformula", DOC);
        long warmMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertNotNull(job);
        assertFalse(spare.isAlive(), "the waiting process ran the job");
        assertTrue(Files.size(work.resolve(job + ".pdf")) > 0);
        processes.discard(job);
        assertFalse(Files.exists(work.resolve(job + ".pdf")));
        Process next = processes.waiting().orElseThrow(() -> new AssertionError("no fresh one"));
        assertNotSame(spare, next, "one job per process: a fresh one waits for the next");

        next.destroyForcibly().waitFor();   // compare with a cold start
        start = System.nanoTime();
        String cold = processes.typeset("mlformula", DOC);
        long coldMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertNotNull(cold);
        processes.discard(cold);
        System.out.println("pdfTeX job: warm " + warmMs + " ms, cold " + coldMs + " ms");
    }

    @Test void aDeadSpareFallsBackToAColdStart() throws Exception {
        processes.waiting().orElseThrow().destroyForcibly().waitFor();
        String job = processes.typeset("mlformula", DOC);
        assertNotNull(job, "still typeset");
        processes.discard(job);
        assertTrue(processes.waiting().orElseThrow().isAlive(), "and a new one waits again");
    }

    @Test void failedJobsLeaveNoFilesAndDoNotStopTheNext() throws Exception {
        assertNull(processes.typeset("mlformula", "\\begin{document}\\undefinedthing\n\\end{document}\n"));
        try (var files = Files.list(work)) {
            assertTrue(files.noneMatch(p -> p.getFileName().toString().matches("mljob-.*\\.(pdf|tex)")),
                    "the failed job's files are gone");
        }
        String job = processes.typeset("mlformula", DOC);
        assertNotNull(job);
        processes.discard(job);
    }

    @Test void closingStopsTheWaitingProcess() throws Exception {
        Process spare = processes.waiting().orElseThrow();
        tex.close();
        assertTrue(spare.waitFor(10, TimeUnit.SECONDS));
        assertTrue(processes.waiting().isEmpty());
    }

    @Test void ifTheAppDiesTheWaitingProcessQuitsByItself() throws Exception {
        Process spare = processes.waiting().orElseThrow();
        spare.getOutputStream().close();   // what the OS does to its input when the app is gone
        assertTrue(spare.waitFor(10, TimeUnit.SECONDS), "TeX reads end-of-input and stops");
    }
}
