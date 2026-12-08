package use_case.comments;

public interface CommentOutputBoundary {
    void prepareSuccessView(CommentOutputData output);

    void prepareFailView(String message);
}
