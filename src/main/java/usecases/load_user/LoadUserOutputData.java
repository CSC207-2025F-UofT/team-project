package usecases.load_user;

public class LoadUserOutputData {
    private final String message;
    private final boolean success;
    private final boolean sameUser;

    public LoadUserOutputData(String message, boolean success, boolean sameUser) {
        this.message = message;
        this.success = success;
        this.sameUser = sameUser;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isSameUser() {
        return sameUser;
    }
}
