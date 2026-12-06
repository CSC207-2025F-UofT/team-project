package use_case.comments;

import entity.Comment;
import java.time.Instant;
import java.util.List;

public interface CommentDataAccessInterface {
    List<Comment> findByPaper(String paperId);

    Comment findById(String id);

    /**
     * Mutations return the paper thread from the same successful write.
     */
    List<Comment> add(Comment comment);

    List<Comment> update(Comment original, String text, Instant editedAt);

    List<Comment> delete(Comment original);
}
