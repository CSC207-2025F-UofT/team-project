package usecase.playcard;

public interface PlayCardOutputBoundary {
    void presentCardPlayed(PlayCardOutputData outputData);
    void presentPlayFailure(String reason);
}
