package use_case.comments;

public final class ViewCommentsInteractor extends AbstractCommentInteractor {
    public ViewCommentsInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                  CommentOutputBoundary presenter) {
        super(comments, session, presenter);
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        return new Result(comments.findByPaper(input.getPaperId()), null, "");
    }
}
