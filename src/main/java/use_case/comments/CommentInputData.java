package use_case.comments;

import entity.CommentVisibility;

/**
 * Shared request shape for the four comment actions; author is deliberately absent.
 */
public final class CommentInputData {
    private final String paperId;
    private final CommentVisibility visibility;
    private final String commentId;
    private final String text;
    private final String previousText;

    public CommentInputData(String paperId, CommentVisibility visibility, String commentId, String text) {
        this(paperId, visibility, commentId, text, null);
    }

    public CommentInputData(String paperId, CommentVisibility visibility, String commentId,
                            String text, String previousText) {
        this.previousText = previousText;
        this.paperId = paperId;
        this.visibility = visibility;
        this.commentId = commentId;
        this.text = text;
    }

    public String getPaperId() {
        return paperId;
    }

    public CommentVisibility getVisibility() {
        return visibility;
    }

    public String getCommentId() {
        return commentId;
    }

    public String getPreviousText() {
        return previousText;
    }

    public String getText() {
        return text;
    }
}
