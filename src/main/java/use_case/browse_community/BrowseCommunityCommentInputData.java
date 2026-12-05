package use_case.browse_community;

/**
 * The Input Data for the Browse Community Use Case, commenting on a post
 */
public class BrowseCommunityCommentInputData extends BrowseCommunityInputData {
    private final String comment;

    public BrowseCommunityCommentInputData(String projectId, String comment) {
        super(projectId);
        this.comment = comment;
    }

    public String getComment() {
        return comment;
    }
}
