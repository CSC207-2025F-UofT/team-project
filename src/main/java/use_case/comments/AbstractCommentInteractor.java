package use_case.comments;

import entity.Comment;
import entity.CommentVisibility;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Shared authentication, paper scoping, visibility filtering, and error translation. */
abstract class AbstractCommentInteractor implements CommentInputBoundary {
    protected final CommentDataAccessInterface comments;
    private final CurrentUserProvider session;
    private final CommentOutputBoundary presenter;

    AbstractCommentInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                              CommentOutputBoundary presenter) {
        this.comments = comments;
        this.session = session;
        this.presenter = presenter;
    }

    @Override
    public final void execute(CommentInputData input) {
        try {
            String viewer = session.getCurrentUsername();
            if (viewer == null || viewer.isBlank()) {
                throw new IllegalArgumentException("Log in to use paper comments.");
            }
            if (input == null || input.getPaperId() == null || input.getPaperId().isBlank()
                    || input.getVisibility() == null) {
                throw new IllegalArgumentException("Select a paper and a comment view.");
            }
            Result result = perform(input, viewer);
            List<Comment> visible = result.thread.stream()
                    .filter(comment -> comment.getVisibility() == input.getVisibility())
                    .filter(comment -> comment.getVisibility() == CommentVisibility.SHARED
                            || comment.getAuthor().equals(viewer))
                    .sorted(Comparator.comparing(Comment::getCreatedAt).thenComparing(Comment::getId))
                    .collect(Collectors.toList());
            presenter.prepareSuccessView(new CommentOutputData(viewer, input, visible,
                    result.selectedId, result.message));
        }
        catch (IllegalArgumentException exception) {
            presenter.prepareFailView(exception.getMessage());
        }
        catch (CommentStorageException exception) {
            presenter.prepareFailView("Comments could not be loaded or saved. Please try again.");
        }
    }

    protected Comment ownedComment(CommentInputData input, String viewer) {
        Comment comment = input.getCommentId() == null ? null : comments.findById(input.getCommentId());
        if (comment == null || !comment.getPaperId().equals(input.getPaperId())
                || comment.getVisibility() != input.getVisibility()
                || !comment.getAuthor().equals(viewer)) {
            throw new IllegalArgumentException("Select one of your own comments in this view.");
        }
        if (!comment.getText().equals(input.getPreviousText())) {
            throw new IllegalArgumentException("This comment has changed. Refresh before editing or deleting it.");
        }
        return comment;
    }

    protected String validatedText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Write a comment before saving.");
        }
        if (text.trim().length() > Comment.MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Comments must be at most 2000 characters.");
        }
        return text.trim();
    }

    protected abstract Result perform(CommentInputData input, String viewer);

    protected static final class Result {
        private final List<Comment> thread;
        private final String selectedId;
        private final String message;
        Result(List<Comment> thread, String selectedId, String message) {
            this.thread = thread;
            this.selectedId = selectedId;
            this.message = message;
        }
    }
}
