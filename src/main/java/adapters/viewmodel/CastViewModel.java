package adapters.viewmodel;

public record CastViewModel(
        String statusMessage,
        boolean castPending,
        boolean responseRequired
) {
    public static CastViewModel idle() {
        return new CastViewModel("", false, false);
    }
}
