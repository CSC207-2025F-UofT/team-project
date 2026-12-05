package usecases.load_player_cards;

import usecases.api_interfaces.IUserProfileRepo;
import usecases.storage_interfaces.IUserStorage;

public class LoadPlayerCardsInteractor implements LoadPlayerCardsInputBoundary {
    private final LoadPlayerCardsOutputBoundary presenter;
    private final IUserProfileRepo profileRepo;
    private final IUserStorage userStorage;

    /**
     * Creates the interactor.
     *
     * @param presenter   where the player card data is sent
     * @param profileRepo where profile picture URLs come from
     * @param userStorage holds the username that was searched
     */
    public LoadPlayerCardsInteractor(LoadPlayerCardsOutputBoundary presenter,
                                     IUserProfileRepo profileRepo,
                                     IUserStorage userStorage) {
        this.presenter = presenter;
        this.profileRepo = profileRepo;
        this.userStorage = userStorage;
    }

    /**
     * Loads both players' names, ratings and profile pictures.
     * Reports a failure if the pictures can't be looked up.
     *
     * @param inputData the White and Black players' names and ratings
     */
    @Override
    public void execute(LoadPlayerCardsInputData inputData) {
        try {
            String whitePfp = profileRepo.getProfilePicture(inputData.getWhiteName());
            String blackPfp = profileRepo.getProfilePicture(inputData.getBlackName());
            boolean userIsBlack =
                    inputData.getBlackName().equalsIgnoreCase(userStorage.getUsername());

            if (userIsBlack) {
                presenter.loadPlayerCards(new LoadPlayerCardsOutputData(
                        blackPfp,
                        whitePfp,
                        inputData.getBlackName(),
                        inputData.getWhiteName(),
                        inputData.getBlackElo(),
                        inputData.getWhiteElo(),
                        true));
            } else {
                presenter.loadPlayerCards(new LoadPlayerCardsOutputData(
                        whitePfp,
                        blackPfp,
                        inputData.getWhiteName(),
                        inputData.getBlackName(),
                        inputData.getWhiteElo(),
                        inputData.getBlackElo(),
                        true));
            }
        } catch (Exception e) {
            presenter.loadPlayerCards(
                    new LoadPlayerCardsOutputData("", "", "", "", 0, 0, false));
        }
    }
}