package use_case.comments;

import entity.Comment;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public final class AddCommentInteractor extends AbstractCommentInteractor {
    private final Clock clock;

    public AddCommentInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                CommentOutputBoundary presenter, Clock clock) {
        super(comments, session, presenter);
        this.clock = clock;
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        String text = validatedText(input.getText());
        Instant now = clock.instant();
        Comment comment = new Comment(UUID.randomUUID().toString(), input.getPaperId(), viewer,
                text, input.getVisibility(), now, now);
        return new Result(comments.add(comment), comment.getId(), "Comment added.");
    }
}
