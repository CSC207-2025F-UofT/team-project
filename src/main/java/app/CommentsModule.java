package app;

import interface_adapter.comments.CommentsController;
import interface_adapter.comments.CommentsPresenter;
import interface_adapter.comments.CommentsViewModel;
import interface_adapter.comments.PaperDetails;
import java.time.Clock;
import java.util.Objects;
import java.util.function.Predicate;
import use_case.comments.AddCommentInteractor;
import use_case.comments.CommentDataAccessInterface;
import use_case.comments.CurrentUserProvider;
import use_case.comments.DeleteCommentInteractor;
import use_case.comments.EditCommentInteractor;
import use_case.comments.ViewCommentsInteractor;
import view.CommentsView;

/**
 * Opens a paper's discussion for the current login.
 */
public final class CommentsModule {
    private CommentsModule() {
    }

    public static CommentsView create(CommentDataAccessInterface comments, CurrentUserProvider session,
                                      PaperDetails paper, Predicate<String> confirmation) {
        String viewer = session.getCurrentUsername();
        // A draft from this window must never be submitted under a later login.
        CurrentUserProvider windowSession = () -> Objects.equals(viewer, session.getCurrentUsername()) ? viewer : null;
        CommentsViewModel model = new CommentsViewModel();
        CommentsPresenter presenter = new CommentsPresenter(model, windowSession);
        CommentsController controller = new CommentsController(
                new AddCommentInteractor(comments, windowSession, presenter, Clock.systemUTC()),
                new EditCommentInteractor(comments, windowSession, presenter, Clock.systemUTC()),
                new DeleteCommentInteractor(comments, windowSession, presenter),
                new ViewCommentsInteractor(comments, windowSession, presenter));
        return new CommentsView(model, controller, paper, confirmation);
    }
}
