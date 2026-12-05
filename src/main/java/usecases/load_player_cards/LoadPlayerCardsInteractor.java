package usecases.load_player_cards;

public class LoadPlayerCardsInteractor implements LoadPlayerCardsInputBoundary {
    private final LoadPlayerCardsOutputBoundary presenter;

    public LoadPlayerCardsInteractor(LoadPlayerCardsOutputBoundary presenter) {
        this.presenter = presenter;
    }

    // will implement once storages and entities get implemented
    @Override
    public void execute(LoadPlayerCardsInputData inputData) {

    }
}
