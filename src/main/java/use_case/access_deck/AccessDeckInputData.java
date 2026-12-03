package use_case.access_deck;

public class AccessDeckInputData {
    private final String permission;

    public AccessDeckInputData(String permission) {
        this.permission = permission;
    }

    public String getPermission() {
        return permission;
    }
}
