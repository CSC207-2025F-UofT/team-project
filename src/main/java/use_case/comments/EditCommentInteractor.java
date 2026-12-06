package use_case.comments;

import entity.Comment;
import java.time.Clock;

public final class EditCommentInteractor extends AbstractCommentInteractor {
    private final Clock clock;

    public EditCommentInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                 CommentOutputBoundary presenter, Clock clock) {
        super(comments, session, presenter);
        this.clock = clock;
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        Comment existing = ownedComment(input, viewer);
        return new Result(comments.update(existing, validatedText(input.getText()), clock.instant()), existing.getId(),
                "Changes saved.");
    }
}
