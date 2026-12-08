package use_case.comments;

/**
 * Supplies the actual session; UI input cannot choose the comment's author.
 */
public interface CurrentUserProvider {
    String getCurrentUsername();
}
