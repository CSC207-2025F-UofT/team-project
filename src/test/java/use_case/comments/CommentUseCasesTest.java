package use_case.comments;

import entity.Comment;
import entity.CommentVisibility;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentUseCasesTest {
    private static final Instant CREATED = Instant.parse("2026-11-17T00:00:00Z");
    private static final Instant EDITED = CREATED.plusSeconds(60);
    private final MemoryComments store = new MemoryComments();
    private String user = "Alice";
    private CommentOutputData output;
    private String error;
    private final CommentOutputBoundary presenter = new CommentOutputBoundary() {
        public void prepareSuccessView(CommentOutputData value) {
            output = value;
        }

        public void prepareFailView(String value) {
            error = value;
        }
    };
    private final Clock clock = Clock.fixed(EDITED, ZoneOffset.UTC);

    private enum Action { ADD, EDIT, DELETE, VIEW }

    private CommentInputBoundary action(Action action) {
        switch (action) {
            case ADD:
                return new AddCommentInteractor(store, () -> user, presenter, clock);
            case EDIT:
                return new EditCommentInteractor(store, () -> user, presenter, clock);
            case DELETE:
                return new DeleteCommentInteractor(store, () -> user, presenter);
            default:
                return new ViewCommentsInteractor(store, () -> user, presenter);
        }
    }

    private CommentInputData request(String id, String text) {
        return new CommentInputData("paper-1", CommentVisibility.PRIVATE, id, text, "Original text");
    }

    private Comment comment(String id, String paper, String author, CommentVisibility visibility) {
        return new Comment(id, paper, author, "Original text", visibility, CREATED, CREATED);
    }

    @Test
    void addUsesTheSessionAuthorAndRetainsPaperAndVisibility() {
        action(Action.ADD).execute(request(null, "  A useful finding.  "));
        assertNull(error);
        Comment saved = store.findById(output.getSelectedId());
        assertEquals("Alice", saved.getAuthor());
        assertEquals("paper-1", saved.getPaperId());
        assertEquals(CommentVisibility.PRIVATE, saved.getVisibility());
        assertEquals("A useful finding.", saved.getText());
        assertEquals(EDITED, saved.getCreatedAt());
        assertTrue(output.getEntries().get(0).isEditable());
        assertThrows(UnsupportedOperationException.class, () -> output.getEntries().clear());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\n\t"})
    void emptyTextCannotBeAdded(String text) {
        action(Action.ADD).execute(request(null, text));
        assertNotNull(error);
        assertTrue(store.values.isEmpty());
        assertNull(output);
    }

    @Test
    void oversizeCommentIsRejected() {
        action(Action.ADD).execute(request(null, "x".repeat(2001)));
        assertNotNull(error);
        assertTrue(store.values.isEmpty());
    }

    @Test
    void privateViewOnlyIncludesTheCurrentUsersNotesForThatPaper() {
        store.add(comment("mine", "paper-1", "Alice", CommentVisibility.PRIVATE));
        store.add(comment("others", "paper-1", "Bob", CommentVisibility.PRIVATE));
        store.add(comment("different-paper", "paper-2", "Alice", CommentVisibility.PRIVATE));
        store.add(comment("shared", "paper-1", "Alice", CommentVisibility.SHARED));
        action(Action.VIEW).execute(request(null, null));
        assertEquals(List.of("mine"), output.getEntries().stream()
                .map(CommentOutputData.Entry::getId).collect(Collectors.toList()));
    }

    @Test
    void sharedViewNeverPublishesPrivateNotesAndOnlyMarksOwnCommentsEditable() {
        store.add(comment("alice", "paper-1", "Alice", CommentVisibility.SHARED));
        store.add(comment("bob", "paper-1", "Bob", CommentVisibility.SHARED));
        store.add(comment("private", "paper-1", "Alice", CommentVisibility.PRIVATE));
        action(Action.VIEW).execute(new CommentInputData("paper-1", CommentVisibility.SHARED, null, null));
        assertEquals(2, output.getEntries().size());
        assertTrue(output.getEntries().get(0).isEditable());
        assertFalse(output.getEntries().get(1).isEditable());
        assertEquals(CommentVisibility.PRIVATE, store.findById("private").getVisibility());
    }

    @Test
    void ownerCanEditWithoutChangingIdentityAuthorCreationTimeOrVisibility() {
        store.add(comment("mine", "paper-1", "Alice", CommentVisibility.PRIVATE));
        action(Action.EDIT).execute(request("mine", "Updated finding."));
        Comment edited = store.findById("mine");
        assertNull(error);
        assertEquals("Updated finding.", edited.getText());
        assertEquals(CREATED, edited.getCreatedAt());
        assertEquals(EDITED, edited.getUpdatedAt());
        assertEquals("Alice", edited.getAuthor());
        assertEquals("paper-1", edited.getPaperId());
        assertEquals(CommentVisibility.PRIVATE, edited.getVisibility());
    }

    @Test
    void emptyEditLeavesOriginalUnchanged() {
        store.add(comment("mine", "paper-1", "Alice", CommentVisibility.PRIVATE));
        action(Action.EDIT).execute(request("mine", " "));
        assertNotNull(error);
        assertEquals("Original text", store.findById("mine").getText());
    }

    @ParameterizedTest
    @EnumSource(value = Action.class, names = {"EDIT", "DELETE"})
    void cannotModifyAnotherAuthorsSharedCommentEvenWithItsId(Action operation) {
        store.add(comment("bob", "paper-1", "Bob", CommentVisibility.SHARED));
        action(operation).execute(new CommentInputData("paper-1", CommentVisibility.SHARED, "bob", "Overwrite"));
        assertNotNull(error);
        assertEquals("Original text", store.findById("bob").getText());
        assertNull(output);
    }

    @ParameterizedTest
    @EnumSource(value = Action.class, names = {"EDIT", "DELETE"})
    void cannotModifyAnotherAuthorsPrivateComment(Action operation) {
        store.add(comment("bob", "paper-1", "Bob", CommentVisibility.PRIVATE));
        action(operation).execute(request("bob", "Overwrite"));
        assertNotNull(error);
        assertNotNull(store.findById("bob"));
    }

    @ParameterizedTest
    @EnumSource(value = Action.class, names = {"EDIT", "DELETE"})
    void cannotModifyACommentFromAnotherPaper(Action operation) {
        store.add(comment("mine", "paper-2", "Alice", CommentVisibility.PRIVATE));
        action(operation).execute(request("mine", "Overwrite"));
        assertNotNull(error);
        assertNotNull(store.findById("mine"));
    }

    @ParameterizedTest
    @EnumSource(value = Action.class, names = {"EDIT", "DELETE"})
    void cannotModifyACommentInAnotherVisibilityView(Action operation) {
        store.add(comment("mine", "paper-1", "Alice", CommentVisibility.SHARED));
        action(operation).execute(request("mine", "Overwrite"));
        assertNotNull(error);
        assertNotNull(store.findById("mine"));
    }

    @ParameterizedTest
    @EnumSource(value = Action.class, names = {"EDIT", "DELETE"})
    void missingSelectionIsRejected(Action operation) {
        action(operation).execute(request(null, "Overwrite"));
        assertNotNull(error);
        assertNull(output);
    }

    @Test
    void ownerCanDeleteOnlyTheSelectedComment() {
        store.add(comment("mine", "paper-1", "Alice", CommentVisibility.PRIVATE));
        store.add(comment("other", "paper-1", "Alice", CommentVisibility.PRIVATE));
        action(Action.DELETE).execute(request("mine", null));
        assertNull(error);
        assertNull(store.findById("mine"));
        assertNotNull(store.findById("other"));
        assertEquals(1, output.getEntries().size());
    }

    @ParameterizedTest
    @EnumSource(Action.class)
    void allOperationsRequireLogin(Action operation) {
        user = null;
        action(operation).execute(request("id", "Example"));
        assertNotNull(error);
        assertEquals(0, store.accesses);
    }

    @ParameterizedTest
    @EnumSource(Action.class)
    void allOperationsRequirePaperAndVisibility(Action operation) {
        action(operation).execute(new CommentInputData("", null, null, "Example"));
        assertNotNull(error);
        assertEquals(0, store.accesses);
    }

    @Test
    void nullRequestIsRejected() {
        action(Action.ADD).execute(null);
        assertNotNull(error);
    }

    @Test
    void storageFailureIsReportedAndDoesNotClaimSuccess() {
        store.fail = true;
        action(Action.ADD).execute(request(null, "Example"));
        assertNotNull(error);
        assertNull(output);
        assertTrue(store.values.isEmpty());
    }

    @Test
    void viewStorageFailureIsReported() {
        store.fail = true;
        action(Action.VIEW).execute(request(null, null));
        assertNotNull(error);
        assertNull(output);
    }

    private static final class MemoryComments implements CommentDataAccessInterface {
        private final Map<String, Comment> values = new LinkedHashMap<>();
        private boolean fail;
        private int accesses;

        private void access() {
            accesses++;
            if (fail) {
                throw new CommentStorageException("Test storage failure", null);
            }
        }

        public List<Comment> findByPaper(String paper) {
            access();
            return values.values().stream().filter(c -> c.getPaperId().equals(paper)).collect(Collectors.toList());
        }

        public Comment findById(String id) {
            access();
            return values.get(id);
        }

        public List<Comment> add(Comment comment) {
            access();
            values.put(comment.getId(), comment);
            return findByPaper(comment.getPaperId());
        }

        public List<Comment> update(Comment original, String text, Instant editedAt) {
            return add(original.withText(text, editedAt));
        }

        public List<Comment> delete(Comment original) {
            access();
            values.remove(original.getId());
            return findByPaper(original.getPaperId());
        }
    }
}
