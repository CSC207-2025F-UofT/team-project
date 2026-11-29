package use_case.browse_community;

import entity.User;

public abstract class BrowseCommunityOutputData {
    private final String message;

    public BrowseCommunityOutputData(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
