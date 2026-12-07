package home.use_case.start_game;

public class StartGameInteractor implements StartGameInputBoundary {
    private final StartGameOutputBoundary presenter;

    public StartGameInteractor(StartGameOutputBoundary presenter) {
        this.presenter = presenter;
    }

    public void execute() {
        presenter.prepareSuccessView();
    }
}
