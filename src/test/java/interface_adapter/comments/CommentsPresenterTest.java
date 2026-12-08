package interface_adapter.comments;

import entity.Comment;
import entity.CommentVisibility;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import use_case.comments.CommentInputData;
import use_case.comments.CommentOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentsPresenterTest {
    private final CommentsViewModel model = new CommentsViewModel();
    private final AtomicReference<String> session = new AtomicReference<>("Alice");
    private final CommentsPresenter presenter = new CommentsPresenter(model, session::get);

    @Test
    void presentationKeepsFullEditorTextAndAuthorPermissionsWhileShorteningTheList() {
        String fullText = "First line\n\tSecond line " + "x".repeat(180);
        presenter.prepareSuccessView(output("Alice", fullText));

        CommentsState state = model.getState();
        assertEquals("paper:1", state.getPaperId());
        assertEquals(CommentVisibility.SHARED, state.getVisibility());
        assertEquals("comment:1", state.getSelectedId());
        assertEquals("Changes saved.", state.getMessage());
        CommentsState.Entry own = state.getEntries().get(0);
        assertTrue(own.isEditable());
        assertEquals(
                fullText, own.getText(), "The editor must never receive the shortened list excerpt");
        assertTrue(own.getRowText().startsWith("Alice (you) · "));
        assertTrue(own.getRowText().contains(" · edited\nFirst line Second line "));
        assertTrue(own.getRowText().endsWith("…"));
        assertEquals(180, own.getRowText().split("\n", 2)[1].length() - 1);

        CommentsState.Entry other = state.getEntries().get(1);
        assertFalse(other.isEditable());
        assertEquals("Bob", other.getAuthor());
        assertTrue(other.getRowText().startsWith("Bob · "));
        assertFalse(other.getRowText().contains("(you)"));
        assertFalse(other.getRowText().contains(" · edited"));
        assertThrows(UnsupportedOperationException.class, () -> state.getEntries().clear());
    }

    @Test
    void outputForAnOldSessionCannotPopulateTheCurrentUsersState() {
        presenter.prepareSuccessView(output("Alice", "Alice's note"));
        assertNotNull(model.getState());
        session.set("Bob");
        presenter.prepareSuccessView(output("Alice", "An old result"));
        assertNull(model.getState());
        assertNull(model.getError());
    }

    @Test
    void failureKeepsCurrentStateForDraftRecoveryButClearsItWhenSignedOut() {
        presenter.prepareSuccessView(output("Alice", "A saved note"));
        CommentsState beforeFailure = model.getState();
        presenter.prepareFailView("Could not save changes.");
        assertSame(beforeFailure, model.getState());
        assertEquals("Could not save changes.", model.getError());

        session.set(null);
        presenter.prepareFailView("Log in to view comments.");
        assertNull(model.getState());
        assertEquals("Log in to view comments.", model.getError());
    }

    private CommentOutputData output(String viewer, String text) {
        Instant created = Instant.parse("2026-11-17T06:00:00Z");
        Comment own =
                new Comment(
                        "comment:1",
                        "paper:1",
                        "Alice",
                        text,
                        CommentVisibility.SHARED,
                        created,
                        created.plusSeconds(120));
        Comment other =
                new Comment(
                        "comment:2",
                        "paper:1",
                        "Bob",
                        "Another researcher's comment",
                        CommentVisibility.SHARED,
                        created,
                        created);
        CommentInputData input = new CommentInputData("paper:1", CommentVisibility.SHARED, null, null);
        return new CommentOutputData(viewer, input, List.of(own, other), "comment:1", "Changes saved.");
    }
}
