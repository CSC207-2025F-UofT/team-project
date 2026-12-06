package interface_adapter.comments;

import entity.CommentVisibility;
import use_case.comments.CommentInputBoundary;
import use_case.comments.CommentInputData;

/**
 * Creates requests for the four independent comment use cases.
 */
public final class CommentsController {
    private final CommentInputBoundary add;
    private final CommentInputBoundary edit;
    private final CommentInputBoundary delete;
    private final CommentInputBoundary view;

    public CommentsController(CommentInputBoundary add, CommentInputBoundary edit,
                              CommentInputBoundary delete, CommentInputBoundary view) {
        this.add = add;
        this.edit = edit;
        this.delete = delete;
        this.view = view;
    }

    public void add(String paperId, CommentVisibility visibility, String text) {
        add.execute(new CommentInputData(paperId, visibility, null, text));
    }

    public void edit(String paperId, CommentVisibility visibility, String id, String previousText, String text) {
        edit.execute(new CommentInputData(paperId, visibility, id, text, previousText));
    }

    public void delete(String paperId, CommentVisibility visibility, String id, String previousText) {
        delete.execute(new CommentInputData(paperId, visibility, id, null, previousText));
    }

    public void view(String paperId, CommentVisibility visibility) {
        view.execute(new CommentInputData(paperId, visibility, null, null));
    }
}
