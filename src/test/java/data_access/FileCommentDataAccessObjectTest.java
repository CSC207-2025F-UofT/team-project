package data_access;

import entity.Comment;
import entity.CommentVisibility;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.comments.CommentStorageException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileCommentDataAccessObjectTest {
    @TempDir
    Path directory;
    private static final Instant TIME = Instant.parse("2026-11-17T00:00:00Z");

    private Comment note(String id, String paper, String author, String text, CommentVisibility visibility) {
        return new Comment(id, paper, author, text, visibility, TIME, TIME);
    }

    @Test
    void jsonRoundTripPreservesMultilineUnicodeAuthorPaperAndVisibility() {
        Path path = directory.resolve("nested/comments.json");
        FileCommentDataAccessObject first = new FileCommentDataAccessObject(path);
        String text = "Quotes: \"BRCA1\"\n第二行 — α";
        first.add(note("one", "pmid:123", "Alice", text, CommentVisibility.PRIVATE));
        first.add(note("two", "pmid:456", "Bob", "Shared finding.", CommentVisibility.SHARED));
        FileCommentDataAccessObject restarted = new FileCommentDataAccessObject(path);
        Comment saved = restarted.findById("one");
        assertEquals(text, saved.getText());
        assertEquals("Alice", saved.getAuthor());
        assertEquals("pmid:123", saved.getPaperId());
        assertEquals(CommentVisibility.PRIVATE, saved.getVisibility());
        assertEquals(TIME, saved.getCreatedAt());
        assertEquals(1, restarted.findByPaper("pmid:123").size());
        assertEquals(CommentVisibility.SHARED, restarted.findById("two").getVisibility());
    }

    @Test
    void editingAndDeletingSurviveReload() {
        Path path = directory.resolve("comments.json");
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(path);
        Comment original = note("one", "paper", "Alice", "Original", CommentVisibility.SHARED);
        store.add(original);
        store.update(original, "Updated", TIME.plusSeconds(1));
        assertEquals("Updated", new FileCommentDataAccessObject(path).findById("one").getText());
        store.delete(store.findById("one"));
        assertNull(new FileCommentDataAccessObject(path).findById("one"));
    }

    @Test
    void duplicateIdsAndMissingRecordsAreRejected() {
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        Comment note = note("one", "paper", "Alice", "Original", CommentVisibility.PRIVATE);
        store.add(note);
        assertThrows(CommentStorageException.class, () -> store.add(note));
        Comment missing = note("missing", "paper", "Alice", "Original", CommentVisibility.PRIVATE);
        assertThrows(IllegalArgumentException.class, () -> store.delete(missing));
        assertThrows(IllegalArgumentException.class, () -> store.update(missing, "Changed", TIME));
        assertEquals("Original", store.findById("one").getText());
    }

    @Test
    void independentStoresPreserveOtherRecordsAndRejectOutdatedEdits() {
        Path file = directory.resolve("comments.json");
        FileCommentDataAccessObject first = new FileCommentDataAccessObject(file);
        FileCommentDataAccessObject second = new FileCommentDataAccessObject(file);

        Comment alice = note("one", "paper", "Alice", "First", CommentVisibility.SHARED);
        Comment bob = note("two", "paper", "Bob", "Second", CommentVisibility.PRIVATE);
        first.add(alice);
        second.add(bob);
        assertEquals(2, first.findByPaper("paper").size());
        first.update(alice, "Latest", TIME.plusSeconds(1));
        assertThrows(IllegalArgumentException.class, () -> second.update(alice, "Lost update", TIME.plusSeconds(2)));
        assertThrows(IllegalArgumentException.class, () -> second.delete(alice));
        second.delete(bob);
        assertEquals("Latest", first.findById("one").getText());
        assertNull(first.findById("two"));
    }

    @Test
    void malformedFileIsNotSilentlyReplaced() throws Exception {
        Path path = directory.resolve("comments.json");
        Files.writeString(path, "this is not valid JSON");
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(path);
        Comment note = note("one", "paper", "Alice", "Retry", CommentVisibility.PRIVATE);
        assertThrows(CommentStorageException.class, () -> store.findByPaper("paper"));
        assertThrows(CommentStorageException.class, () -> store.add(note));
        assertEquals("this is not valid JSON", Files.readString(path));

        Files.writeString(path, "{\"version\":1,\"comments\":[]}");
        store.add(note);
        assertEquals("Retry", store.findById("one").getText());
    }

    @Test
    void unsupportedFileVersionIsRejected() throws Exception {
        Path path = directory.resolve("comments.json");
        Files.writeString(path, "{\"version\":99,\"comments\":[]}");
        assertThrows(CommentStorageException.class, () -> new FileCommentDataAccessObject(path).findById("one"));
    }

    @Test
    void failedWriteDoesNotAddAnInMemoryComment() throws Exception {
        Path parent = directory.resolve("blocked");
        Files.writeString(parent, "not a directory");
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(parent.resolve("comments.json"));
        assertThrows(CommentStorageException.class, () -> store.add(
                note("one", "paper", "Alice", "Text", CommentVisibility.PRIVATE)));
        Files.delete(parent);
        assertNull(store.findById("one"));
        store.add(note("one", "paper", "Alice", "Retry", CommentVisibility.PRIVATE));
        assertEquals("Retry", store.findById("one").getText());
    }
}
