package use_case.make_new_player;

import entity.Player;
import entity.PlayerFactory;

/**
 * interactor for the new player use case
 */
public class NewPlayerInteractor implements NewPlayerInputBoundary {
    private final NewPlayerDataAccessInterface playerDataAccessObject;
    private final NewPlayerOutputBoundary playerPresenter;
    private final PlayerFactory playerFactory;
    private final static int MAX_NAME_LEN = 20;

    public NewPlayerInteractor(NewPlayerDataAccessInterface newPlayerDataAccessInterface,
                               NewPlayerOutputBoundary newPlayerOutputBoundary,
                               PlayerFactory playerFactory) {
        this.playerDataAccessObject = newPlayerDataAccessInterface;
        this.playerPresenter = newPlayerOutputBoundary;
        this.playerFactory = playerFactory;
    }

    @Override
    public void execute(NewPlayerInputData newPlayerInputData) {
        if ("".equals(newPlayerInputData.getUsername())) {
            playerPresenter.prepareFailView("Username cannot be empty");
        } else if (newPlayerInputData.getUsername().isBlank()) {
                    playerPresenter.prepareFailView("Username cannot only be spaces");
        } else if (newPlayerInputData.getUsername().length() > MAX_NAME_LEN) {
            playerPresenter.prepareFailView("Username cannot exceed " + MAX_NAME_LEN + " characters");
        } else if (playerDataAccessObject.existsByName(newPlayerInputData.getUsername())) {
            final Player returningPlayer = playerDataAccessObject.get(newPlayerInputData.getUsername());
            final NewPlayerOutputData newPlayerOutputData = new NewPlayerOutputData(returningPlayer.getName());
            playerPresenter.prepareSuccessView(newPlayerOutputData);
        } else {
            final Player player = playerFactory.create(newPlayerInputData.getUsername());
            playerDataAccessObject.save(player);

            final NewPlayerOutputData newPlayerOutputData = new NewPlayerOutputData(player.getName());
            playerPresenter.prepareSuccessView(newPlayerOutputData);
        }
    }
}