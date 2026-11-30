package interface_adapter.companion;

public final class CompanionViewModel {
    public final String userName;
    public final int progress;
    public final String stage;
    public final String message;

    public CompanionViewModel(String userName, int progress, String stage, String message) {
        this.userName = userName;
        this.progress = progress;
        this.stage = stage;
        this.message = message;
    }
}
