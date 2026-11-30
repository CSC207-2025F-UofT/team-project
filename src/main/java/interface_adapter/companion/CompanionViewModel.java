package interface_adapter.companion;

public final class CompanionViewModel {
    public final String name;
    public final int progress;
    public final String stage;
    public final String message;

    public CompanionViewModel(String name, int progress, String stage, String message) {
        this.name = name;
        this.progress = progress;
        this.stage = stage;
        this.message = message;
    }
}
