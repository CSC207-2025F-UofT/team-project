package data_access;

import entity.PaperLibrary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.LibraryStorageException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilePaperLibraryDataAccessTest {
    private static final String PAPER_A = "https://pubmed.ncbi.nlm.nih.gov/1/";
    private static final String PAPER_B = "https://arxiv.org/abs/2/";

    @Test
    void papersAndGeneTagsComeBackAfterRestart(@TempDir Path directory) {
        FilePaperLibraryDataAccess store = new FilePaperLibraryDataAccess(directory);
        PaperLibrary library = store.loadLibrary("Tony");
        library.savePaper(PAPER_A);
        library.addGeneTag(PAPER_A, "BRCA1");
        store.saveLibrary("Tony", library);

        PaperLibrary reopened = new FilePaperLibraryDataAccess(directory).loadLibrary("Tony");
        assertEquals(List.of(PAPER_A), reopened.getSavedUrls());
        assertEquals(List.of("BRCA1"), reopened.getGeneTags(PAPER_A));
    }

    @Test
    void twoOpenCopiesOfTheAppKeepEachOthersAccounts(@TempDir Path directory) {
        // Both copies are open before either one saves, like two app windows.
        FilePaperLibraryDataAccess first = new FilePaperLibraryDataAccess(directory);
        FilePaperLibraryDataAccess second = new FilePaperLibraryDataAccess(directory);

        save(first, "Alice", PAPER_A);
        save(second, "Bob", PAPER_B);

        FilePaperLibraryDataAccess restarted = new FilePaperLibraryDataAccess(directory);
        assertEquals(List.of(PAPER_A), restarted.loadLibrary("Alice").getSavedUrls());
        assertEquals(List.of(PAPER_B), restarted.loadLibrary("Bob").getSavedUrls());
    }

    @Test
    void twoOpenCopiesEditingTheSameAccountKeepBothChanges(@TempDir Path directory) {
        FilePaperLibraryDataAccess first = new FilePaperLibraryDataAccess(directory);
        FilePaperLibraryDataAccess second = new FilePaperLibraryDataAccess(directory);
        PaperLibrary inFirst = first.loadLibrary("Alice");
        PaperLibrary inSecond = second.loadLibrary("Alice");

        inFirst.savePaper(PAPER_A);
        first.saveLibrary("Alice", inFirst);
        inSecond.savePaper(PAPER_B); // this copy never saw PAPER_A
        second.saveLibrary("Alice", inSecond);

        assertEquals(List.of(PAPER_A, PAPER_B),
                new FilePaperLibraryDataAccess(directory).loadLibrary("Alice").getSavedUrls());
    }

    @Test
    void aPaperRemovedInOneCopyStaysRemovedWhenTheOtherSaves(@TempDir Path directory) {
        save(new FilePaperLibraryDataAccess(directory), "Alice", PAPER_A);
        FilePaperLibraryDataAccess first = new FilePaperLibraryDataAccess(directory);
        FilePaperLibraryDataAccess second = new FilePaperLibraryDataAccess(directory);
        PaperLibrary inSecond = second.loadLibrary("Alice"); // still has PAPER_A

        PaperLibrary inFirst = first.loadLibrary("Alice");
        inFirst.removePaper(PAPER_A);
        first.saveLibrary("Alice", inFirst);
        inSecond.savePaper(PAPER_B);
        second.saveLibrary("Alice", inSecond);

        assertEquals(List.of(PAPER_B),
                new FilePaperLibraryDataAccess(directory).loadLibrary("Alice").getSavedUrls());
    }

    @Test
    void editsToALoadedLibraryAreNotKeptUnlessSaved(@TempDir Path directory) {
        FilePaperLibraryDataAccess store = new FilePaperLibraryDataAccess(directory);
        store.loadLibrary("Alice").savePaper(PAPER_A);

        assertTrue(store.loadLibrary("Alice").getSavedUrls().isEmpty());
    }

    @Test
    void aFailedSaveKeepsTheLastSavedStateAndCanBeRetried(@TempDir Path directory) {
        FailingFile file = new FailingFile(directory.resolve(FilePaperLibraryDataAccess.LIBRARY_FILE));
        FilePaperLibraryDataAccess store = new FilePaperLibraryDataAccess(file);
        save(store, "Alice", PAPER_A);

        // The disk write fails once, like Save Paper while the disk is full.
        file.failuresLeft = 1;
        PaperLibrary library = store.loadLibrary("Alice");
        assertTrue(library.savePaper(PAPER_B));
        assertThrows(LibraryStorageException.class, () -> store.saveLibrary("Alice", library));
        assertEquals(List.of(PAPER_A), store.loadLibrary("Alice").getSavedUrls());

        // Retrying Save Paper in the same session works, and the paper survives a restart.
        PaperLibrary retry = store.loadLibrary("Alice");
        assertTrue(retry.savePaper(PAPER_B), "the failed paper must not look already saved");
        store.saveLibrary("Alice", retry);
        assertEquals(List.of(PAPER_A, PAPER_B),
                new FilePaperLibraryDataAccess(directory).loadLibrary("Alice").getSavedUrls());
    }

    @Test
    void anUnusableFolderIsReportedByName(@TempDir Path directory) throws IOException {
        Path notAFolder = Files.createFile(directory.resolve("papers"));

        LibraryStorageException error = assertThrows(LibraryStorageException.class,
                () -> new FilePaperLibraryDataAccess(notAFolder));
        assertTrue(error.getMessage().contains(notAFolder.toAbsolutePath().toString()), error.getMessage());
    }

    @Test
    void oddCharactersAndDamagedLinesAreHandled(@TempDir Path directory) throws IOException {
        String oddUrl = "https://example.org/a b?x=1&y=%20\tz";
        save(new FilePaperLibraryDataAccess(directory), "user with spaces", oddUrl);
        Files.writeString(directory.resolve(FilePaperLibraryDataAccess.LIBRARY_FILE), "garbage\n",
                java.nio.file.StandardOpenOption.APPEND);

        PaperLibrary reopened = new FilePaperLibraryDataAccess(directory).loadLibrary("user with spaces");
        assertEquals(List.of(oddUrl), reopened.getSavedUrls());
        assertFalse(reopened.containsPaper("garbage"));
    }

    private static void save(FilePaperLibraryDataAccess store, String user, String url) {
        PaperLibrary library = store.loadLibrary(user);
        library.savePaper(url);
        store.saveLibrary(user, library);
    }

    /** A library file whose next writes fail, then work again. */
    static final class FailingFile extends LockedTextFile {
        int failuresLeft;

        FailingFile(Path file) {
            super(file);
        }

        @Override
        void replace(Path temporary, Path target) throws IOException {
            if (failuresLeft > 0) {
                failuresLeft--;
                throw new IOException("Simulated disk failure");
            }
            super.replace(temporary, target);
        }
    }
}